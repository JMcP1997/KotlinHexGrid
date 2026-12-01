package ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import grid.Terrain
import gridrender.terrainColor
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

sealed interface Tool {
    data object Height: Tool
    data class Paint(val terrain: Terrain) : Tool
}

@Composable
fun Toolbar(
    current: Tool,
    onSelect: (Tool) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier.padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ToolButton("Raise/Lower", current == Tool.Height, null)
        {
            onSelect(Tool.Height)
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
                if(selected) Color(0xFF333333) else Color(0xFFDDDDDD),
                RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (swatch != null)
        {
            Box(Modifier.size(14.dp).background(swatch, CircleShape))
        }
        BasicText(
            label,
            style = TextStyle(
                color = if(selected) Color.White else Color.Black,
                fontSize = 14.sp
            )
        )
    }

}
