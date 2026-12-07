package com.example.droidmentor

import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController

data class ChatAlert(val title: String, val message: String)

data class ChatUser(val name: String, val resource: Int, val color: Color? = null, val iconColor: Color? = Color.Unspecified, val outlineColor: Color = Color.White)

fun NavController.safePopBackStack() {
    if (previousBackStackEntry != null) popBackStack()
}