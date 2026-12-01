package hex

import kotlin.test.Test
import kotlin.test.assertEquals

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
}
