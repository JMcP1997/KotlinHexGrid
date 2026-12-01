package grid


enum class Terrain { GRASS, WATER, STONE, SAND}
data class Tile(
    val height: Int = 0,
        val terrain: Terrain = Terrain.GRASS
) {
    fun raised() = copy(height = (height + 1).coerceAtMost(MAX_HEIGHT))
    fun lowered() = copy(height = (height - 1).coerceAtLeast(0))

    companion object {
        const val MAX_HEIGHT = 8
    }
}
