package com.example.droidmentor

sealed class Navigation(val route: String) {
    data object Chat : Navigation("chat/{$CHAT_ID_KEY}") {
        fun createRoute(chatId: String): String = "chat/${chatId}"
    }
    data object NewChat : Navigation("newChat")
    data object AllChats : Navigation("allChats")
    data object Sidebar : Navigation("sidebar")
    data object Settings : Navigation("settings")
    data object About : Navigation("about")
    data object Easter : Navigation("easter")

    companion object {
        const val CHAT_ID_KEY = "chatId"
    }
}