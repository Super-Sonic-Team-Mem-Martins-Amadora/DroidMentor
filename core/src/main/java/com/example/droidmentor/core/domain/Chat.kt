package com.example.droidmentor.core.domain

import java.time.LocalDateTime

data class Chat(
    // UNIQUE
    val id: String,
    val title: String,
    val createdDate: LocalDateTime = LocalDateTime.now(),
    val lastDateModified: LocalDateTime = createdDate,
){
    init {
        require(createdDate <= lastDateModified) {
            "Last date Modified must be greater or equal than createdDate"
        }
    }
}