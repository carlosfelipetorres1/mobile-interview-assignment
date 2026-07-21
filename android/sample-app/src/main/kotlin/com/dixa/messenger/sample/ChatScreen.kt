package com.dixa.messenger.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dixa.messenger.Author
import com.dixa.messenger.ConnectionState
import com.dixa.messenger.Message
import com.dixa.messenger.sample.ui.theme.MessengerSampleTheme

/**
 * Chat screen. Collects state from [ChatViewModel] and renders the connection
 * banner, message list, "agent is typing" indicator, and the input row.
 */
@Composable
fun ChatScreen(viewModel: ChatViewModel = viewModel()) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val isAgentTyping by viewModel.isAgentTyping.collectAsStateWithLifecycle()

    ChatScreen(
        messages = messages,
        connectionState = connectionState,
        isAgentTyping = isAgentTyping,
        onSend = viewModel::send,
    )
}

@Composable
private fun ChatScreen(
    messages: List<Message>,
    connectionState: ConnectionState,
    isAgentTyping: Boolean,
    onSend: (String) -> Unit,
) {
    Scaffold { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Text(
                text = "Connection: $connectionState",
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth().padding(8.dp),
            )
            HorizontalDivider()

            val listState = rememberLazyListState()
            // Keep the newest message in view as the conversation grows.
            LaunchedEffect(messages.size) {
                if (messages.isNotEmpty()) {
                    listState.animateScrollToItem(messages.size - 1)
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp),
            ) {
                items(items = messages, key = { it.id }) { message ->
                    MessageRow(message)
                }
            }

            if (isAgentTyping) {
                Text(
                    text = stringResource(R.string.agent_typing),
                    fontStyle = FontStyle.Italic,
                    modifier = Modifier.padding(8.dp),
                )
            }

            MessageInput(onSend = onSend)
        }
    }
}

@Composable
private fun MessageRow(message: Message) {
    val isUser = message.author == Author.USER
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        // Right-align the user's own row, left-align the agent's.
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
    ) {
        Text(
            text = if (isUser) "You" else "Agent",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = message.text,
            fontSize = 16.sp,
            textAlign = if (isUser) TextAlign.End else TextAlign.Start,
        )
    }
}

@Composable
private fun MessageInput(onSend: (String) -> Unit) {
    var text by remember { mutableStateOf("") }

    fun submit() {
        if (text.isNotBlank()) {
            onSend(text)
            text = ""
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text(stringResource(R.string.message_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { submit() }),
        )
        Button(
            onClick = ::submit,
            modifier = Modifier.padding(start = 8.dp),
        ) {
            Text(stringResource(R.string.send))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatScreenPreview() {
    MessengerSampleTheme {
        ChatScreen(
            messages = listOf(
                Message("1", Author.AGENT, "Hi! How can I help?", "2026-01-01T00:00:00Z"),
                Message("2", Author.USER, "I have a question about my order.", "2026-01-01T00:00:01Z"),
            ),
            connectionState = ConnectionState.Connected,
            isAgentTyping = true,
            onSend = {},
        )
    }
}
