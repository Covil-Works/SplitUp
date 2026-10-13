package com.covildev.splitup.friend.domain

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserFriendUseCase @Inject constructor(
    private val repository: FriendRepository
) {
    operator fun invoke(): Flow<Friend?> {
        return repository.getUserFriend()
    }

    suspend fun get(): Friend? {
        return repository.findUserFriend()
    }
}
