package gridrender

import gridrender.drawHexPrism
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

class PrismGeometry(val base: List<Offset>, val top: List<Offset>)
{
    val sideFaces: List<List<Offset>> =
        listOf(0 to 1, 1 to 2, 2 to 3).map { (i, j) ->
            listOf(base[i], base[j], top[j], top[i])
        }
}

fun prismGeometry(center: Point, hexSize: Float, height: Float, squash: Float): PrismGeometry {
    val base = hexCorners(center, hexSize).map {
        Offset(it.x, center.y + (it.y - center.y) * squash)
    }
    val top = base.map { Offset(it.x, it.y - height) }
    return PrismGeometry(base, top)
}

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
    val geo = prismGeometry(center, hexSize, height, squash)
    val stroke = Stroke(width = 1.5f)

    val sideColors = listOf(rightColor, frontColor, leftColor)
    for((face, color) in geo.sideFaces.zip(sideColors))
    {
        val path = facePath(face)
        drawPath(path, color)
        drawPath(path, outline, style = stroke)
    }

    // Top last so it covers the upper edges of the sides
    val topFace = facePath(geo.top)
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
