package com.sagarkoli.tp_graffitis.ui.theme


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.toSize
import com.sagarkoli.tp_graffitis.SketchChannelClient
import com.sagarkoli.tp_graffitis.model.Sketch
import com.sagarkoli.tp_graffitis.model.toWebsocketString
import com.sagarkoli.tp_graffitis.model.parseColoredPath
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ConnectedDrawer(
    channelName: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    // client WebSocket pour ce canal
    val client = remember {
        SketchChannelClient(
            baseUrl = "wss://graffiti.plade.org",
            channelName = channelName,
            scope = scope
        )
    }

    // Sketch local (tracés à nous + reçus)
    var sketch by remember { mutableStateOf(Sketch.createEmpty()) }

    // taille de la zone de dessin
    var canvasSize by remember {
        mutableStateOf(androidx.compose.ui.geometry.Size.Zero)
    }

    // état de connexion (facultatif, pour debug)
    val state by client.state.collectAsState()

    // connexion + réception des messages
    LaunchedEffect(channelName) {
        client.connect()
        client.messages.collect { msg ->
            // message texte -> ColoredPath -> ajout au sketch
            val path = parseColoredPath(msg)
            if (path != null) {
                sketch = Sketch(sketch.id, sketch.paths + path)
            }
        }
    }

    // garde la dernière couleur sélectionnée dans LocalSketchManager
    var currentColor by remember { mutableStateOf(Color.Black) }
    val updatedColor by rememberUpdatedState(newValue = currentColor)

    var tick by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(5_000) // toutes les 5 secondes
            tick = System.currentTimeMillis()
        }
    }

    Box(
        modifier = modifier
            .onSizeChanged { size ->
                canvasSize = size.toSize()
            }
    ) {
        // affichage de tous les tracés (locaux + reçus)
        SketchViewer(
            sketch = sketch,
            modifier = Modifier.matchParentSize()
        )

        // capture des tracés locaux
        PointerCapturer(
            modifier = Modifier.matchParentSize()
        ) { offset: Offset, isNewPath: Boolean ->
            if (canvasSize.width == 0f || canvasSize.height == 0f) return@PointerCapturer

            // normalisation
            val normOffset = Offset(
                x = offset.x / canvasSize.width,
                y = offset.y / canvasSize.height
            )

            // mise à jour du sketch local
            sketch = if (isNewPath || sketch.paths.isEmpty()) {
                sketch + updatedColor + normOffset
            } else {
                sketch + normOffset
            }

            // envoyer la version texte du dernier ColoredPath
            val lastPath = sketch.paths.lastOrNull()
            if (lastPath != null) {
                scope.launch {
                    client.sendText(lastPath.toWebsocketString())
                }
            }
        }
    }
}






@Composable
fun ConnectedSketchManager(
    channelName: String,
    modifier: Modifier = Modifier
) {
    val colors = listOf(
        Color.Black,
        Color.Red,
        Color.Green,
        Color.Blue,
        Color.Magenta,
        Color.Cyan
    )
    var selectedColor by remember { mutableStateOf(colors.first()) }

    Column(modifier = modifier) {
        ColorPalette(
            selectedColor = selectedColor,
            colorList = colors,
            onClickedColor = { selectedColor = it },
            column = false
        )

        ConnectedDrawer(
            channelName = channelName,
            color = selectedColor,          // <--- on passe bien color
            modifier = Modifier.weight(1f)
        )
    }
}

