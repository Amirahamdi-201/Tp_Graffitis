package com.sagarkoli.tp_graffitis.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun PointerCapturerDemo(modifier: Modifier = Modifier) {
    var lastPosition by remember { mutableStateOf<Offset?>(null) }
    var isNewPath by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.LightGray)
    ) {
        PointerCapturer(
            modifier = Modifier.fillMaxSize()
        ) { offset, new ->
            lastPosition = offset
            isNewPath = new
        }

        Text(
            text = "x=${lastPosition?.x?.toInt()} y=${lastPosition?.y?.toInt()}\nnew=$isNewPath",
            modifier = Modifier.align(Alignment.TopCenter),
            color = Color.Black
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PointerCapturerPreview() {
    PointerCapturerDemo()
}
