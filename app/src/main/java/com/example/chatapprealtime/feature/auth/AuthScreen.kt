package com.example.chatapprealtime.feature.auth

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chatapprealtime.core.FirebaseRefs
import com.google.firebase.auth.FirebaseAuth

private const val TAG = "AuthScreen"

@Composable
fun AuthScreen(
    onContinue: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Mini Chat Realtime")
        Text("Nhập tên để vào app")

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            label = { Text("Tên hiển thị") }
        )

        Button(
            onClick = {
                if (username.isBlank()) {
                    error = "Tên không được để trống"
                    return@Button
                }

                loading = true
                error = null
                Log.d(TAG, "Start anonymous sign in")

                FirebaseAuth.getInstance()
                    .signInAnonymously()
                    .addOnCompleteListener { task ->
                        Log.d(TAG, "signInAnonymously completed: success=${task.isSuccessful}")

                        if (!task.isSuccessful) {
                            loading = false
                            error = task.exception?.message ?: "Anonymous auth failed"
                            Log.e(TAG, "Anonymous auth failed", task.exception)
                            return@addOnCompleteListener
                        }

                        val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
                        val now = System.currentTimeMillis()

                        Log.d(TAG, "Anonymous uid=$uid")

                        val userMap = mapOf(
                            "uid" to uid,
                            "displayName" to username.trim(),
                            "avatarUrl" to "",
                            "createdAt" to now,
                            "updatedAt" to now,
                            "lastSeen" to now,
                            "isOnline" to true
                        )

                        val ref = FirebaseRefs.database.reference
                            .child("users")
                            .child(uid)

                        Log.d(TAG, "Start saving user to DB path=${ref.path}")

                        ref.setValue(userMap)
                            .addOnSuccessListener {
                                Log.d(TAG, "Save user success")
                                loading = false
                                onContinue()
                            }
                            .addOnFailureListener { exception ->
                                Log.e(TAG, "Save user failed", exception)
                                loading = false
                                error = exception.message ?: "Save user failed"
                            }
                    }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            enabled = !loading
        ) {
            if (loading) {
                CircularProgressIndicator()
            } else {
                Text("Tiếp tục")
            }
        }

        error?.let {
            Text(
                text = it,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}