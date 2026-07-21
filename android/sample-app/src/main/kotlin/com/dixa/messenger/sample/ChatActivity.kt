package com.dixa.messenger.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.dixa.messenger.sample.ui.theme.MessengerSampleTheme

/**
 * Minimal chat host app. Embeds the Messenger SDK (via [ChatViewModel]), connects
 * to the shared mock server at ws://localhost:8080, and shows incoming/outgoing
 * messages with a Jetpack Compose UI.
 */
class ChatActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MessengerSampleTheme {
                ChatScreen()
            }
        }
    }
}
