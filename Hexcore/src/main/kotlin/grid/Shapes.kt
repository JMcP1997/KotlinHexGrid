package grid

import hex.*

fun hexagonShape(radius: Int): List<Hex> = buildList {
    for (q in -radius..radius)
        for(r in maxOf(-radius, -q - radius)..minOf(radius, -q - radius))
            add(Hex(q, r))
}

fun parallelogramShape(width: Int, height: Int): List<Hex> =
    buildList { for (q in 0 until width) for (r in 0 until height) add(Hex(q, r))}

fun rectangleShape(cols: Int, rows: Int): List<Hex> = buildList {
    for(col in 0 until cols)
        for(row in 0 until rows)
        {
            val q = col
            val r = row - (col - (col and 1)) / 2
            add(Hex(q, r))
        }
}
