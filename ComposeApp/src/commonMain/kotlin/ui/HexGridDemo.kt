package ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isPrimaryPressed
import gridrender.drawGrid
import input.pickHex
import layout.Point
import state.MapState

//Test Run
@Composable
fun HexGridDemo() {
    val hexSize = 40f
    val squash = .55F
    val heightStep = 20f

    val map = remember { MapState.random(4) }
    var tool by remember { mutableStateOf<Tool>(Tool.Height) }
    var mouse by remember { mutableStateOf<Offset?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val origin = Point(canvasSize.width / 2f, canvasSize.height / 2f)
    val hovered = mouse?.let { pickHex(it, map.grid, origin, hexSize, squash, heightStep)}

    Column(Modifier.fillMaxSize())
    {
        Toolbar(
            current = tool,
            onSelect = { tool = it },
            modifier = Modifier.fillMaxWidth()
        )


    Canvas(
        Modifier
            .fillMaxSize()
            .onSizeChanged { canvasSize = it }
            .pointerInput(canvasSize) {
                awaitPointerEventScope {
                    while (true) {
                        //awaitPointerEvent pauses until the next event, not CPU dangerous
                        val event = awaitPointerEvent()
                        val position = event.changes.first().position

                        when (event.type) {
                            PointerEventType.Move,
                            PointerEventType.Enter -> mouse = position

                            PointerEventType.Exit -> mouse = null

                            PointerEventType.Press -> {
                                val hex = pickHex(position, map.grid, origin, hexSize, squash, heightStep)
                                if(hex != null)
                                {
                                    val primary = event.buttons.isPrimaryPressed
                                    val secondary = event.buttons.isSecondaryPressed
                                    when(val t = tool)
                                    {
                                        Tool.Height -> {
                                            if(primary) map.raise(hex)
                                            else if (secondary) map.lower(hex)
                                        }
                                        is Tool.Paint -> {
                                            if(primary) map.paint(hex, t.terrain)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
    ) {
        drawGrid(
            grid = map.grid,
            hexSize = hexSize,
            origin = origin,
            squash = squash,
            heightStep = heightStep,
            hovered = hovered
        )
    }
}}
