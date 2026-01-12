package com.sagarkoli.tp_graffitis.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun ColorPalette(
    selectedColor: Color?,
    colorList: List<Color>,
    onClickedColor: (Color) -> Unit,
    modifier: Modifier = Modifier,
    column: Boolean = false   // ← à la fin, avec une valeur par défaut

) {
    val itemSize = 40.dp
    val spacing = 8.dp

    if (column) {
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            items(colorList) { color ->
                Box(
                    modifier = Modifier
                        .size(itemSize)
                        .background(color)
                        .border(
                            width = if (color == selectedColor) 3.dp else 1.dp,
                            color = if (color == selectedColor) Color.Red else Color.Black
                        )
                        .clickable { onClickedColor(color) }
                )
            }
        }
    } else {
        LazyRow(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            items(colorList) { color ->
                Box(
                    modifier = Modifier
                        .size(itemSize)
                        .background(color)
                        .border(
                            width = if (color == selectedColor) 3.dp else 1.dp,
                            color = if (color == selectedColor) Color.Red else Color.Black
                        )
                        .clickable { onClickedColor(color) }
                )
            }
        }
    }
}

@Composable
fun ColorPaletteDemo() {
    val colors = listOf(Color.Black, Color.Red, Color.Green, Color.Blue, Color.Magenta, Color.Cyan)
    var selected by remember { mutableStateOf<Color?>(colors.first()) }
    var isColumn by remember { mutableStateOf(false) }

    Column {
        Text("Affichage en colonne")
        Switch(checked = isColumn, onCheckedChange = { isColumn = it })

        ColorPalette(
            selectedColor = selected,
            colorList = colors,
            onClickedColor = { selected = it },
            column = isColumn
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ColorPalettePreview() {
    ColorPaletteDemo()
}
