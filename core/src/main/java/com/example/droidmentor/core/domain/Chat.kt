package com.example.droidmentor.core.domain

import java.time.LocalDateTime
import java.util.UUID

data class Chat(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val createdDate: LocalDateTime = LocalDateTime.now(),
    val lastDateModified: LocalDateTime = createdDate,
    val model: String,
    val ball: Boolean = false
){
    init {
        require(createdDate <= lastDateModified) {
            "Last date Modified must be greater or equal than createdDate"
        }
    }
}