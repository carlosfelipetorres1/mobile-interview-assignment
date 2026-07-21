package com.dixa.messenger.sample

import androidx.lifecycle.ViewModel
import com.dixa.messenger.ConnectionState
import com.dixa.messenger.Message
import com.dixa.messenger.Messenger
import com.dixa.messenger.MessengerConfig
import com.dixa.messenger.MessengerListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Owns the Messenger SDK and exposes its callback stream as observable state for
 * the Compose UI.
 *
 * The SDK delivers callbacks on its own background dispatcher. [MutableStateFlow]
 * writes are thread-safe and Compose recomposes on the main thread when it
 * collects, so — unlike the old View-based screen — no manual `runOnUiThread`
 * marshalling is needed here.
 *
 * Holding this in a ViewModel keeps the connection and the message history alive
 * across configuration changes (rotation), instead of tearing the socket down
 * and losing the conversation on every recreate.
 */
class ChatViewModel : ViewModel() {

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _connectionState = MutableStateFlow(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _isAgentTyping = MutableStateFlow(false)
    val isAgentTyping: StateFlow<Boolean> = _isAgentTyping.asStateFlow()

    // Message IDs already shown. The SDK delivers each frame exactly once, but the
    // server can still send the same message ID on more than one frame (e.g.
    // replaying a seed message on reconnect). A chat should render each message
    // once, and it keeps the LazyColumn item keys unique.
    private val seenMessageIds = mutableSetOf<String>()

    private val messenger = Messenger(
        MessengerConfig.Builder()
            .serverUrl("ws://localhost:8080")
            .loggingEnabled(true)
            .build()
    )

    init {
        messenger.setListener(object : MessengerListener {
            override fun onMessage(message: Message) {
                // Delivered sequentially from the SDK's single event collector, so
                // this set needs no extra synchronization.
                if (seenMessageIds.add(message.id)) {
                    _messages.update { it + message }
                }
            }

            override fun onConnectionStateChanged(state: ConnectionState) {
                _connectionState.value = state
            }

            override fun onAgentTypingChanged(isTyping: Boolean) {
                _isAgentTyping.value = isTyping
            }
        })
        messenger.connect()
    }

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isNotEmpty()) {
            messenger.send(trimmed)
        }
    }

    override fun onCleared() {
        messenger.disconnect()
        super.onCleared()
    }
}
