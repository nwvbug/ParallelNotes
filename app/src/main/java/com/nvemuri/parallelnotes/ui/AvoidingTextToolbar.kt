package com.nvemuri.parallelnotes.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus

/**
 * Wraps the system text-selection menu (Cut / Copy / Paste / Select all) so it doesn't land on
 * top of our own formatting toolbar. The platform places its menu above the selection; with
 * the format bar sitting just above the text box, it covered Bold and Italic exactly when a
 * selection made them useful. Stretching the reported selection rect up to include the format
 * bar ([avoid]) makes the system put its menu above the bar instead, or below the selection
 * when there's no room above.
 *
 * Only the classic LocalTextToolbar path calls this, so MainActivity turns Compose's new text
 * context menu off (ComposeFoundationFlags.isNewContextMenuEnabled); the new one's platform
 * provider is internal and can't be wrapped.
 */
class AvoidingTextToolbar(
    private val base: TextToolbar,
    private val root: () -> LayoutCoordinates?,
    private val avoid: () -> LayoutCoordinates?
) : TextToolbar {
    override val status: TextToolbarStatus get() = base.status

    override fun hide() = base.hide()

    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?
    ) = base.showMenu(expand(rect), onCopyRequested, onPasteRequested, onCutRequested, onSelectAllRequested)

    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?,
        onAutofillRequested: (() -> Unit)?
    ) = base.showMenu(expand(rect), onCopyRequested, onPasteRequested, onCutRequested, onSelectAllRequested, onAutofillRequested)

    /** [rect] is in root coordinates. */
    private fun expand(rect: Rect): Rect {
        val r = root()?.takeIf { it.isAttached } ?: return rect
        val bar = avoid()?.takeIf { it.isAttached } ?: return rect
        val barTop = r.localBoundingBoxOf(bar, clipBounds = false).top
        // Only when the bar is above the selection (it always is, unless clamped on screen).
        if (barTop >= rect.top) return rect
        return Rect(rect.left, barTop, rect.right, rect.bottom)
    }
}
