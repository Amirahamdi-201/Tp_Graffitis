package com.sagarkoli.tp_graffitis

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun ChannelTestScreen(modifier: Modifier) {
    val scope = rememberCoroutineScope()

    // serveur public du TP
    val baseUrl = "wss://graffiti.plade.org"
    val channelName = "TestChannel"

    // client WebSocket
    val client = remember {
        SketchChannelClient(
            baseUrl = baseUrl,
            channelName = channelName,
            scope = scope
        )
    }

    // état de connexion
    val state by client.state.collectAsState()

    // dernier message reçu
    var lastMessage by remember { mutableStateOf<String?>(null) }

    // démarrer la connexion et collecter les messages
    LaunchedEffect(Unit) {
        client.connect()
        client.messages.collect { msg ->
            lastMessage = msg
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("État WebSocket : $state")
        Spacer(Modifier.height(8.dp))
        Text("Dernier message reçu : ${lastMessage ?: "aucun"}")
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                scope.launch {
                    // message de test
                    client.sendText("Hello from Android!")
                }
            }
        ) {
            Text("Envoyer un message test")
        }
    }
}
