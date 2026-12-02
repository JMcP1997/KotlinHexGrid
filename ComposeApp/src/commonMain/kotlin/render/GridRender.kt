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

fun terrainColor(terrain: Terrain): Color = when(terrain)
{
    Terrain.GRASS -> Color(0xFF6BAA5A)
    Terrain.WATER -> Color(0xFF4A90C2)
    Terrain.STONE -> Color(0xFF9AA0A6)
    Terrain.SAND -> Color(0xFFE3CE8A)
}

fun DrawScope.drawGrid(
    grid: HexGrid<Tile>,
    hexSize: Float,
    origin: Point,
    squash: Float = 0.55f,
    heightStep: Float = 20f,
    hovered: Hex? = null,
    rotation: Int = 0,
    heightOf: (Hex, Tile) -> Float = {_, tile -> tile.height.toFloat() }
) {
    val layout = FlatLayout(hexSize)            // origin (0,0); we offset below

    grid.entries
        .map { (hex, tile) -> Triple(hex, tile, layout.hexToPixel(hex.rotated(rotation))) }
        .sortedBy { it.third.y }                // lower on screen = nearer = drawn later
        .forEach { (hex, tile, p) ->
            val base = terrainColor(tile.terrain)
            val topColor = if(hex == hovered) lerp(base, Color.White, 0.3f) else base

            drawHexPrism(
                center = Point(origin.x + p.x, origin.y + p.y * squash),
                hexSize = hexSize,
                height = heightOf(hex, tile) * heightStep,
                squash = squash,
                topColor = topColor,
                leftColor = lerp(base, Color.Black, 0.20f), // light from upper left
                frontColor = lerp(base, Color.Black, .35f),
                rightColor =  lerp(base, Color.Black, .5f)
            )
        }
}

