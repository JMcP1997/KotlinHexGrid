package hexcore

import kotlin.math.abs

//We use val instead of var because the size of a hex won't change after initialization
data class Hex(val q: Int, val r: Int)
{
    val s: Int get() = -q - r; //This is a computed value that can help in hex-grid math
    //q + r + s = 0

    operator fun plus(other: Hex) = Hex(q + other.q,  r + other.r)
    operator fun minus(other: Hex) = Hex(q - other.q, r - other.r)
    //Two important definitions for the plus and minus operator in hex-grid math

    fun neighbor(direction: Direction) = Hex(q + direction.dq, r + direction.dr)

    fun neighbors(): List<Hex> = Direction.entries.map { neighbor(it) }
    //Direction.entries is just all the Direction enum values
        //.map runs the following code once per enum
    //'it' is the auto name for any single item in a lambda expression
        //So { neighbor(it) } for a given hex is the neighbor in each direction

    fun distanceTo(other: Hex): Int {
        val d = this - other
        return (abs(d.q) + abs(d.r) + abs(d.s)) / 2
        //because q + r + s = 0, any step in one direction means the opposite step in another direction
        //ergo every one step is actually two steps in 3D space
    }
}
