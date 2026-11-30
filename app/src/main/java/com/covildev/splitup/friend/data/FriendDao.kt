package com.covildev.splitup.friend.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FriendDao {
    @Insert
    suspend fun insert(friend: FriendEntity): Long

    @Update
    suspend fun update(friend: FriendEntity): Int

    @Query("SELECT * from friend WHERE friend_is_active = 1 ORDER BY friend_name ASC")
    fun getActiveFriends(): Flow<List<FriendEntity>>

    @Query("SELECT * FROM friend WHERE friend_is_active = 1 AND friend_is_user = 0 ORDER BY friend_name ASC")
    fun getActiveFriendsWithoutUser(): Flow<List<FriendEntity>>

    @Query("SELECT * FROM friend WHERE friend_is_user = 1 AND friend_is_active = 1 LIMIT 1")
    fun getUserFriend(): Flow<FriendEntity?>

    @Query("SELECT * FROM friend WHERE friend_is_user = 1 LIMIT 1")
    suspend fun findUserFriend(): FriendEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM friend WHERE friend_is_user = 1 AND friend_is_active = 1 LIMIT 1)")
    fun hasUserFriendFlow(): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM friend WHERE friend_is_user = 1 AND friend_is_active = 1 LIMIT 1)")
    suspend fun hasUserFriend(): Boolean

    @Query("SELECT * FROM friend WHERE friend_name = :name LIMIT 1")
    suspend fun findByName(name: String): FriendEntity?

    @Query("SELECT * FROM friend WHERE friend_id = :id")
    suspend fun findById(id: Int): FriendEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM friend WHERE friend_id = :id AND friend_is_active = 1 LIMIT 1)")
    suspend fun isFriendActive(id: Int): Boolean

    @Query("UPDATE friend SET friend_is_active = 0 WHERE friend_id = :id")
    suspend fun deactivateFriend(id: Int): Int

    @Query("DELETE FROM friend WHERE friend_id = :id")
    suspend fun hardDelete(id: Int)
}

