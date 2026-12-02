package state

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import grid.HexGrid
import grid.Tile
import hex.Hex
import kotlin.math.abs
import kotlin.math.exp

class HeightAnimation(private val speed: Float = 12f) {

    private val shown = mutableMapOf<Hex, Float>()
    private var tick by mutableIntStateOf(0)


    //subscribe to the animation and include the desired height
    @Suppress("UNUSED_EXPRESSION")
    fun heightOf(hex: Hex, tile: Tile): Float {
        tick
        return shown[hex] ?: tile.height.toFloat()
    }

    //The actual animation, true while still moving, false when done
    //Move tile toward 'real' height

    fun step(grid: HexGrid<Tile>, dtSeconds: Float): Boolean {
        val dt = dtSeconds.coerceIn(0f, MAX_DT)
        val ease = 1f - exp(-speed * dt)

        shown.keys.retainAll(grid.hexes) //Ditch non-existant tiles

        var changed = false
        var moving = false
        for ((hex, tile) in grid.entries)
        {
            val target = tile.height.toFloat()
            val current = shown[hex] ?: target
            val next =
                if(abs(target - current) < SNAP) target
            else current + (target - current) * ease

            if(next != current) changed = true
            if(next != target) moving = true
            shown[hex] = next
        }

        if(changed) tick++
        return moving
    }

    companion object {
        private const val SNAP = .01f
        private const val MAX_DT = .05f
    }
}
