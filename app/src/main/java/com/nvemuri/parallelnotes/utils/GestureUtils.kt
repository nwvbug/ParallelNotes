package com.nvemuri.parallelnotes.utils
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import android.view.InputDevice
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Pan/zoom and the 2/3-finger undo/redo taps in ONE gesture loop.
 *
 * These used to be two separate pointerInput blocks (detectTransformGestures followed by a tap
 * detector). They competed for the same pointer stream: with the transform block active the tap
 * detector's gesture was cut short the instant a 3rd finger landed, so a 3-finger tap was always
 * seen as 2 fingers and fired undo instead of redo. Switching pointer passes did not fix it —
 * only one handler owning the stream does.
 */
suspend fun PointerInputScope.detectTransformAndMultiFingerTap(
    onTransform: (centroid: Offset, pan: Offset, zoom: Float) -> Unit,
    onTwoFingerTap: () -> Unit,
    onThreeFingerTap: () -> Unit,
    // Decides whether a single finger starting at this position pans. Drawing and lasso are
    // stylus-only, so the finger is free unless it landed on an active selection, which it drags.
    // Evaluated once at touch-down, since the selection can clear during the gesture.
    allowSingleFingerPan: (Offset) -> Boolean = { false }
){
    val touchSlop = viewConfiguration.touchSlop

    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)

        // Ignore if the initial touch is a stylus (likely drawing, not tapping for undo/redo)
        if (down.type == PointerType.Stylus) return@awaitEachGesture

        val singleFingerPanAllowed = allowSingleFingerPan(down.position)

        // Count fingers down at the same instant, not unique pointer ids: a finger that briefly
        // loses contact returns with a NEW id, which would make a 3-finger tap look like 4.
        var maxConcurrentFingers = 1
        // Fingers rarely land in the same pointer event. If the 3rd lands after the 1st has begun
        // lifting, the peak concurrent count is only 2 and the tap fires undo instead of redo. So
        // also record where each new contact started: a finger that flickers and re-registers comes
        // back within a few dp of itself, while a genuine extra finger lands somewhere new.
        val contactOrigins = mutableListOf(down.position)
        val flickerRadius = 24.dp.toPx()
        var pastSlop = false
        var stylusDetected = false
        var accumulatedMovement = 0f
        var multiFingerStartTime = 0L

        do {
            val event = awaitPointerEvent()
            val pressed = event.changes.filter { it.pressed }

            if (pressed.size > maxConcurrentFingers) {
                maxConcurrentFingers = pressed.size
            }

            if (pressed.size >= 2 && multiFingerStartTime == 0L) {
                multiFingerStartTime = System.currentTimeMillis()
            }

            if (event.changes.any { it.type == PointerType.Stylus }) {
                stylusDetected = true
            }

            event.changes.forEach { change ->
                if (change.pressed && !change.previousPressed) {
                    val isFlicker = contactOrigins.any {
                        (it - change.position).getDistance() < flickerRadius
                    }
                    if (!isFlicker) contactOrigins.add(change.position)
                }
            }

            if (pressed.size == 1 && !stylusDetected && singleFingerPanAllowed) {
                val change = pressed[0]
                val pan = change.position - change.previousPosition
                if (!pastSlop) {
                    accumulatedMovement += pan.getDistance()
                    if (accumulatedMovement > touchSlop) pastSlop = true
                }
                if (pastSlop) {
                    // zoom = 1f: one finger translates the viewport, it never scales it.
                    onTransform(change.position, pan, 1f)
                    change.consume()
                }
            } else if (pressed.size >= 2) {
                val count = pressed.size.toFloat()
                val centroid = pressed.fold(Offset.Zero) { acc, c -> acc + c.position } / count
                val prevCentroid =
                    pressed.fold(Offset.Zero) { acc, c -> acc + c.previousPosition } / count
                val pan = centroid - prevCentroid

                // Mean distance from the centroid stands in for the pinch span.
                val span = pressed.map { (it.position - centroid).getDistance() }.average().toFloat()
                val prevSpan =
                    pressed.map { (it.previousPosition - prevCentroid).getDistance() }.average().toFloat()
                val zoom = if (prevSpan > 0f) span / prevSpan else 1f

                if (!pastSlop) {
                    accumulatedMovement += pan.getDistance() + abs(span - prevSpan)
                    if (accumulatedMovement > touchSlop) pastSlop = true
                }

                if (pastSlop) {
                    onTransform(centroid, pan, zoom)
                    // Claim the stream so the drawing handler does not also act on these pointers.
                    pressed.forEach { it.consume() }
                }
            }

        } while (event.changes.any { it.pressed })

        val holdDuration =
            if (multiFingerStartTime > 0L) System.currentTimeMillis() - multiFingerStartTime else 0L

        // No lower bound on holdDuration: a 3-finger tap reports only a few ms regardless of how
        // long it is actually held. An accidental hand rest is a LONG contact, caught by the ceiling.
        // Take whichever saw more fingers: the simultaneous peak, or the distinct contact points.
        val fingerCount = maxOf(maxConcurrentFingers, contactOrigins.size)

        if (!pastSlop && !stylusDetected && holdDuration <= 900L) {
            when (fingerCount) {
                2 -> onTwoFingerTap()
                3 -> onThreeFingerTap()
            }
        }
    }
}

/**
 * True when this press came from a mouse or a laptop-style touchpad (e.g. a keyboard case's
 * trackpad). Android's touchpad stack reports touchpad taps with a *finger* tool type —
 * Compose sees PointerType.Touch — but a mouse input source, so the source is checked too.
 * A touchscreen finger has SOURCE_TOUCHSCREEN and is not matched.
 */
fun PointerEvent.isFromMouseOrTouchpad(): Boolean =
    changes.any { it.type == PointerType.Mouse } ||
        motionEvent?.isFromSource(InputDevice.SOURCE_MOUSE) == true
