package com.covildev.splitup.friend.domain

import kotlinx.coroutines.flow.Flow

interface FriendGroupRepository {
    fun getAllGroupsWithMembers(): Flow<List<FriendGroup>>
    suspend fun findGroupByName(name: String): FriendGroup?
    suspend fun createGroup(name: String, memberIds: Set<Int>): Long
    suspend fun updateGroup(groupId: Int, name: String, memberIds: Set<Int>)
    suspend fun deleteGroup(groupId: Int)
    suspend fun setFriendGroups(friendId: Int, groupIds: Set<Int>)
}
