package com.example.droidmentor

import androidx.navigation.NavController

data class ChatUser(val name: String, val resourceName: String, val colorHex: String)

fun NavController.safePopBackStack() {
    if (previousBackStackEntry != null) popBackStack()
}