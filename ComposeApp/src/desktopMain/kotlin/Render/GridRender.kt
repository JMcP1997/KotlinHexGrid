package Render

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import kotlin.random.Random
import grid.*
import layout.*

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
    lowColor: Color = Color(0xFF8ECAE6),
    highColor: Color = Color(0xFFF4E285)
) {
    val layout = FlatLayout(hexSize)            // origin (0,0); we offset below
    val maxHeight = grid.entries.values.maxOrNull() ?: 0

    grid.entries
        .map { (hex, h) -> Triple(hex, h, layout.hexToPixel(hex)) }
        .sortedBy { it.third.y }                // lower on screen = nearer = drawn later
        .forEach { (_, h, p) ->
            val t = if (maxHeight == 0) 0f else h / maxHeight.toFloat()
            val topColor = lerp(lowColor, highColor, t)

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

//Test Run
@Composable
fun HexGridDemo() {
    // Built once, not on every recomposition
    val grid = remember {
        val random = Random(42)
        HexGrid<Int>().apply {
            hexagonShape(4).forEach { this[it] = random.nextInt(0, 4) }
        }
    }

    Canvas(Modifier.fillMaxSize()) {
        drawGrid(
            grid = grid,
            hexSize = 40f,
            origin = Point(size.width / 2, size.height / 2)
        )
    }

}
