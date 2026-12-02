package input

import androidx.compose.ui.geometry.Offset
import hex.Hex
import layout.FlatLayout
import layout.Point
import grid.HexGrid
import grid.Tile
import gridrender.prismGeometry

fun pickHex(
    mouse: Offset,
    grid: HexGrid<Tile>,
    origin: Point,
    hexSize: Float,
    squash: Float,
    heightStep: Float,
    rotation: Int = 0,
    heightOf: (Hex, Tile) -> Float = { _, tile -> tile.height.toFloat()}
): Hex? {
    val layout = FlatLayout(hexSize)

    return grid.entries
        .map { (hex, tile) -> Triple(hex, tile, layout.hexToPixel(hex.rotated(rotation))) }
        .sortedByDescending { it.third.y }
        .firstOrNull { (hex, tile, p) ->
            val geo = prismGeometry(
                center = Point(origin.x + p.x, origin.y + p.y * squash),
                hexSize = hexSize,
                height =  heightOf(hex, tile) * heightStep,
                squash = squash
            )
            pointInConvexPolygon(mouse, geo.top) ||
                geo.sideFaces.any { pointInConvexPolygon(mouse, it) }
        }
        ?.first
}

fun pointInConvexPolygon(p: Offset, poly: List<Offset>): Boolean{
    var sign = 0
    for(i in poly.indices)
    {
        val a = poly[i]
        val b = poly[(i + 1) % poly.size]
        val cross = (b.x - a.x) * (p.y - a.y) - (b.y - a.y) * (p.x - a.x)
        val s = when {
            cross > 0f -> 1
            cross < 0f -> -1
            else -> 0
        }
        if(s != 0)
        {
            if(sign == 0) sign = s
            else if(s != sign) return false
        }
    }
    return true
}

