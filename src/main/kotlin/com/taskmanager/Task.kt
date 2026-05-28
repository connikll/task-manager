package com.taskmanager

import java.time.LocalDateTime

data class Task(
    val id: Int,
    var title: String,
    var description: String = "",
    var priority: Int = 3, // 1-5
    var isDone: Boolean = false,
    val createdAt: LocalDateTime = LocalDateTime.now()
)