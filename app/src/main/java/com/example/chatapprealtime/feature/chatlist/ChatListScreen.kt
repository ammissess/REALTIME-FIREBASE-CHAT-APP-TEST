package com.example.chatapprealtime.feature.chatlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chatapprealtime.core.UserChatService
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatListScreen(
    onOpenChat: (chatId: String, peerUid: String, peerName: String) -> Unit,
    onOpenUserList: () -> Unit,
    onLogout: () -> Unit
) {
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
    val timeFormatter = remember { SimpleDateFormat("HH:mm dd/MM", Locale.getDefault()) }

    var conversations by remember { mutableStateOf(emptyList<UserChatItem>()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    DisposableEffect(currentUid) {
        loading = true
        error = null

        val stopObserving = UserChatService.observeUserChats(
            currentUid = currentUid,
            onResult = { items ->
                conversations = items
                loading = false
            },
            onError = { message ->
                error = message
                loading = false
            }
        )

        onDispose {
            stopObserving()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Cuoc tro chuyen",
            style = MaterialTheme.typography.headlineSmall
        )

        Button(
            onClick = onOpenUserList,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("New chat")
        }

        when {
            loading -> {
                CircularProgressIndicator()
            }

            error != null -> {
                Text(
                    text = error.orEmpty(),
                    color = MaterialTheme.colorScheme.error
                )
            }

            conversations.isEmpty() -> {
                Text("Chua co cuoc tro chuyen nao")
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = conversations,
                        key = { item -> item.chatId }
                    ) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onOpenChat(item.chatId, item.peerUid, item.peerName)
                                }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = item.peerName.ifBlank { item.peerUid },
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = item.lastMessage.ifBlank { "Chua co tin nhan" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Text(
                                    text = if (item.lastMessageAt > 0L) {
                                        timeFormatter.format(Date(item.lastMessageAt))
                                    } else {
                                        ""
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                FirebaseAuth.getInstance().signOut()
                onLogout()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Dang xuat")
        }
    }
}
