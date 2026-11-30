package com.covildev.splitup.friend.domain

data class Friend(
    val id: Int = 0,
    val name: String,
    val isActive: Boolean,
    val isUser: Boolean = false
)

