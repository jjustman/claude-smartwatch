package com.jasonjustman.claudesmartwatch.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TextButton
import com.jasonjustman.claudesmartwatch.chat.ChatUiState
import com.jasonjustman.claudesmartwatch.data.ChatMessage

@Composable
fun ChatScreen(
    state: ChatUiState,
    onSend: (String) -> Unit,
    onStop: () -> Unit,
    onNewConversation: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val listState = rememberScalingLazyListState()
    val askByVoice = rememberVoiceInput(onSend)
    val askByKeyboard = rememberWearTextInput(onSend)

    // Follow the answer as it streams in rather than making the wearer scroll.
    LaunchedEffect(state.messages.size, state.messages.lastOrNull()?.text?.length) {
        val lastIndex = listState.layoutInfo.totalItemsCount - 1
        if (lastIndex >= 0) listState.animateScrollToItem(lastIndex)
    }

    ScreenScaffold(scrollState = listState) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (state.messages.isEmpty()) {
                item {
                    Text(
                        text = "Ask Claude",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
            }

            items(state.messages) { message ->
                MessageBubble(message)
            }

            if (state.isStreaming) {
                item {
                    CircularProgressIndicator(modifier = Modifier.padding(8.dp))
                }
            }

            state.error?.let { error ->
                item {
                    Card(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                        Text(text = error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                ) {
                    if (state.isStreaming) {
                        FilledTonalButton(onClick = onStop) { Text("Stop") }
                    } else {
                        Button(onClick = askByVoice) { Text("Speak") }
                        FilledTonalButton(onClick = askByKeyboard) { Text("Type") }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                ) {
                    if (state.messages.isNotEmpty()) {
                        TextButton(onClick = onNewConversation) { Text("New") }
                    }
                    TextButton(onClick = onOpenSettings) { Text("Settings") }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    val isUser = message.role == ChatMessage.Role.USER
    Card(
        onClick = {},
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    ) {
        Text(
            text = message.text,
            style = if (isUser) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
            color = if (isUser) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        )
    }
}
