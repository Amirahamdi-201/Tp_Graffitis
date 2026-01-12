package com.sagarkoli.tp_graffitis.ui.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun LocalSketchManager(
    modifier: Modifier = Modifier,
    // liste de couleurs configurable depuis l'extérieur
    colors: List<Color> = listOf(
        Color.Black,
        Color.Red,
        Color.Green,
        Color.Blue,
        Color.Magenta,
        Color.Cyan
    )
) {
    // si la liste est vide, on évite le crash
    val initialColor = colors.firstOrNull() ?: Color.Black
    var selectedColor by remember { mutableStateOf(initialColor) }

    Column(modifier = modifier) {

        Text(
            text = "Couleur actuelle : 0x${selectedColor.value.toULong().toString(16)}",
            color = Color.Black
        )

        ColorPalette(
            selectedColor = selectedColor,
            colorList = colors,
            onClickedColor = { selectedColor = it },
            column = false
        )

        Spacer(modifier = Modifier.height(8.dp))

        ActiveDrawer(
            color = selectedColor,
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LocalSketchManagerPreview() {
    LocalSketchManager(
        modifier = Modifier.fillMaxSize(),
        colors = listOf(
            Color.Black,
            Color.Red,
            Color.Green,
            Color.Blue,
            Color.Magenta,
            Color.Cyan,
            Color.Yellow,
            Color.Gray
        )
    )
}
