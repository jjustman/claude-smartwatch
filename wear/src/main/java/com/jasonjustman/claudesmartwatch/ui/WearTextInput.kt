package com.jasonjustman.claudesmartwatch.ui

import android.app.Activity
import android.app.RemoteInput
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.wear.input.RemoteInputIntentHelper

private const val REMOTE_INPUT_KEY = "claude_prompt"

/**
 * Launches the Wear OS text-input activity — the one that offers the on-watch
 * keyboard, handwriting, canned replies and dictation — and hands back what the
 * wearer entered.
 */
@Composable
fun rememberWearTextInput(onResult: (String) -> Unit): () -> Unit {
    val callback = rememberUpdatedState(onResult)
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val text = result.data
            ?.let(RemoteInput::getResultsFromIntent)
            ?.getCharSequence(REMOTE_INPUT_KEY)
            ?.toString()
            .orEmpty()
        if (text.isNotBlank()) callback.value(text)
    }

    val intent = remember {
        RemoteInputIntentHelper.putRemoteInputsExtra(
            RemoteInputIntentHelper.createActionRemoteInputIntent(),
            listOf(
                RemoteInput.Builder(REMOTE_INPUT_KEY)
                    .setLabel("Ask Claude")
                    .setAllowFreeFormInput(true)
                    .build(),
            ),
        )
    }

    return { launcher.launch(intent) }
}

/** Straight to dictation, for the one-tap "hold up your wrist and talk" path. */
@Composable
fun rememberVoiceInput(onResult: (String) -> Unit): () -> Unit {
    val callback = rememberUpdatedState(onResult)
    val launcher: ActivityResultLauncher<Intent> = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val text = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            .orEmpty()
        if (text.isNotBlank()) callback.value(text)
    }

    val intent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
        )
    }

    return { launcher.launch(intent) }
}
