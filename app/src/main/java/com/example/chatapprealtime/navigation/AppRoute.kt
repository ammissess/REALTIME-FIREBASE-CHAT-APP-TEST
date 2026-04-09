package com.example.chatapprealtime.navigation

sealed class AppRoute(val route: String) {
    data object Splash : AppRoute("splash")
    data object Auth : AppRoute("auth")
    data object ChatList : AppRoute("chat_list")
    data object UserList : AppRoute("user_list")
    data object ChatRoom : AppRoute("chat_room/{chatId}/{peerUid}/{peerName}") {
        fun create(chatId: String, peerUid: String, peerName: String): String {
            return "chat_room/$chatId/$peerUid/$peerName"
        }
    }
    data object Map : AppRoute("map/{lat}/{lng}/{label}") {
        fun create(lat: Double, lng: Double, label: String): String {
            return "map/$lat/$lng/$label"
        }
    }
}
