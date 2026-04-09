package com.example.chatapprealtime.feature.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chatapprealtime.core.ChatMessageService
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ChatRoomScreen(
    chatId: String,
    peerUid: String,
    peerName: String,
    onOpenMap: (Double, Double, String) -> Unit
) {
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
    val listState = rememberLazyListState()

    var messages by remember(chatId) { mutableStateOf(emptyList<ChatMessage>()) }
    var loading by remember(chatId) { mutableStateOf(true) }
    var loadError by remember(chatId) { mutableStateOf<String?>(null) }
    var inputText by rememberSaveable(chatId) { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var sendError by remember { mutableStateOf<String?>(null) }

    fun sendMessage() {
        if (sending) return

        val trimmedInput = inputText.trim()

        if (currentUid.isBlank() || chatId.isBlank() || peerUid.isBlank()) {
            sendError = "Missing chat information"
            return
        }

        if (trimmedInput.isBlank()) {
            sendError = "Message cannot be empty"
            return
        }

        sendError = null
        sending = true

        ChatMessageService.sendTextMessage(
            chatId = chatId,
            senderId = currentUid,
            peerUid = peerUid,
            text = trimmedInput,
            onSuccess = {
                inputText = ""
                sending = false
            },
            onError = { message ->
                sendError = message
                sending = false
            }
        )
    }

    DisposableEffect(chatId) {
        if (chatId.isBlank()) {
            loading = false
            loadError = "Missing chatId"
            onDispose { }
        } else {
            loading = true
            loadError = null

            val stopObserving = ChatMessageService.observeMessages(
                chatId = chatId,
                onResult = { result ->
                    messages = result
                    loading = false
                },
                onError = { message ->
                    loadError = message
                    loading = false
                }
            )

            onDispose {
                stopObserving()
            }
        }
    }

    LaunchedEffect(messages.lastOrNull()?.messageId) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = peerName.ifBlank { peerUid },
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Direct chat",
            style = MaterialTheme.typography.bodyMedium
        )

        Button(
            onClick = {
                onOpenMap(21.0285, 105.8542, "Shared location demo")
            }
        ) {
            Text("Open Map demo")
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                loadError != null -> {
                    Text(
                        text = loadError.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                messages.isEmpty() -> {
                    Text(
                        text = "No messages yet. Send the first message.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = messages,
                            key = { message ->
                                message.messageId.ifBlank {
                                    "${message.createdAt}_${message.senderId}"
                                }
                            }
                        ) { message ->
                            ChatMessageBubble(
                                message = message,
                                isMine = message.senderId == currentUid
                            )
                        }
                    }
                }
            }
        }

        sendError?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                label = { Text("Message") },
                maxLines = 4,
                enabled = currentUid.isNotBlank() && !sending
            )

            Button(
                onClick = { sendMessage() },
                enabled = currentUid.isNotBlank() && inputText.trim().isNotEmpty() && !sending
            ) {
                if (sending) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Send")
                }
            }
        }
    }
}
