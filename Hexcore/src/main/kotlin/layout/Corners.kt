package layout

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class Orientation { POINTY, FLAT }

fun hexCorner(
    center: Point,
    size: Float,
    i: Int,
    orientation: Orientation = Orientation.FLAT
): Point {
    val angleDegree = 60.0 * i - if(orientation == Orientation.POINTY) 30.0 else 0.0
    val angleRad = PI / 180.0 * angleDegree
    return Point(
        center.x + size * cos(angleRad).toFloat(),
        center.y + size * sin(angleRad).toFloat()
    )
}

fun hexCorners(
    center: Point,
    size: Float,
    orientation: Orientation = Orientation.FLAT
): List<Point> = (0..5).map { hexCorner(center, size, it, orientation)}

