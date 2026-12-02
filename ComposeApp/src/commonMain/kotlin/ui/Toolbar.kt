package ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import grid.Terrain
import gridrender.terrainColor

sealed interface Tool {
    data object Height : Tool
    data object Lower: Tool
    data class Paint(val terrain: Terrain) : Tool
}

// Edit Grid Controls

@Composable
fun ToolPalette(
    current: Tool,
    onSelect: (Tool) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ToolButton("Raise", current == Tool.Height, null) {
            onSelect(Tool.Height)
        }
        ToolButton("Lower", current == Tool.Lower, null) {
            onSelect(Tool.Lower)
        }
        Terrain.entries.forEach { terrain ->
            ToolButton(
                label = terrain.name.lowercase().replaceFirstChar { it.uppercase() },
                selected = current == Tool.Paint(terrain),
                swatch = terrainColor(terrain)
            ) { onSelect(Tool.Paint(terrain)) }
        }
    }
}

// Edit Camera

@Composable
fun CameraControls(
    onRotate: (Int) -> Unit,
    onResetView: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ToolButton("Rotate left", false, null) { onRotate(-1) }
        ToolButton("Rotate right", false, null) { onRotate(1) }
        ToolButton("Reset view", false, null) { onResetView() }
    }
}

// Export/Import Controls

@Composable
fun CodeControls(
    onCopyCode: () -> Unit,
    onPasteCode: () -> Unit,
    status: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (status != null) {
            BasicText(
                status,
                style = TextStyle(color = Color.DarkGray, fontSize = 14.sp)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToolButton("Copy code", false, null) { onCopyCode() }
            ToolButton("Paste code", false, null) { onPasteCode() }
        }
    }
}

// Map Controls

@Composable
fun MapControls(
    onRandomize: () -> Unit,
    onResetMap: () -> Unit,
    modifier: Modifier = Modifier,
    radius: Int = 0,
    onSmaller: () -> Unit= {},
    onLarger: () -> Unit = {}
) {
    Column(
        modifier.padding(8.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ){
            ToolButton("Smaller", false, null) { onSmaller() }
            BasicText(
                "Size: $radius",
                style = TextStyle(color = Color.DarkGray, fontSize = 14.sp)
            )
            ToolButton("Larger", false, null) { onLarger() }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToolButton("Randomize", false, null) { onRandomize() }
            ToolButton("Reset map", false, null) { onResetMap() }
        }
    }
}

// ---------- Shared button ----------

@Composable
private fun ToolButton(
    label: String,
    selected: Boolean,
    swatch: Color?,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .background(
                if (selected) Color(0xFF333333) else Color(0xFFDDDDDD),
                RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (swatch != null) {
            Box(Modifier.size(14.dp).background(swatch, CircleShape))
        }
        BasicText(
            label,
            style = TextStyle(
                color = if (selected) Color.White else Color.Black,
                fontSize = 14.sp
            )
        )
    }
}
