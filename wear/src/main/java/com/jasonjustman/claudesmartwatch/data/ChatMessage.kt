package com.jasonjustman.claudesmartwatch.data

data class ChatMessage(
    val role: Role,
    val text: String,
) {
    enum class Role { USER, ASSISTANT }
}
