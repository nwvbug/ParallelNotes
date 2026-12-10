package com.nvemuri.parallelnotes.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Format-bar icons for adding and deleting a table column: a two-column grid with a plus or
 * minus beside it. Material Icons has nothing for these. Drawn as black strokes; Icon's tint
 * recolours them.
 */
object TableIcons {
    val AddColumn: ImageVector by lazy { build("AddColumn") { moveTo(15.5f, 12f); lineTo(22f, 12f); moveTo(18.75f, 8.75f); lineTo(18.75f, 15.25f) } }
    val DeleteColumn: ImageVector by lazy { build("DeleteColumn") { moveTo(15.5f, 12f); lineTo(22f, 12f) } }

    private fun build(name: String, sign: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // The grid: an outline split into two columns, with a header line.
                moveTo(3f, 4f); lineTo(13f, 4f); lineTo(13f, 20f); lineTo(3f, 20f); close()
                moveTo(8f, 4f); lineTo(8f, 20f)
                moveTo(3f, 9f); lineTo(13f, 9f)
                sign()
            }
        }.build()
}
