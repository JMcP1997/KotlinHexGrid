package ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import grid.HexGrid
import grid.hexagonShape
import gridrender.drawGrid
import hex.Hex
import input.pickHex
import layout.Point
import kotlin.random.Random

//Test Run
@Composable
fun HexGridDemo() {
    val hexSize = 40f
    val squash = .55F
    val heightStep = 20f

    // Built once, not on every recomposition
    val grid = remember {
        val random = Random(42)
        HexGrid<Int>().apply {
            hexagonShape(4).forEach { this[it] = random.nextInt(0, 4) }
        }
    }
    var mouse by remember {
        mutableStateOf<Offset?>(null)
    }

    Canvas(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        //awaitPointerEvent pauses until the next event, not CPU dangerous
                        val event = awaitPointerEvent()
                        val position = event.changes.first().position

                        when (event.type) {
                            PointerEventType.Move,
                            PointerEventType.Enter -> mouse = position

                            PointerEventType.Exit -> mouse = null
                        }
                    }
                }
            }) {
        val origin = Point(size.width / 2, size.height / 2)

        val hovered: Hex? = mouse
            ?.let { pickHex(it, grid, origin, hexSize, squash, heightStep) }
            ?.takeIf { it in grid }

        drawGrid(
            grid = grid,
            hexSize = hexSize,
            origin = origin,
            squash = squash,
            heightStep = heightStep,
            hovered = hovered
        )
    }
}
