package com.covildev.splitup.friend.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "friend_group")
data class FriendGroupEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "group_id")
    val id: Int = 0,

    @ColumnInfo(name = "group_name")
    val name: String
)
