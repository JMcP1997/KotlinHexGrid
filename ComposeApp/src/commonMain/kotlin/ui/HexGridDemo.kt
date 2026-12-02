package ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isTertiaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.IntSize
import gridrender.drawBackground
import gridrender.drawGrid
import hex.Hex
import input.pickHex
import kotlin.math.exp
import layout.Point
import state.Camera
import state.HeightAnimation
import state.MapState

@Composable
fun HexGridDemo() {
    val baseHexSize = 40f
    val squash = 0.55f
    val baseHeightStep = 20f

    val map = remember { MapState.random(4) }
    val camera = remember { Camera() }
    val animator = remember { HeightAnimation() }
    val clipboard = LocalClipboardManager.current
    var tool by remember { mutableStateOf<Tool>(Tool.Height) }
    var mouse by remember { mutableStateOf<Offset?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var status by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(map.revision) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = (now - last) / 1_000_000_000f
            last = now
            if (!animator.step(map.grid, dt)) break
        }
    }

    fun canvasCenter() = Offset(canvasSize.width / 2f, canvasSize.height / 2f)
    fun viewOrigin() = Point(canvasCenter().x + camera.pan.x, canvasCenter().y + camera.pan.y)
    fun viewHexSize() = baseHexSize * camera.zoom
    fun viewHeightStep() = baseHeightStep * camera.zoom

    // NEW: one place that applies the current tool, shared by mouse clicks and touch taps
    fun applyTool(hex: Hex, primary: Boolean, secondary: Boolean) {
        when (val t = tool) {
            Tool.Height -> {
                if (primary) map.raise(hex)
                else if (secondary) map.lower(hex)
            }
            Tool.Lower -> {
                if (primary) map.lower(hex)
            }
            is Tool.Paint -> {
                if (primary) map.paint(hex, t.terrain)
            }
        }
    }

    fun pick(position: Offset): Hex? = pickHex(
        position, map.grid,
        viewOrigin(), viewHexSize(), squash, viewHeightStep(),
        camera.rotation,
        heightOf = animator::heightOf
    )

    val hovered = mouse?.let { pick(it) }

    Box(Modifier.fillMaxSize()) {

        Canvas(
            Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }

                // Mouse (desktop)
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.first()
                            if (change.type != PointerType.Mouse) continue      // NEW: touch has its own handler

                            val position = change.position
                            val panning = event.buttons.isTertiaryPressed ||
                                (event.buttons.isPrimaryPressed && event.keyboardModifiers.isCtrlPressed)

                            when (event.type) {
                                PointerEventType.Enter -> mouse = position

                                PointerEventType.Move -> {
                                    mouse = position
                                    if (panning) camera.panBy(change.positionChange())
                                }

                                PointerEventType.Exit -> mouse = null

                                PointerEventType.Scroll -> {
                                    val factor = exp(-change.scrollDelta.y * 0.1f)
                                    camera.zoomAt(factor, position, canvasCenter())
                                }

                                PointerEventType.Press -> {
                                    if (!panning) {
                                        val hex = pick(position)
                                        if (hex != null) {
                                            applyTool(
                                                hex,
                                                primary = event.buttons.isPrimaryPressed,
                                                secondary = event.buttons.isSecondaryPressed
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // NEW: Touch (phones): tap = apply tool, drag = pan, pinch = zoom
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (down.type != PointerType.Touch) return@awaitEachGesture

                        var dragging = false
                        var multiTouch = false

                        while (true) {
                            val event = awaitPointerEvent()
                            val pressedCount = event.changes.count { it.pressed }
                            if (pressedCount == 0) break
                            if (pressedCount > 1) multiTouch = true

                            if (!dragging) {
                                val moved = (event.changes.first().position - down.position).getDistance()
                                if (multiTouch || moved > viewConfiguration.touchSlop) dragging = true
                            }

                            if (dragging) {
                                val zoom = event.calculateZoom()
                                val pan = event.calculatePan()
                                val centroid = event.calculateCentroid(useCurrent = true)

                                camera.panBy(pan)
                                if (zoom != 1f) camera.zoomAt(zoom, centroid, canvasCenter())

                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        }

                        if (!dragging) {
                            val hex = pick(down.position)
                            if (hex != null) applyTool(hex, primary = true, secondary = false)
                        }
                    }
                }
        ) {
            drawBackground()
            drawGrid(
                grid = map.grid,
                hexSize = viewHexSize(),
                origin = viewOrigin(),
                squash = squash,
                heightStep = viewHeightStep(),
                hovered = hovered,
                rotation = camera.rotation,
                heightOf = animator::heightOf
            )
        }

        // Controls, kept clear of system bars. Insets are zero on desktop.
        Box(Modifier.fillMaxSize().safeDrawingPadding()) {

            ToolPalette(
                current = tool,
                onSelect = { tool = it },
                modifier = Modifier.align(Alignment.TopStart)
            )

            CameraControls(
                onRotate = { camera.rotateBy(it) },
                onResetView = { camera.reset() },
                modifier = Modifier.align(Alignment.TopEnd)
            )

            CodeControls(
                onCopyCode = {
                    clipboard.setText(AnnotatedString(map.toCode()))
                    status = "Map code copied"
                },
                onPasteCode = {
                    val text = clipboard.getText()?.text
                    status = when {
                        text == null -> "Clipboard is empty"
                        map.loadCode(text) -> "Map loaded"
                        else -> "That isn't a valid map code"
                    }
                },
                status = status,
                modifier = Modifier.align(Alignment.BottomStart)
            )

            MapControls(
                onRandomize = { map.randomize(); status = null },
                onResetMap = { map.reset(); status = null },
                radius = map.radius,
                onSmaller = { map.shrink() },
                onLarger = { map.grow() },
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
    }
}
