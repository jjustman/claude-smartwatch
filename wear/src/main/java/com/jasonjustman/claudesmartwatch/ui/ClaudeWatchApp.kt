package com.jasonjustman.claudesmartwatch.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.composable
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.jasonjustman.claudesmartwatch.chat.ChatViewModel
import com.jasonjustman.claudesmartwatch.ui.theme.ClaudeWatchTheme

private object Routes {
    const val CHAT = "chat"
    const val SETTINGS = "settings"
}

@Composable
fun ClaudeWatchApp(viewModel: ChatViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberSwipeDismissableNavController()

    ClaudeWatchTheme {
        AppScaffold {
            SwipeDismissableNavHost(
                navController = navController,
                // Without a key, the first run drops the wearer straight into a
                // chat they cannot send anything from.
                startDestination = if (state.hasApiKey) Routes.CHAT else Routes.SETTINGS,
            ) {
                composable(Routes.CHAT) {
                    ChatScreen(
                        state = state,
                        onSend = viewModel::send,
                        onStop = viewModel::stopStreaming,
                        onNewConversation = viewModel::newConversation,
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    )
                }
                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        hasApiKey = state.hasApiKey,
                        selectedModel = state.model,
                        onSaveApiKey = { key ->
                            viewModel.saveApiKey(key)
                            navController.navigate(Routes.CHAT) {
                                popUpTo(Routes.SETTINGS) { inclusive = true }
                            }
                        },
                        onClearApiKey = viewModel::clearApiKey,
                        onSelectModel = viewModel::selectModel,
                    )
                }
            }
        }
    }
}
