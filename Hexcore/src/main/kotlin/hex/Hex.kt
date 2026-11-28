package hex

import kotlin.math.abs
import kotlin.math.round

//We use val instead of var because the size of a hex won't change after initialization
data class Hex(val q: Int, val r: Int)
{
    val s: Int get() = -q - r; //This is a computed value that can help in hex-grid math
    //q + r + s = 0
    //Our grids will work on 3 axes as opposed to the normal two seen on square grids. Height is NOT an axis

    operator fun plus(other: Hex) = Hex(q + other.q,  r + other.r)
    operator fun minus(other: Hex) = Hex(q - other.q, r - other.r)
    operator fun times(k: Int) = Hex(q * k, r * k)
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

    companion object{
        val ORIGIN = Hex(0, 0)
        val DIRECTIONS = listOf(
            Hex(1, 0), Hex(1, -1), Hex(0, -1),
            Hex(-1, 0), Hex(-1, 1), Hex(0, 1)
        )
    }
}

data class FractionalHex(val q: Double, val r: Double)
{
    fun roundToHex() : Hex {
        val s = -q - r
        var rq = round(q)
        var rr = round(r)
        var rs = round(s)
        val dq = abs(rq - q)
        val dr = abs(rr - r)
        val ds = abs(rs - s)
        if(dq > dr && dq > ds) rq = -rr - rs
        else if(dr > ds) rr = -rq - rs
        return Hex(rq.toInt(), rr.toInt())
    }
}
