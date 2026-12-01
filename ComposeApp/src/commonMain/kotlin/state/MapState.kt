package state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import grid.HexGrid
import grid.Terrain
import grid.Tile
import grid.hexagonShape
import hex.Hex
import kotlin.random.Random

class MapState(private val backing: HexGrid<Tile>) {

    private var version by mutableIntStateOf(0)
    //have 'Compose' listen to edits of this value (skip the boilerplate with the 'by' keyword)

    val grid: HexGrid<Tile>
    @Suppress("UNUSED_EXPRESSION") //We only need version read, not operated on, supress the warning
    get()
    {
        version //simply reading this value subscribes the caller to the MutableState
        return backing
    }

    fun raise(hex: Hex) = update(hex) { it.raised() }
    fun lower(hex: Hex) = update(hex) { it.lowered() }
    fun paint(hex: Hex, terrain: Terrain) = update(hex) { it.copy(terrain = terrain) }

    private fun update(hex: Hex, change: (Tile) -> Tile)
    {
        val tile = backing[hex] ?: return
        backing[hex] = change(tile)
        version ++
    }

    companion object {
        fun random(radius: Int, seed: Int = 42): MapState {
            val random = Random(seed)
            val g = HexGrid<Tile>()
            hexagonShape(radius).forEach { g[it] = Tile(height = random.nextInt(0, 4)) }
            return MapState(g)
        }
    }

}
