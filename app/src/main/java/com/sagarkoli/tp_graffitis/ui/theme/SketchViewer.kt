package com.sagarkoli.tp_graffitis.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sagarkoli.tp_graffitis.model.Sketch
@Composable
fun SketchViewer(
    sketch: Sketch,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        sketch.paths.forEach { path ->
            if (path.size >= 2) {
                for (i in 0 until path.size - 1) {
                    val p1Norm = path[i]
                    val p2Norm = path[i + 1]

                    // 2) convertir normalisé -> pixels pour dessiner
                    val p1 = Offset(p1Norm.x * w, p1Norm.y * h)
                    val p2 = Offset(p2Norm.x * w, p2Norm.y * h)

                    drawLine(
                        color = path.color,
                        start = p1,
                        end = p2,
                        strokeWidth = 4f
                    )
                }
            }
        }
    }
}

@Composable
fun SketchViewerDemo(modifier: Modifier = Modifier) {
    var sketch by remember { mutableStateOf(Sketch.createEmpty()) }

    LaunchedEffect(Unit) {
        var s = Sketch.createEmpty()
        s += Color.Black
        s += Offset(50f, 50f)
        s += Offset(200f, 100f)
        s += Offset(300f, 200f)
        s += Color.Red
        s += Offset(100f, 300f)
        s += Offset(250f, 350f)
        s += Offset(400f, 380f)
        sketch = s
    }

    SketchViewer(
        sketch = sketch,
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun SketchViewerPreview() {
    SketchViewerDemo()
}
