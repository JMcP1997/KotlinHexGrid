package grid

import hex.Hex

object MapCode {
    private const val PREFIX = "HG1:"
    
    fun encode(grid: HexGrid<Tile>): String = 
        PREFIX + grid.entries.entries
            .sortedWith (compareBy<Map.Entry<Hex, Tile>>({ it.key.q}, {it.key.r }))
            .joinToString(";") { (hex, tile) ->
                "${hex.q},${hex.r},${tile.height},${codeOf(tile.terrain)}"
            }

    fun decode(code: String): HexGrid<Tile>? {
        val text = code.filterNot { it.isWhitespace() }
        if(!text.startsWith(PREFIX)) return null

        var cells = text.removePrefix(PREFIX).split(";").filter { it.isNotEmpty() }
        if(cells.isEmpty()) return null

        val grid = HexGrid<Tile>()
        for (cell in cells)
        {
            val parts = cell.split(",")
            if(parts.size != 4) return null

            val q = parts[0].toIntOrNull() ?: return null
            val r = parts[1].toIntOrNull() ?: return null
            val height = parts[2].toIntOrNull() ?: return null
            val terrain = terrainOf(parts[3]) ?: return null

            grid[Hex(q, r)] = Tile(height.coerceIn(0, Tile.MAX_HEIGHT), terrain)
        }
        return grid
    }

    private fun codeOf(t: Terrain): String = when (t) {
        Terrain.GRASS -> "G"
        Terrain.WATER -> "W"
        Terrain.STONE -> "S"
        Terrain.SAND -> "D"
    }

    private fun terrainOf(c: String): Terrain? =
        Terrain.entries.firstOrNull { codeOf(it) == c}
}
