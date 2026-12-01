package com.example.droidmentor.core.domain

data class Msg(
    // UNIQUE
    val id: String,
    // UNIQUE
    val chatId: Int,
    // UNIQUE
    val order: Int,
    val content: String,
    val isUser: Boolean,
)
