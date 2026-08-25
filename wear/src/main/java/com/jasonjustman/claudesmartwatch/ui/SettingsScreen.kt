package com.jasonjustman.claudesmartwatch.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TextButton
import com.jasonjustman.claudesmartwatch.data.ClaudeModel

@Composable
fun SettingsScreen(
    hasApiKey: Boolean,
    selectedModel: ClaudeModel,
    onSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onSelectModel: (ClaudeModel) -> Unit,
) {
    val listState = rememberScalingLazyListState()
    val enterApiKey = rememberWearTextInput(onSaveApiKey)

    ScreenScaffold(scrollState = listState) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item { ListHeader { Text("Settings") } }

            item {
                Text(
                    text = if (hasApiKey) "API key saved on this watch" else "No API key yet",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }

            item {
                Button(onClick = enterApiKey, modifier = Modifier.fillMaxWidth()) {
                    Text(if (hasApiKey) "Replace key" else "Add API key")
                }
            }

            if (hasApiKey) {
                item {
                    TextButton(onClick = onClearApiKey, modifier = Modifier.fillMaxWidth()) {
                        Text("Forget key")
                    }
                }
            }

            item { ListHeader { Text("Model") } }

            ClaudeModel.entries.forEach { model ->
                item {
                    if (model == selectedModel) {
                        Button(
                            onClick = { onSelectModel(model) },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(model.label) }
                    } else {
                        FilledTonalButton(
                            onClick = { onSelectModel(model) },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(model.label) }
                    }
                }
            }
        }
    }
}
