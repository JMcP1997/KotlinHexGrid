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
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isTertiaryPressed
import androidx.compose.ui.input.pointer.positionChange
import gridrender.drawGrid
import input.pickHex
import layout.Point
import state.MapState
import state.Camera
import kotlin.math.exp

//Test Run
@Composable
fun HexGridDemo() {
    val baseHexSize = 40f
    val squash = .55F
    val baseHeightStep = 20f

    val map = remember { MapState.random(4) }
    val camera = remember { Camera()  }
    var tool by remember { mutableStateOf<Tool>(Tool.Height) }
    var mouse by remember { mutableStateOf<Offset?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    fun canvasCenter() = Offset(canvasSize.width / 2f, canvasSize.height / 2f)
    fun viewOrigin() = Point(canvasCenter().x + camera.pan.x, canvasCenter().y + camera.pan.y)
    fun viewHexSize() = baseHexSize * camera.zoom
    fun viewHeightStep() = baseHeightStep * camera.zoom

    val hovered = mouse?.let { pickHex(it, map.grid, viewOrigin(), viewHexSize(), squash, viewHeightStep(), camera.rotation)}

    Column(Modifier.fillMaxSize())
    {
        Toolbar(
            current = tool,
            onSelect = { tool = it },
            modifier = Modifier.fillMaxWidth(),
            onRotate = { camera.rotateBy(it) },
            onResetView = {camera.reset()}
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
                        val change = event.changes.first()
                        val position = change.position

                        val panning = event.buttons.isTertiaryPressed ||
                            (event.buttons.isPrimaryPressed && event.keyboardModifiers.isCtrlPressed)

                        when (event.type){
                            PointerEventType.Enter -> mouse = position

                            PointerEventType.Move -> {
                                mouse = position
                                if(panning) camera.panBy(change.positionChange())
                            }

                            PointerEventType.Exit -> mouse = null

                            PointerEventType.Scroll -> {
                                val factor = exp(-change.scrollDelta.y * .1f)
                                camera.zoomAt(factor, position, canvasCenter())
                            }

                            PointerEventType.Press -> {
                                if(!panning)
                                {
                                    val hex = pickHex(
                                        position, map.grid,
                                        viewOrigin(), viewHexSize(), squash, viewHeightStep(), camera.rotation
                                    )
                                    if (hex != null)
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
            }
    ) {
        drawGrid(
            grid = map.grid,
            hexSize = viewHexSize(),
            origin = viewOrigin(),
            squash = squash,
            heightStep = viewHeightStep(),
            hovered = hovered,
            rotation = camera.rotation
        )
    }
}}
