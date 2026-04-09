package com.example.chatapprealtime.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.chatapprealtime.feature.auth.AuthScreen
import com.example.chatapprealtime.feature.chat.ChatRoomScreen
import com.example.chatapprealtime.feature.chatlist.ChatListScreen
import com.example.chatapprealtime.feature.map.MapScreen
import com.example.chatapprealtime.feature.splash.SplashScreen
import com.example.chatapprealtime.feature.users.UserListScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.Splash.route
    ) {
        composable(AppRoute.Splash.route) {
            SplashScreen(
                onNavigateToAuth = {
                    navController.navigate(AppRoute.Auth.route) {
                        popUpTo(AppRoute.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToChatList = {
                    navController.navigate(AppRoute.ChatList.route) {
                        popUpTo(AppRoute.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoute.Auth.route) {
            AuthScreen(
                onContinue = {
                    navController.navigate(AppRoute.ChatList.route) {
                        popUpTo(AppRoute.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoute.ChatList.route) {
            ChatListScreen(
                onOpenChat = { chatId, peerUid, peerName ->
                    navController.navigate(
                        AppRoute.ChatRoom.create(chatId, peerUid, peerName)
                    )
                },
                onOpenUserList = {
                    navController.navigate(AppRoute.UserList.route)
                },
                onLogout = {
                    navController.navigate(AppRoute.Auth.route) {
                        popUpTo(AppRoute.ChatList.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoute.UserList.route) {
            UserListScreen(
                onOpenChat = { chatId, peerUid, peerName ->
                    navController.navigate(
                        AppRoute.ChatRoom.create(chatId, peerUid, peerName)
                    )
                }
            )
        }

        composable(
            route = AppRoute.ChatRoom.route,
            arguments = listOf(
                navArgument("chatId") { type = NavType.StringType },
                navArgument("peerUid") { type = NavType.StringType },
                navArgument("peerName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            ChatRoomScreen(
                chatId = backStackEntry.arguments?.getString("chatId").orEmpty(),
                peerUid = backStackEntry.arguments?.getString("peerUid").orEmpty(),
                peerName = backStackEntry.arguments?.getString("peerName").orEmpty(),
                onOpenMap = { lat, lng, label ->
                    navController.navigate(AppRoute.Map.create(lat, lng, label))
                }
            )
        }

        composable(
            route = AppRoute.Map.route,
            arguments = listOf(
                navArgument("lat") { type = NavType.StringType },
                navArgument("lng") { type = NavType.StringType },
                navArgument("label") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            MapScreen(
                lat = backStackEntry.arguments?.getString("lat")?.toDoubleOrNull() ?: 21.0285,
                lng = backStackEntry.arguments?.getString("lng")?.toDoubleOrNull() ?: 105.8542,
                label = backStackEntry.arguments?.getString("label").orEmpty()
            )
        }
    }
}
