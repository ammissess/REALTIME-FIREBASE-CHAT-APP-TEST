package com.example.chatapprealtime.core

import com.google.firebase.database.FirebaseDatabase

object ChatBootstrapper {

    fun createOrOpenDirectChat(
        myUid: String,
        myName: String,
        peerUid: String,
        peerName: String,
        onSuccess: (chatId: String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val db = FirebaseRefs.database.reference
        val chatId = directChatId(myUid, peerUid)
        val now = System.currentTimeMillis()

        val chatMap = mapOf(
            "chatId" to chatId,
            "type" to "direct",
            "createdAt" to now,
            "updatedAt" to now,
            "lastMessage" to "",
            "lastMessageType" to "",
            "lastMessageAt" to 0L,
            "members" to mapOf(
                myUid to true,
                peerUid to true
            )
        )

        val myUserChat = mapOf(
            "chatId" to chatId,
            "peerUid" to peerUid,
            "peerName" to peerName,
            "lastMessage" to "",
            "lastMessageType" to "",
            "lastMessageAt" to 0L,
            "unreadCount" to 0
        )

        val peerUserChat = mapOf(
            "chatId" to chatId,
            "peerUid" to myUid,
            "peerName" to myName,
            "lastMessage" to "",
            "lastMessageType" to "",
            "lastMessageAt" to 0L,
            "unreadCount" to 0
        )

        val updates = hashMapOf<String, Any>(
            "/chats/$chatId" to chatMap,
            "/userChats/$myUid/$chatId" to myUserChat,
            "/userChats/$peerUid/$chatId" to peerUserChat
        )

        db.updateChildren(updates)
            .addOnSuccessListener {
                onSuccess(chatId)
            }
            .addOnFailureListener { e ->
                onFailure(e.message ?: "Create direct chat failed")
            }
    }
}