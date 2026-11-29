package layout

import hex.FractionalHex
import kotlin.math.sqrt
import hex.Hex

class FlatLayout(val size: Float, val origin: Point = Point(0f, 0f))
{
    private val sqrt3 = sqrt(3.0).toFloat()

    fun hexToPixel(h: Hex) = Point(
        origin.x + size * (1.5f * h.q),
        origin.y + size * (sqrt3 / 2f * h.q + sqrt3 * h.r)
    )

    fun pixelToFractional(p: Point) : FractionalHex {
        val x = (p.x - origin.x) / size
        val y = (p.y - origin.y) / size
        return FractionalHex(
            q = (2.0 / 3.0 * x),
            r = (-1.0 / 3.0 * x +  sqrt3 / 3.0 * y)
        )
    }

    fun pixelToHex(p: Point) = pixelToFractional(p).roundToHex()

    fun corners(h: Hex) = hexCorners(hexToPixel(h), size)
}
