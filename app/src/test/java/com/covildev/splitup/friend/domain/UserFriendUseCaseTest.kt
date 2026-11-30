package com.covildev.splitup.friend.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UserFriendUseCaseTest {

    private lateinit var fakeRepository: FakeFriendRepository
    private lateinit var getUserFriendUseCase: GetUserFriendUseCase
    private lateinit var saveUserFriendUseCase: SaveUserFriendUseCase

    @Before
    fun setup() {
        fakeRepository = FakeFriendRepository()
        getUserFriendUseCase = GetUserFriendUseCase(fakeRepository)
        saveUserFriendUseCase = SaveUserFriendUseCase(fakeRepository)
    }

    @Test
    fun saveUserFriend_createsNewUserFriend_whenNoneExists() = runBlocking {
        val result = saveUserFriendUseCase("Arthur")
        assertTrue(result.isSuccess)
        val friend = result.getOrNull()
        assertNotNull(friend)
        assertEquals("Arthur", friend?.name)
        assertTrue(friend?.isUser == true)
        assertTrue(friend?.isActive == true)

        val retrieved = getUserFriendUseCase.get()
        assertEquals("Arthur", retrieved?.name)
        assertTrue(retrieved?.isUser == true)
    }

    @Test
    fun saveUserFriend_updatesExistingUserFriend() = runBlocking {
        saveUserFriendUseCase("Arthur")
        val updateResult = saveUserFriendUseCase("Arthur Henrique")

        assertTrue(updateResult.isSuccess)
        val updated = updateResult.getOrNull()
        assertEquals("Arthur Henrique", updated?.name)
        assertTrue(updated?.isUser == true)

        val retrieved = getUserFriendUseCase().first()
        assertEquals("Arthur Henrique", retrieved?.name)
    }

    @Test
    fun saveUserFriend_fails_whenNameIsBlank() = runBlocking {
        val result = saveUserFriendUseCase("   ")
        assertTrue(result.isFailure)
    }

    private class FakeFriendRepository : FriendRepository {
        private val friends = mutableListOf<Friend>()
        private val userFriendFlow = MutableStateFlow<Friend?>(null)

        override fun getActiveFriends(): Flow<List<Friend>> {
            return MutableStateFlow(friends.filter { it.isActive })
        }

        override fun getActiveFriendsWithoutUser(): Flow<List<Friend>> {
            return MutableStateFlow(friends.filter { it.isActive && !it.isUser })
        }

        override fun getUserFriend(): Flow<Friend?> = userFriendFlow

        override suspend fun findUserFriend(): Friend? {
            return friends.firstOrNull { it.isUser }
        }

        override suspend fun hasUserFriend(): Boolean {
            return friends.any { it.isUser && it.isActive }
        }

        override suspend fun findFriendByName(name: String): Friend? {
            return friends.firstOrNull { it.name == name }
        }

        override suspend fun findFriendById(id: Int): Friend? {
            return friends.firstOrNull { it.id == id }
        }

        override suspend fun addFriend(friend: Friend) {
            val toAdd = friend.copy(id = friends.size + 1)
            friends.add(toAdd)
            if (toAdd.isUser) {
                userFriendFlow.value = toAdd
            }
        }

        override suspend fun updateFriend(friend: Friend) {
            val index = friends.indexOfFirst { it.id == friend.id }
            if (index != -1) {
                friends[index] = friend
            } else if (friend.isUser) {
                friends.add(friend)
            }
            if (friend.isUser) {
                userFriendFlow.value = friend
            }
        }

        override suspend fun isFriendActive(id: Int): Boolean {
            return friends.firstOrNull { it.id == id }?.isActive == true
        }

        override suspend fun deactivateFriend(id: Int) {
            val index = friends.indexOfFirst { it.id == id }
            if (index != -1) {
                friends[index] = friends[index].copy(isActive = false)
            }
        }

        override suspend fun hardDeleteFriend(id: Int) {
            friends.removeAll { it.id == id }
        }
    }
}
