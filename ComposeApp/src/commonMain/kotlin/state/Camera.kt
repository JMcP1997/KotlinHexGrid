package state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset

class Camera
{
    var zoom by mutableFloatStateOf(1f)
        private set
    var pan by mutableStateOf(Offset.Zero)
        private set
    var rotation by mutableStateOf(0) //Always between 0 and 5 because we'll do 60 degree steps
        private set

    fun panBy(delta: Offset)
    {
        pan += delta
    }

    fun zoomAt(factor: Float, cursor: Offset, center: Offset)
    {
        val newZoom = (zoom * factor).coerceIn(MIN_ZOOM, MAX_ZOOM)
        val k = newZoom/ zoom
        val fromCenter = cursor - center
        pan = fromCenter - (fromCenter - pan) * k
        zoom = newZoom
    }

    fun rotateBy(steps: Int)
    {
        rotation = ((rotation + steps) % 6 + 6) % 6
    }

    fun reset()
    {
        zoom = 1f
        pan = Offset.Zero
        rotation = 0
    }

    companion object {
        const val MIN_ZOOM = .4f
        const val MAX_ZOOM = 3f
    }
}
