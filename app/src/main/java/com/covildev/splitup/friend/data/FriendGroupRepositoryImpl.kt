package com.covildev.splitup.friend.data

import com.covildev.splitup.friend.domain.FriendGroup
import com.covildev.splitup.friend.domain.FriendGroupRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class FriendGroupRepositoryImpl @Inject constructor(
    private val dao: FriendGroupDao
) : FriendGroupRepository {

    override fun getAllGroupsWithMembers(): Flow<List<FriendGroup>> {
        return combine(
            dao.getAllGroups(),
            dao.getAllCrossRefs()
        ) { groups, crossRefs ->
            val membersByGroup = crossRefs.groupBy(
                keySelector = { it.groupId },
                valueTransform = { it.friendId }
            )
            groups.map { entity ->
                FriendGroup(
                    id = entity.id,
                    name = entity.name,
                    memberIds = membersByGroup[entity.id]?.toSet().orEmpty()
                )
            }
        }
    }

    override suspend fun findGroupByName(name: String): FriendGroup? {
        val entity = dao.findByName(name) ?: return null
        val members = dao.getFriendIdsInGroup(entity.id).toSet()
        return FriendGroup(id = entity.id, name = entity.name, memberIds = members)
    }

    override suspend fun createGroup(name: String, memberIds: Set<Int>): Long {
        val groupId = dao.insertGroup(FriendGroupEntity(name = name))
        if (memberIds.isNotEmpty()) {
            dao.replaceGroupMembers(groupId.toInt(), memberIds)
        }
        return groupId
    }

    override suspend fun updateGroup(groupId: Int, name: String, memberIds: Set<Int>) {
        dao.updateGroup(FriendGroupEntity(id = groupId, name = name))
        dao.replaceGroupMembers(groupId, memberIds)
    }

    override suspend fun deleteGroup(groupId: Int) {
        dao.deleteGroup(groupId)
    }

    override suspend fun setFriendGroups(friendId: Int, groupIds: Set<Int>) {
        dao.replaceFriendGroups(friendId, groupIds)
    }
}
