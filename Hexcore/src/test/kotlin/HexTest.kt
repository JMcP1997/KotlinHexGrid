package hex

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import grid.*

class HexTest {

    @Test //mark as test function
    fun hexesWithSameCoordinatesAreEqual()
    {
        //Leverage the data class to assert that two hexes with the same q and r values are equal
        assertEquals(Hex(1, 2), Hex(1, 2))
    }

    @Test
    fun rotation()
    {
        val h = Hex(2, -1)
        assertEquals(h, h.rotated(6))
        assertEquals(h, h.rotated(2).rotated(-2))
        assertEquals(Hex.DIRECTIONS[5], hex.DIRECTIONS[0].rotated(1))
    }

    @Test
    fun mapCodeRoundTrip() {
        val g = HexGrid<Tile>()
        hexagonShape(2).forEach {
            g[it] = Tile(height = it.q + 2, terrain = Terrain.entries[(it.r + 2) % 4])
        }
        assertEquals(g.entries, MapCode.decode(MapCode.encode(g))?.entries)
    }

    @Test
    fun mapCodeRejectsGarbage()
    {
        assertNull(MapCode.decode("hello"))
        assertNull(MapCode.decode("HG1:1,2,x,G"))
        assertNull(MapCode.decode("HG1:"))
    }
}
