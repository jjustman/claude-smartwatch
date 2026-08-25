package com.jasonjustman.claudesmartwatch.data

import com.anthropic.client.AnthropicClient
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.errors.AnthropicServiceException
import com.anthropic.errors.RateLimitException
import com.anthropic.errors.UnauthorizedException
import com.anthropic.models.messages.MessageCreateParams
import com.anthropic.models.messages.OutputConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.IOException
import java.time.Duration

/** Raised with a message that is short enough to render on a watch. */
class ClaudeError(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Talks to the Messages API and streams the reply back a delta at a time so the
 * watch can start rendering before the full answer exists.
 */
class ClaudeRepository(private val store: ApiKeyStore) {

    private var cachedKey: String? = null
    private var cachedClient: AnthropicClient? = null

    fun streamReply(history: List<ChatMessage>): Flow<String> = flow {
        val apiKey = store.apiKey
            ?: throw ClaudeError("No API key. Open Settings to add one.")
        val client = client(apiKey)

        val params = MessageCreateParams.builder()
            .model(store.model.id)
            // Deliberately small: answers are read on a ~1.4" screen, and a long
            // generation drains the watch battery for text nobody scrolls to.
            .maxTokens(MAX_TOKENS)
            .outputConfig(OutputConfig.builder().effort(OutputConfig.Effort.LOW).build())
            .system(SYSTEM_PROMPT)
            .apply {
                history.forEach { message ->
                    when (message.role) {
                        ChatMessage.Role.USER -> addUserMessage(message.text)
                        ChatMessage.Role.ASSISTANT -> addAssistantMessage(message.text)
                    }
                }
            }
            .build()

        var sawText = false
        try {
            client.messages().createStreaming(params).use { response ->
                val events = response.stream().iterator()
                while (events.hasNext()) {
                    currentCoroutineContext().ensureActive()
                    val delta = events.next()
                        .contentBlockDelta().orElse(null)
                        ?.delta()?.text()?.orElse(null)
                        ?.text()
                    if (!delta.isNullOrEmpty()) {
                        sawText = true
                        emit(delta)
                    }
                }
            }
        } catch (e: UnauthorizedException) {
            throw ClaudeError("API key rejected. Check it in Settings.", e)
        } catch (e: RateLimitException) {
            throw ClaudeError("Rate limited. Try again in a moment.", e)
        } catch (e: AnthropicServiceException) {
            throw ClaudeError("Claude API error (${e.statusCode()}).", e)
        } catch (e: IOException) {
            throw ClaudeError("No connection to Claude.", e)
        }

        if (!sawText) {
            // Empty stream: either a refusal (stop_reason "refusal") or a turn
            // that produced only thinking. Neither is worth a blank bubble.
            throw ClaudeError("Claude didn't return an answer. Try rewording.")
        }
    }.flowOn(Dispatchers.IO)

    private fun client(apiKey: String): AnthropicClient {
        cachedClient?.let { if (apiKey == cachedKey) return it }
        val client = AnthropicOkHttpClient.builder()
            .apiKey(apiKey)
            .timeout(Duration.ofSeconds(90))
            .maxRetries(2)
            .build()
        cachedKey = apiKey
        cachedClient = client
        return client
    }

    private companion object {
        const val MAX_TOKENS = 1024L

        val SYSTEM_PROMPT = """
            You are answering on a smartwatch. The screen fits roughly 40 words
            before the wearer has to scroll, and they are usually reading at a
            glance with one hand free.

            Lead with the answer. Keep it to a couple of short sentences unless
            the question genuinely needs more. Use plain prose — no markdown,
            headings, bullet lists, tables, or code fences, none of which render
            on this screen. Spell out anything the wearer would otherwise have to
            tap to expand. If you need something from them to answer, ask for
            exactly one thing.
        """.trimIndent()
    }
}
