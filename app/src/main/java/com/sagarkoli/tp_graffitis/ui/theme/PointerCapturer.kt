package com.sagarkoli.tp_graffitis.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput

@Composable
fun PointerCapturer(
    modifier: Modifier = Modifier,
    onNewPointerPosition: (Offset, Boolean) -> Unit
) {
    Box(
        modifier = modifier.pointerInput(Unit) {
            // Boucle infinie : attend toujours de nouveaux gestes
            while (true) {
                awaitPointerEventScope {
                    // 1) premier contact
                    val down = awaitFirstDown()
                    onNewPointerPosition(down.position, true)

                    val pointerId = down.id

                    // 2) mouvements tant que le doigt reste appuyé
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.find { it.id == pointerId } ?: break
                        if (!change.pressed) break

                        onNewPointerPosition(change.position, false)
                        change.consume()
                    }
                }
            }
        }
    )
}
