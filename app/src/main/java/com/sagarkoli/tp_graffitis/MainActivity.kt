package com.sagarkoli.tp_graffitis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.sagarkoli.tp_graffitis.ui.theme.ConnectedSketchManager
import com.sagarkoli.tp_graffitis.ui.theme.SketchChannelManager
import com.sagarkoli.tp_graffitis.ui.theme.Tp_GraffitisTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Tp_GraffitisTheme {

                var currentChannel by remember { mutableStateOf<String?>(null) }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    if (currentChannel == null) {
                        SketchChannelManager(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            onChannelSelected = { name ->
                                currentChannel = name
                            }
                        )
                    } else {
                        ConnectedSketchManager(
                            channelName = currentChannel!!,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}




//affiché le message encoyé
//setContent {
//            Tp_GraffitisTheme {
//                Scaffold(
//                    modifier = Modifier.fillMaxSize()
//                ) { innerPadding ->
//                    ChannelTestScreen(
//                        modifier = Modifier.padding(innerPadding)
//                    )
//                }
//            }
//        }
