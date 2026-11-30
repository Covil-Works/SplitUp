package com.covildev.splitup.friend.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FriendGroupDao {
    @Query("SELECT * FROM friend_group ORDER BY group_name ASC")
    fun getAllGroups(): Flow<List<FriendGroupEntity>>

    @Query("SELECT * FROM friend_group_cross_ref")
    fun getAllCrossRefs(): Flow<List<FriendGroupCrossRef>>

    @Query("SELECT friend_id FROM friend_group_cross_ref WHERE group_id = :groupId")
    suspend fun getFriendIdsInGroup(groupId: Int): List<Int>

    @Query("SELECT * FROM friend_group WHERE LOWER(group_name) = LOWER(:name) LIMIT 1")
    suspend fun findByName(name: String): FriendGroupEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertGroup(group: FriendGroupEntity): Long

    @Update
    suspend fun updateGroup(group: FriendGroupEntity): Int

    @Query("DELETE FROM friend_group WHERE group_id = :groupId")
    suspend fun deleteGroup(groupId: Int)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCrossRefs(refs: List<FriendGroupCrossRef>)

    @Query("DELETE FROM friend_group_cross_ref WHERE friend_id = :friendId")
    suspend fun deleteAllGroupsForFriend(friendId: Int)

    @Query("DELETE FROM friend_group_cross_ref WHERE group_id = :groupId")
    suspend fun deleteAllFriendsFromGroup(groupId: Int)

    @Transaction
    suspend fun replaceFriendGroups(friendId: Int, groupIds: Set<Int>) {
        deleteAllGroupsForFriend(friendId)
        if (groupIds.isNotEmpty()) {
            insertCrossRefs(groupIds.map { FriendGroupCrossRef(groupId = it, friendId = friendId) })
        }
    }

    @Transaction
    suspend fun replaceGroupMembers(groupId: Int, friendIds: Set<Int>) {
        deleteAllFriendsFromGroup(groupId)
        if (friendIds.isNotEmpty()) {
            insertCrossRefs(friendIds.map { FriendGroupCrossRef(groupId = groupId, friendId = it) })
        }
    }
}
