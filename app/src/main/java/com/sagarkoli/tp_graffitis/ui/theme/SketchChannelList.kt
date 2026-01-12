package com.sagarkoli.tp_graffitis.ui.theme


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sagarkoli.tp_graffitis.model.SketchChannel
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

@Composable
fun SketchChannelDisplayer(
    channel: SketchChannel,
    modifier: Modifier = Modifier,
    onClick: (SketchChannel) -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick(channel) }
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(text = channel.name)
            Text(text = "Traces : ${channel.lineNumber}  |  Connectés : ${channel.connectionNumber}")
        }
    }
}


@Composable
fun SketchChannelListDisplayer(
    channels: List<SketchChannel>,
    modifier: Modifier = Modifier,
    onChannelClick: (SketchChannel) -> Unit = {}
) {
    LazyColumn(
        modifier = modifier.fillMaxSize()
    ) {
        items(channels) { channel ->
            SketchChannelDisplayer(
                channel = channel,
                onClick = onChannelClick
            )
        }
    }
}
