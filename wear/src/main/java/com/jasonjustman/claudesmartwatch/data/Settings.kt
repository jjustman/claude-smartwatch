package com.jasonjustman.claudesmartwatch.data

/**
 * Models offered in on-watch settings. The ids are exact Anthropic model ids —
 * never append a date suffix to them.
 */
enum class ClaudeModel(val id: String, val label: String) {
    OPUS_5("claude-opus-5", "Opus 5"),
    SONNET_5("claude-sonnet-5", "Sonnet 5"),
    HAIKU_4_5("claude-haiku-4-5", "Haiku 4.5"),
    ;

    companion object {
        val DEFAULT = OPUS_5

        fun fromId(id: String?): ClaudeModel = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}
