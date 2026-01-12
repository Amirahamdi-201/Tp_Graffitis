package com.sagarkoli.tp_graffitis.model


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sagarkoli.tp_graffitis.model.ColoredPath
import com.sagarkoli.tp_graffitis.model.Sketch

@Composable
fun SketchViewer(
    sketch: Sketch,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val now = System.currentTimeMillis()

        sketch.paths.forEach { path ->
            val alpha = computeAlphaForPath(path.timestamp, now)
            if (alpha <= 0f || path.size < 2) return@forEach

            val colorWithAlpha = path.color.copy(alpha = alpha)

            for (i in 0 until path.size - 1) {
                val p1Norm = path[i]
                val p2Norm = path[i + 1]

                val p1 = Offset(p1Norm.x * w, p1Norm.y * h)
                val p2 = Offset(p2Norm.x * w, p2Norm.y * h)

                drawLine(
                    color = colorWithAlpha,
                    start = p1,
                    end = p2,
                    strokeWidth = 4f
                )
            }
        }
    }
}



private const val FADE_DURATION_MS = 5 * 60 * 1000L // 5 minutes

private fun computeAlphaForPath(timestamp: Long, now: Long): Float {
    val age = now - timestamp
    return when {
        age <= 0L -> 1f
        age >= FADE_DURATION_MS -> 0f
        else -> 1f - (age.toFloat() / FADE_DURATION_MS.toFloat())
    }
}


@Composable
fun SketchViewerDemo() {
    val sketch = remember {
        var s = Sketch.createEmpty()
        s += Color.Black
        s += Offset(50f, 50f)
        s += Offset(200f, 200f)
        s += Offset(300f, 100f)

        s += Color.Magenta
        s += Offset(100f, 400f)
        s += Offset(300f, 500f)
        s
    }

    SketchViewer(
        sketch = sketch,
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp)
    )
}


@Preview(showBackground = true)
@Composable
fun SketchViewerPreview() {
    SketchViewerDemo()
}