package com.covildev.splitup.friend.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "friend_group_cross_ref",
    primaryKeys = ["group_id", "friend_id"],
    foreignKeys = [
        ForeignKey(
            entity = FriendGroupEntity::class,
            parentColumns = ["group_id"],
            childColumns = ["group_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FriendEntity::class,
            parentColumns = ["friend_id"],
            childColumns = ["friend_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["group_id"]),
        Index(value = ["friend_id"])
    ]
)
data class FriendGroupCrossRef(
    @ColumnInfo(name = "group_id")
    val groupId: Int,

    @ColumnInfo(name = "friend_id")
    val friendId: Int
)
