package com.sagarkoli.tp_graffitis.ui.theme


import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sagarkoli.tp_graffitis.model.SketchChannel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.URL

@Composable
fun SketchChannelManager(
    modifier: Modifier = Modifier,
    onChannelSelected: (String) -> Unit = {}
) {
    var channels by remember { mutableStateOf<List<SketchChannel>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Récupération périodique (toutes les 60 s)
    LaunchedEffect(Unit) {
        while (true) {
            try {
                val newList = loadChannels("https://graffiti.plade.org/public-channels")
                channels = newList
                errorMessage = null
            } catch (e: Exception) {
                errorMessage = e.message
            }
            delay(60_000) // 60 secondes
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Text(
            text = "Canaux publics",
            modifier = Modifier.padding(8.dp)
        )

        if (errorMessage != null) {
            Text(
                text = "Erreur : $errorMessage",
                modifier = Modifier.padding(8.dp)
            )
        }

        SketchChannelListDisplayer(
            channels = channels,
            modifier = Modifier.weight(1f),
            onChannelClick = { channel ->
                onChannelSelected(channel.name)
            }
        )
    }
}

suspend fun loadChannels(url: String): List<SketchChannel> =
    withContext(Dispatchers.IO) {
        val content = URL(url).readText() // appel bloquant -> dans Dispatchers.IO
        Log.d("channels", "Received JSON: $content")
        parseChannelsJson(content)
    }

private fun parseChannelsJson(json: String): List<SketchChannel> {
    Log.d("channels", "Parsing JSON")

    val result = mutableListOf<SketchChannel>()
    val array = JSONArray(json)

    for (i in 0 until array.length()) {
        val obj = array.getJSONObject(i)
        val name = obj.getString("name")
        val connectionNumber = obj.getInt("connectionNumber")
        val lineNumber = obj.getInt("lineNumber")
        val modifiedOn = obj.getLong("modifiedOn")

        result += SketchChannel(
            name = name,
            connectionNumber = connectionNumber,
            lineNumber = lineNumber,
            modifiedOn = modifiedOn
        )
    }

    return result
}
