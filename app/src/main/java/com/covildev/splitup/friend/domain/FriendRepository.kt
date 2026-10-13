package com.covildev.splitup.friend.domain

import kotlinx.coroutines.flow.Flow

interface FriendRepository {
    fun getActiveFriends(): Flow<List<Friend>>

    fun getActiveFriendsWithoutUser(): Flow<List<Friend>>

    fun getUserFriend(): Flow<Friend?>

    suspend fun findUserFriend(): Friend?

    suspend fun hasUserFriend(): Boolean

    suspend fun findFriendByName(name: String): Friend?

    suspend fun findFriendById(id: Int): Friend?

    suspend fun addFriend(friend: Friend)

    suspend fun updateFriend(friend: Friend)

    suspend fun isFriendActive(id: Int): Boolean

    suspend fun deactivateFriend(id: Int)

    suspend fun hardDeleteFriend(id: Int)

}
