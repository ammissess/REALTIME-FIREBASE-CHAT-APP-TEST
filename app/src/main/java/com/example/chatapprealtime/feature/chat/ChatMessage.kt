package com.example.chatapprealtime.feature.chat

data class ChatMessage(
    val messageId: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val type: String = "text",
    val text: String = "",
    val createdAt: Long = 0L
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "messageId" to messageId,
            "chatId" to chatId,
            "senderId" to senderId,
            "type" to type,
            "text" to text,
            "createdAt" to createdAt
        )
    }
}
