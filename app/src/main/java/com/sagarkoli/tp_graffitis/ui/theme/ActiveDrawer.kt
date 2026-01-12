package com.sagarkoli.tp_graffitis.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.sagarkoli.tp_graffitis.model.Sketch
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.toSize



@Composable
fun ActiveDrawer(
    color: Color,
    modifier: Modifier = Modifier
) {
    var sketch by remember { mutableStateOf(Sketch.createEmpty()) }

    // garde toujours la dernière valeur de color
    val currentColor by rememberUpdatedState(newValue = color)

    // taille réelle de la zone de dessin (en pixels)
    var canvasSize by remember {
        mutableStateOf(androidx.compose.ui.geometry.Size.Zero)
    }

    Box(
        modifier = modifier
            .onSizeChanged { size ->
                canvasSize = size.toSize() // width / height du conteneur
            }
    ) {
        SketchViewer(
            sketch = sketch,
            modifier = Modifier.fillMaxSize()
        )

        PointerCapturer(
            modifier = Modifier.fillMaxSize()
        ) { offset: Offset, isNewPath: Boolean ->
            if (canvasSize.width > 0f && canvasSize.height > 0f) {
                // conversion px -> coordonnées normalisées [0,1]
                val normOffset = Offset(
                    x = offset.x / canvasSize.width,
                    y = offset.y / canvasSize.height
                )

                sketch = if (isNewPath || sketch.paths.isEmpty()) {
                    // nouveau tracé avec la couleur actuelle
                    sketch + currentColor + normOffset
                } else {
                    // continuation du tracé
                    sketch + normOffset
                }
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
fun ActiveDrawerPreview() {
    ActiveDrawer(
        color = Color.Black,
        modifier = Modifier.fillMaxSize()
    )
}
