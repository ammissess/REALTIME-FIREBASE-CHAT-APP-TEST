package com.example.chatapprealtime.core

import com.example.chatapprealtime.feature.chatlist.UserChatItem
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

object UserChatService {

    fun observeUserChats(
        currentUid: String,
        onResult: (List<UserChatItem>) -> Unit,
        onError: (String) -> Unit
    ): () -> Unit {
        if (currentUid.isBlank()) {
            onResult(emptyList())
            return {}
        }

        val ref = FirebaseRefs.database.reference
            .child("userChats")
            .child(currentUid)

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children
                    .map { child ->
                        UserChatItem(
                            chatId = child.child("chatId").getValue(String::class.java).orEmpty()
                                .ifBlank { child.key.orEmpty() },
                            peerUid = child.child("peerUid").getValue(String::class.java).orEmpty(),
                            peerName = child.child("peerName").getValue(String::class.java).orEmpty(),
                            lastMessage = child.child("lastMessage").getValue(String::class.java).orEmpty(),
                            lastMessageType = child.child("lastMessageType").getValue(String::class.java).orEmpty(),
                            lastMessageAt = child.child("lastMessageAt").getValue(Long::class.java) ?: 0L,
                            unreadCount = child.child("unreadCount").getValue(Int::class.java) ?: 0
                        )
                    }
                    .filter { item -> item.chatId.isNotBlank() && item.peerUid.isNotBlank() }
                    .sortedWith(
                        compareByDescending<UserChatItem> { it.lastMessageAt }
                            .thenBy { it.peerName }
                    )

                onResult(items)
            }

            override fun onCancelled(error: DatabaseError) {
                onError(error.message)
            }
        }

        ref.addValueEventListener(listener)

        return {
            ref.removeEventListener(listener)
        }
    }
}
