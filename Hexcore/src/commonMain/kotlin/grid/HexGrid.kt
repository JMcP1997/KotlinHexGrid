package grid

import hex.*
import layout.*

class HexGrid<T> {
    private val cells = mutableMapOf<Hex, T>()

    operator fun get(h: Hex): T? = cells[h]
    operator fun set(h: Hex, v: T) { cells[h] = v }
    fun remove(h: Hex) { cells.remove(h) }
    operator fun contains(h: Hex) = h in cells

    val hexes: Set<Hex> get() = cells.keys
    val entries: Map<Hex, T> get() = cells

    fun neighborsOf(h: Hex) = h.neighbors().filter { it in cells }
    fun maxDistanceFrom(center: Hex): Int =
        cells.keys.maxOfOrNull { it.distanceTo(center) } ?: 0
}
