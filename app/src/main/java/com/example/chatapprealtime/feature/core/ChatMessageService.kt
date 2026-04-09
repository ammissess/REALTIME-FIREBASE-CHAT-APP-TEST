package com.example.chatapprealtime.core

import com.example.chatapprealtime.feature.chat.ChatMessage
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener

object ChatMessageService {

    fun observeMessages(
        chatId: String,
        onResult: (List<ChatMessage>) -> Unit,
        onError: (String) -> Unit
    ): () -> Unit {
        val query = FirebaseRefs.database.reference
            .child("messages")
            .child(chatId)
            .orderByChild("createdAt")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messages = snapshot.children
                    .mapNotNull { child ->
                        child.getValue(ChatMessage::class.java)?.let { message ->
                            message.copy(
                                messageId = message.messageId.ifBlank { child.key.orEmpty() },
                                chatId = message.chatId.ifBlank { chatId }
                            )
                        }
                    }
                    .sortedWith(compareBy(ChatMessage::createdAt, ChatMessage::messageId))

                onResult(messages)
            }

            override fun onCancelled(error: DatabaseError) {
                onError(error.message)
            }
        }

        query.addValueEventListener(listener)

        return {
            query.removeEventListener(listener)
        }
    }

    fun sendTextMessage(
        chatId: String,
        senderId: String,
        peerUid: String,
        text: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val trimmedText = text.trim()

        if (chatId.isBlank() || senderId.isBlank() || peerUid.isBlank()) {
            onError("Missing chat information")
            return
        }

        if (trimmedText.isBlank()) {
            onError("Message cannot be empty")
            return
        }

        val rootRef = FirebaseRefs.database.reference
        val messageRef = rootRef
            .child("messages")
            .child(chatId)
            .push()
        val messageId = messageRef.key.orEmpty()
        val now = System.currentTimeMillis()

        if (messageId.isBlank()) {
            onError("Cannot create message id")
            return
        }

        val message = ChatMessage(
            messageId = messageId,
            chatId = chatId,
            senderId = senderId,
            type = "text",
            text = trimmedText,
            createdAt = now
        )

        val updates = hashMapOf<String, Any>(
            "/messages/$chatId/$messageId" to message.toMap(),
            "/chats/$chatId/updatedAt" to now,
            "/chats/$chatId/lastMessage" to trimmedText,
            "/chats/$chatId/lastMessageType" to "text",
            "/chats/$chatId/lastMessageAt" to now,
            "/userChats/$senderId/$chatId/lastMessage" to trimmedText,
            "/userChats/$senderId/$chatId/lastMessageType" to "text",
            "/userChats/$senderId/$chatId/lastMessageAt" to now,
            "/userChats/$peerUid/$chatId/lastMessage" to trimmedText,
            "/userChats/$peerUid/$chatId/lastMessageType" to "text",
            "/userChats/$peerUid/$chatId/lastMessageAt" to now
        )

        rootRef.updateChildren(updates)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { exception ->
                onError(exception.message ?: "Send message failed")
            }
    }
}
