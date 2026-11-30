package com.covildev.splitup.common.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.covildev.splitup.check.data.CheckDao
import com.covildev.splitup.check.data.CheckEntity
import com.covildev.splitup.check.data.FriendParticipateCheckEntity
import com.covildev.splitup.check.data.FriendShareItemEntity
import com.covildev.splitup.check.data.ItemDao
import com.covildev.splitup.check.data.ItemEntity
import com.covildev.splitup.friend.data.FriendDao
import com.covildev.splitup.friend.data.FriendEntity
import com.covildev.splitup.friend.data.FriendGroupCrossRef
import com.covildev.splitup.friend.data.FriendGroupDao
import com.covildev.splitup.friend.data.FriendGroupEntity

@Database(
    entities = [
        FriendEntity::class,
        FriendGroupEntity::class,
        FriendGroupCrossRef::class,
        ItemEntity::class,
        CheckEntity::class,
        FriendShareItemEntity::class,
        FriendParticipateCheckEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun friendDao(): FriendDao
    abstract fun friendGroupDao(): FriendGroupDao
    abstract fun checkDao(): CheckDao
    abstract fun itemDao(): ItemDao
}
