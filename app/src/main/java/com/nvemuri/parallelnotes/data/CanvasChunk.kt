package com.nvemuri.parallelnotes.data
import androidx.compose.ui.geometry.Rect

/**
 * One 512×512 tile of the canvas's raster cache: committed strokes and images drawn into a
 * bitmap. ~1 MB each, so only make them where something is drawn (text boxes draw nothing
 * here) and recycle them when they're dropped.
 */
class CanvasChunk (val gridX: Int, val gridY: Int, val chunkSize: Int) {
    val bitmap = android.graphics.Bitmap.createBitmap(
        chunkSize, chunkSize, android.graphics.Bitmap.Config.ARGB_8888
    )
    val canvas = android.graphics.Canvas(bitmap)

    // coordinates of this chunk
    val bounds = Rect(
        left = (gridX * chunkSize).toFloat(),
        top = (gridY * chunkSize).toFloat(),
        right = ((gridX + 1) * chunkSize).toFloat(),
        bottom = ((gridY + 1) * chunkSize).toFloat()
    )

    /** Free the 1 MB of pixels now rather than whenever the GC gets to it. Never draw it after. */
    fun recycle() {
        bitmap.recycle()
    }

    fun clear() {
        canvas.drawColor(android.graphics.Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)
    }
}