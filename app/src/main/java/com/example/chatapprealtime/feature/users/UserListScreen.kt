package com.example.chatapprealtime.feature.users

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.chatapprealtime.core.ChatBootstrapper
import com.example.chatapprealtime.core.FirebaseRefs
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

data class UserUi(
    val uid: String = "",
    val displayName: String = ""
)

@Composable
fun UserListScreen(
    onOpenChat: (chatId: String, peerUid: String, peerName: String) -> Unit
) {
    var users by remember { mutableStateOf(emptyList<UserUi>()) }
    var myName by remember { mutableStateOf("") }
    var loadingChat by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        val usersRef = FirebaseRefs.database.reference.child("users")
        val myRef = FirebaseRefs.database.reference.child("users").child(currentUid)

        val myListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                myName = snapshot.child("displayName").getValue(String::class.java).orEmpty()
            }

            override fun onCancelled(error: DatabaseError) = Unit
        }

        val usersListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val result = mutableListOf<UserUi>()

                snapshot.children.forEach { child ->
                    val uid = child.child("uid").getValue(String::class.java).orEmpty()
                    val name = child.child("displayName").getValue(String::class.java).orEmpty()

                    if (uid.isNotBlank() && uid != currentUid) {
                        result.add(UserUi(uid = uid, displayName = name))
                    }
                }

                users = result
            }

            override fun onCancelled(error: DatabaseError) = Unit
        }

        myRef.addValueEventListener(myListener)
        usersRef.addValueEventListener(usersListener)

        onDispose {
            myRef.removeEventListener(myListener)
            usersRef.removeEventListener(usersListener)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Text(
            text = "Bat dau cuoc tro chuyen moi",
            style = MaterialTheme.typography.headlineSmall
        )

        if (users.isEmpty()) {
            Text(
                text = "Chua co nguoi dung khac",
                modifier = Modifier.padding(top = 12.dp)
            )
        } else {
            LazyColumn(modifier = Modifier.padding(top = 12.dp)) {
                items(users) { user ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable(enabled = !loadingChat) {
                                val myUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
                                loadingChat = true
                                error = null

                                ChatBootstrapper.createOrOpenDirectChat(
                                    myUid = myUid,
                                    myName = myName,
                                    peerUid = user.uid,
                                    peerName = user.displayName,
                                    onSuccess = { chatId ->
                                        loadingChat = false
                                        onOpenChat(chatId, user.uid, user.displayName)
                                    },
                                    onFailure = { message ->
                                        loadingChat = false
                                        error = message
                                    }
                                )
                            }
                    ) {
                        Text(
                            text = user.displayName.ifBlank { user.uid },
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }

        if (loadingChat) {
            CircularProgressIndicator(modifier = Modifier.padding(top = 12.dp))
        }

        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}
