package com.nvemuri.parallelnotes.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nvemuri.parallelnotes.audio.RecorderState

val RecordingRed = Color(0xFFE53935)

/** 75000 → "1:15", 3_725_000 → "1:02:05". */
fun formatElapsed(ms: Long): String {
    val total = ms / 1000
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

/** Small pill showing the running recording time; the dot pulses while recording. */
@Composable
fun RecordingPill(state: RecorderState, elapsedMs: Long, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "rec-pulse").animateFloat(
        initialValue = 1f, targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "rec-dot"
    )
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color.White,
        shadowElevation = 6.dp,
        border = BorderStroke(2.dp, RecordingRed)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state == RecorderState.PAUSED) {
                Icon(Icons.Filled.Pause, contentDescription = "Recording paused", tint = RecordingRed, modifier = Modifier.size(14.dp))
            } else {
                Box(
                    Modifier
                        .size(10.dp)
                        .alpha(pulse)
                        .background(RecordingRed, CircleShape)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                formatElapsed(elapsedMs),
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp
            )
        }
    }
}

/**
 * The recorder pop-up: a scrolling level graph, the elapsed time, and record / pause-resume /
 * stop controls. Closing it doesn't stop a recording; the pill keeps showing the time.
 */
@Composable
fun RecorderPanel(
    state: RecorderState,
    elapsedMs: Long,
    levels: List<Float>,
    statusText: String?,
    onRecord: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.width(340.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        border = BorderStroke(3.dp, Color.Black)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    when (state) {
                        RecorderState.IDLE -> "Record lecture"
                        RecorderState.RECORDING -> "Recording"
                        RecorderState.PAUSED -> "Paused"
                    },
                    color = if (state == RecorderState.IDLE) Color.Black else RecordingRed,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Close recorder", tint = Color.Black)
                }
            }

            Spacer(Modifier.height(8.dp))
            Waveform(
                levels = levels,
                color = if (state == RecorderState.RECORDING) RecordingRed else Color(0xFFBDBDBD),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
            )
            Spacer(Modifier.height(8.dp))

            Text(
                formatElapsed(elapsedMs),
                color = Color.Black,
                fontSize = 36.sp,
                fontWeight = FontWeight.Light,
                fontFamily = FontFamily.Monospace
            )
            if (statusText != null) {
                Text(statusText, color = Color.Gray, fontSize = 13.sp)
            }

            Spacer(Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (state) {
                    RecorderState.IDLE -> RoundControl(
                        onClick = onRecord, container = RecordingRed, size = 64,
                        icon = { Icon(Icons.Filled.Mic, "Start recording", tint = Color.White, modifier = Modifier.size(30.dp)) }
                    )
                    else -> {
                        val paused = state == RecorderState.PAUSED
                        RoundControl(
                            onClick = if (paused) onResume else onPause, container = Color.Black, size = 56,
                            icon = {
                                Icon(
                                    if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                    contentDescription = if (paused) "Resume recording" else "Pause recording",
                                    tint = Color.White, modifier = Modifier.size(28.dp)
                                )
                            }
                        )
                        RoundControl(
                            onClick = onStop, container = RecordingRed, size = 64,
                            icon = { Icon(Icons.Filled.Stop, "Stop recording", tint = Color.White, modifier = Modifier.size(30.dp)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundControl(onClick: () -> Unit, container: Color, size: Int, icon: @Composable () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(size.dp),
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = container)
    ) { icon() }
}

/** Bars of recent input level, newest on the right, mirrored around the centre line. */
@Composable
private fun Waveform(levels: List<Float>, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val n = levels.size.coerceAtLeast(1)
        val slot = size.width / n
        val barW = (slot * 0.6f).coerceAtLeast(1f)
        val mid = size.height / 2
        val minH = 2.dp.toPx()
        levels.forEachIndexed { i, level ->
            val h = (level * size.height).coerceAtLeast(minH)
            drawRoundRect(
                color = color,
                topLeft = Offset(i * slot + (slot - barW) / 2, mid - h / 2),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW / 2)
            )
        }
    }
}
