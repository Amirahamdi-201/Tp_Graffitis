package com.sagarkoli.tp_graffitis.model


import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput

@Composable
fun PointerCapturer(
    modifier: Modifier = Modifier,
    onNewPointerPosition: (Offset, Boolean) -> Unit
) {
    Box(
        modifier = modifier.pointerInput(Unit) {
            detectDragGestures(
                onDragStart = { offset ->
                    // nouveau tracé
                    onNewPointerPosition(offset, true)
                },
                onDrag = { change, _ ->
                    // continuation du tracé
                    onNewPointerPosition(change.position, false)
                }
            )
        }
    )
}
