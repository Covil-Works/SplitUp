package com.covildev.splitup.friend.domain

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFriendGroupsUseCase @Inject constructor(
    private val repository: FriendGroupRepository
) {
    operator fun invoke(): Flow<List<FriendGroup>> = repository.getAllGroupsWithMembers()
}

sealed interface SaveFriendGroupResult {
    data class Success(val groupId: Int) : SaveFriendGroupResult
    data class Error(val message: String) : SaveFriendGroupResult
}

class CreateFriendGroupUseCase @Inject constructor(
    private val repository: FriendGroupRepository
) {
    suspend operator fun invoke(name: String, memberIds: Set<Int> = emptySet()): SaveFriendGroupResult {
        val trimmed = name.trim()
        if (trimmed.isBlank()) {
            return SaveFriendGroupResult.Error("O nome do grupo não pode estar vazio.")
        }
        val existing = repository.findGroupByName(trimmed)
        if (existing != null) {
            return SaveFriendGroupResult.Error("Já existe um grupo chamado '$trimmed'.")
        }
        val id = repository.createGroup(trimmed, memberIds).toInt()
        return SaveFriendGroupResult.Success(id)
    }
}

class UpdateFriendGroupUseCase @Inject constructor(
    private val repository: FriendGroupRepository
) {
    suspend operator fun invoke(
        groupId: Int,
        name: String,
        memberIds: Set<Int>
    ): SaveFriendGroupResult {
        val trimmed = name.trim()
        if (trimmed.isBlank()) {
            return SaveFriendGroupResult.Error("O nome do grupo não pode estar vazio.")
        }
        val existing = repository.findGroupByName(trimmed)
        if (existing != null && existing.id != groupId) {
            return SaveFriendGroupResult.Error("Já existe um grupo chamado '$trimmed'.")
        }
        repository.updateGroup(groupId, trimmed, memberIds)
        return SaveFriendGroupResult.Success(groupId)
    }
}

class DeleteFriendGroupUseCase @Inject constructor(
    private val repository: FriendGroupRepository
) {
    suspend operator fun invoke(groupId: Int) {
        repository.deleteGroup(groupId)
    }
}

class SetFriendGroupsUseCase @Inject constructor(
    private val repository: FriendGroupRepository
) {
    suspend operator fun invoke(friendId: Int, groupIds: Set<Int>) {
        repository.setFriendGroups(friendId, groupIds)
    }
}
