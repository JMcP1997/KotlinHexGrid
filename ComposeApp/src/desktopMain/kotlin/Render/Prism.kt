package Render

import Render.drawHexPrism
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import layout.Orientation
import layout.Point
import layout.hexCorners

private fun facePath(pts: List<Offset>) = Path().apply {
    moveTo(pts[0].x, pts[0].y)
    for (k in 1 until pts.size) lineTo(pts[k].x, pts[k].y)
    close()
}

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


//Test Run
@Composable
fun DrawHexPrism() {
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
