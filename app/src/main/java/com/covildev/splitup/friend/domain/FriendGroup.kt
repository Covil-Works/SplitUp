package com.covildev.splitup.friend.domain

data class FriendGroup(
    val id: Int = 0,
    val name: String,
    val memberIds: Set<Int> = emptySet()
)
