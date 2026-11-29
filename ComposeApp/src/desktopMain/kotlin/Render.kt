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
import hex.*
import grid.*
import layout.*

// ---------- Helpers ----------

fun Point.toOffset() = Offset(x, y)

private fun facePath(pts: List<Offset>) = Path().apply {
    moveTo(pts[0].x, pts[0].y)
    for (k in 1 until pts.size) lineTo(pts[k].x, pts[k].y)
    close()
}

// ---------- One prism ----------

/**
 * Draws a single flat-top hex prism.
 *
 * @param center   screen position of the hex's base center (already projected)
 * @param hexSize  corner-to-center distance
 * @param height   extrusion in pixels
 * @param squash   vertical tilt factor (1.0 = top-down, ~0.5 = tilted)
 */
fun DrawScope.drawHexPrism(
    center: Point,
    hexSize: Float,
    height: Float,
    squash: Float = 0.55f,
    topColor: Color,
    leftColor: Color,
    frontColor: Color,
    rightColor: Color,
    outline: Color = Color.Black
) {
    // Base outline, with y squashed toward the center
    val base = hexCorners(center, hexSize, Orientation.FLAT).map {
        Offset(it.x, center.y + (it.y - center.y) * squash)
    }
    // Top outline: same shape shifted up (screen y points down)
    val top = base.map { Offset(it.x, it.y - height) }

    val stroke = Stroke(width = 1.5f)

    // Flat-top corners: 0 = right, 1 = lower right, 2 = lower left, 3 = left.
    // Visible sides are the edges 0-1 (right), 1-2 (front), 2-3 (left).
    val sides = listOf(
        Triple(0, 1, rightColor),
        Triple(1, 2, frontColor),
        Triple(2, 3, leftColor)
    )
    for ((i, j, color) in sides) {
        val face = facePath(listOf(base[i], base[j], top[j], top[i]))
        drawPath(face, color)
        drawPath(face, outline, style = stroke)
    }

    // Top last so it covers the upper edges of the sides
    val topFace = facePath(top)
    drawPath(topFace, topColor)
    drawPath(topFace, outline, style = stroke)
}

// ---------- A whole grid ----------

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

// ---------- Demos ----------

@Composable
fun HexPrismDemo() {
    Canvas(Modifier.fillMaxSize()) {
        val prismHeight = 60f
        drawHexPrism(
            center = Point(size.width / 2, size.height / 2 + prismHeight / 2),
            hexSize = 120f,
            height = prismHeight,
            topColor = Color(0xFF8ECAE6),
            leftColor = Color(0xFF4A90A8),
            frontColor = Color(0xFF3A7D94),
            rightColor = Color(0xFF2E6F86)
        )
    }
}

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
