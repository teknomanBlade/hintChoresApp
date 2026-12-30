package com.example.myapplication.view.navigation

sealed class Screen(val route:String){
    object MainScreen: Screen("main_screen")
    object MessagesScreen: Screen("messages_screen")
    object PermissionsScreen: Screen("permissions_screen")
    object HistoryScreen: Screen("history_screen")
    object EditMessageScreen: Screen("edit_message_screen/{messageId}") {
        fun createRoute(messageId: Long) = "edit_message_screen/$messageId"
    }
}

val itemsBottomNav = listOf(Screen.MainScreen, Screen.MessagesScreen, Screen.HistoryScreen)