package com.example.dailytaskmanager

data class Task(
    val id: Int,
    var title: String,
    var deadlineDate: String,
    var deadlineTime: String,
    var isDone: Boolean = false
)