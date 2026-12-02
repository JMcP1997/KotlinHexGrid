package state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import grid.HexGrid
import grid.MapCode
import grid.Terrain
import grid.Tile
import grid.hexagonShape
import hex.Hex
import kotlin.random.Random

class MapState(initial: HexGrid<Tile>) {

    private var backing = initial
    private var version by mutableIntStateOf(0)

    /** Reading this inside a draw block or composable subscribes it to edits. */
    val grid: HexGrid<Tile>
        @Suppress("UNUSED_EXPRESSION")
        get() {
            version
            return backing
        }

    /** Distance from the center to the farthest tile. Updates after every edit. */
    val radius: Int
        get() = grid.maxDistanceFrom(Hex.ORIGIN)
    val revision: Int
        get() = version

    fun raise(hex: Hex) = update(hex) { it.raised() }
    fun lower(hex: Hex) = update(hex) { it.lowered() }
    fun paint(hex: Hex, terrain: Terrain) = update(hex) { it.copy(terrain = terrain) }

    /** Adds a ring of flat grass tiles around the map. Existing tiles are untouched. */
    fun grow() {
        val r = radius
        if (r >= MAX_RADIUS) return
        hexagonShape(r + 1).forEach { if (it !in backing) backing[it] = Tile() }
        version++
    }

    /** Removes the outermost ring of tiles. */
    fun shrink() {
        val r = radius
        if (r <= MIN_RADIUS) return
        backing.hexes
            .filter { it.distanceTo(Hex.ORIGIN) >= r }
            .forEach { backing.remove(it) }
        version++
    }

    /** The whole map as a shareable text code. */
    fun toCode(): String = MapCode.encode(backing)

    /** Replaces the map with the one in [code]. Returns false (and changes nothing) if it's invalid. */
    fun loadCode(code: String): Boolean {
        val decoded = MapCode.decode(code) ?: return false
        replace(decoded)
        return true
    }

    /** New random map. Keeps the current size unless told otherwise. */
    fun randomize(radius: Int = this.radius) = replace(randomGrid(radius, Random.nextInt()))

    /** Flat grass map. Keeps the current size unless told otherwise. */
    fun reset(radius: Int = this.radius) = replace(flatGrid(radius))

    private fun update(hex: Hex, change: (Tile) -> Tile) {
        val tile = backing[hex] ?: return
        backing[hex] = change(tile)
        version++
    }

    private fun replace(newGrid: HexGrid<Tile>) {
        backing = newGrid
        version++
    }

    companion object {
        const val MIN_RADIUS = 1
        const val MAX_RADIUS = 20

        fun random(radius: Int, seed: Int = 42) = MapState(randomGrid(radius, seed))

        private fun randomGrid(radius: Int, seed: Int): HexGrid<Tile> {
            val random = Random(seed)
            return HexGrid<Tile>().apply {
                hexagonShape(radius).forEach { this[it] = Tile(height = random.nextInt(0, 4)) }
            }
        }

        private fun flatGrid(radius: Int): HexGrid<Tile> =
            HexGrid<Tile>().apply {
                hexagonShape(radius).forEach { this[it] = Tile() }
            }
    }
}
