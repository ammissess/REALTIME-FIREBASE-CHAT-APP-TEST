package com.example.chatapprealtime.feature.chatlist

data class UserChatItem(
    val chatId: String = "",
    val peerUid: String = "",
    val peerName: String = "",
    val lastMessage: String = "",
    val lastMessageType: String = "",
    val lastMessageAt: Long = 0L,
    val unreadCount: Int = 0
)
