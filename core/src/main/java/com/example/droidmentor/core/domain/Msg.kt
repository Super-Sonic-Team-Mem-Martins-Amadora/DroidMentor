package com.example.droidmentor.core.domain

import java.util.UUID

data class Msg(
    val id: String = UUID.randomUUID().toString(),
    val chatId: String,
    val order: Int,
    val content: String,
    val isUser: Boolean,
)
