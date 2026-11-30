package com.covildev.splitup.friend.domain

import timber.log.Timber
import javax.inject.Inject

class SaveUserFriendUseCase @Inject constructor(
    private val repository: FriendRepository
) {
    suspend operator fun invoke(name: String): Result<Friend> {
        val trimmed = name.trim()
        if (trimmed.isBlank()) {
            return Result.failure(InvalidFriendNameException("O nome não pode ser vazio."))
        }

        return try {
            val existing = repository.findUserFriend()
            val userFriend = if (existing != null) {
                val updated = existing.copy(name = trimmed, isActive = true, isUser = true)
                repository.updateFriend(updated)
                updated
            } else {
                val newFriend = Friend(name = trimmed, isActive = true, isUser = true)
                repository.addFriend(newFriend)
                repository.findUserFriend() ?: newFriend
            }
            Timber.i("Amigo 'Eu' salvo com sucesso: ${userFriend.name}")
            Result.success(userFriend)
        } catch (e: Exception) {
            Timber.e(e, "Erro ao salvar amigo 'Eu'")
            Result.failure(e)
        }
    }
}
