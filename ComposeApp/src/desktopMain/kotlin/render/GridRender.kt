package gridrender

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import grid.*
import layout.*
import hex.Hex


fun Point.toOffset() = Offset(x, y)

/**
 * Draws every tile in the grid as a prism, back to front.
 * The grid payload is the tile height in steps (height * heightStep pixels).
 *
 * @param origin screen position of hex (0, 0)'s base center
 */
fun DrawScope.drawGrid(
    grid: HexGrid<Int>,
    hexSize: Float,
    origin: Point,
    squash: Float = 0.55f,
    heightStep: Float = 20f,
    hovered: Hex? = null,
    lowColor: Color = Color(0xFF8ECAE6),
    highColor: Color = Color(0xFFF4E285)
) {
    val layout = FlatLayout(hexSize)            // origin (0,0); we offset below
    val maxHeight = grid.entries.values.maxOrNull() ?: 0

    grid.entries
        .map { (hex, h) -> Triple(hex, h, layout.hexToPixel(hex)) }
        .sortedBy { it.third.y }                // lower on screen = nearer = drawn later
        .forEach { (hex, h, p) ->
            val t = if (maxHeight == 0) 0f else h / maxHeight.toFloat()
            val baseColor = lerp(lowColor, highColor, t)
            val topColor =
                if (hex == hovered)
                    lerp(baseColor, Color.White, 0.3f)
                else baseColor

            drawHexPrism(
                center = Point(origin.x + p.x, origin.y + p.y * squash),
                hexSize = hexSize,
                height = h * heightStep,
                squash = squash,
                topColor = topColor,
                leftColor = lerp(topColor, Color.Black, 0.20f),   // light from upper left
                frontColor = lerp(topColor, Color.Black, 0.35f),
                rightColor = lerp(topColor, Color.Black, 0.50f)
            )
        }
}

