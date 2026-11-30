package com.covildev.splitup.friend.data

import com.covildev.splitup.friend.domain.Friend

fun Friend.toEntity(): FriendEntity {
    return FriendEntity(
        id = this.id,
        name = this.name,
        isActive = this.isActive,
        isUser = this.isUser
    )
}

fun FriendEntity.toDomain(): Friend {
    return Friend(
        id = this.id,
        name = this.name,
        isActive = this.isActive,
        isUser = this.isUser
    )
}

