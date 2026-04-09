package com.example.chatapprealtime

import android.app.Application
import com.example.chatapprealtime.core.FirebaseRefs

class ChatAppRealtimeApp : Application() {
    override fun onCreate() {
        super.onCreate()

        runCatching {
            FirebaseRefs.database.setPersistenceEnabled(true)
        }
    }
}