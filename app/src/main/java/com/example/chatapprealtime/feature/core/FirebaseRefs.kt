package com.example.chatapprealtime.core

import com.google.firebase.database.FirebaseDatabase

private const val DATABASE_URL =
    "https://chatapprealtime-bb2df-default-rtdb.asia-southeast1.firebasedatabase.app"

object FirebaseRefs {
    val database: FirebaseDatabase by lazy {
        FirebaseDatabase.getInstance(DATABASE_URL)
    }
}