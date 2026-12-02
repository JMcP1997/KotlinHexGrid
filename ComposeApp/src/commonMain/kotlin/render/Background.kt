package gridrender

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.max
import kotlin.random.Random

private val PARCHMENT = Color(0xFFEBDDB8)
private val PARCHMENT_EDGE = Color(0xFFB98F5A)
private val INK = Color(0xFF5A3E1B)

fun DrawScope.drawBackground() {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val longest = max(w, h)

    // 1. Base paper, darkening toward the edges like aged parchment
    drawRect(
        brush = Brush.radialGradient(
            0.0f to PARCHMENT,
            0.6f to PARCHMENT,
            1.0f to PARCHMENT_EDGE,
            center = Offset(w / 2, h / 2),
            radius = longest * 0.75f
        )
    )

    // Fixed seed: the blotches land in the same places every frame
    val random = Random(7)

    // 2. Soft stains
    repeat(28) {
        val c = Offset(random.nextFloat() * w, random.nextFloat() * h)
        val r = (0.05f + random.nextFloat() * 0.12f) * longest
        val alpha = 0.03f + random.nextFloat() * 0.05f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(INK.copy(alpha = alpha), Color.Transparent),
                center = c,
                radius = r
            ),
            radius = r,
            center = c
        )
    }

    // 3. Fine grain
    repeat(220) {
        drawCircle(
            color = INK.copy(alpha = 0.04f + random.nextFloat() * 0.06f),
            radius = 0.6f + random.nextFloat() * 1.2f,
            center = Offset(random.nextFloat() * w, random.nextFloat() * h)
        )
    }

    // 4. Double ink border, like a map frame
    val inset = 14f
    drawRect(
        color = INK.copy(alpha = 0.55f),
        topLeft = Offset(inset, inset),
        size = Size(w - 2 * inset, h - 2 * inset),
        style = Stroke(width = 3f)
    )
    drawRect(
        color = INK.copy(alpha = 0.35f),
        topLeft = Offset(inset + 8, inset + 8),
        size = Size(w - 2 * (inset + 8), h - 2 * (inset + 8)),
        style = Stroke(width = 1.2f)
    )
}
