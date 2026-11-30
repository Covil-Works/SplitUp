package com.covildev.splitup.friend.domain

import com.covildev.splitup.friend.ui.FriendScreenState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FriendGroupUseCasesTest {

    private lateinit var fakeRepository: FakeFriendGroupRepository
    private lateinit var getFriendGroupsUseCase: GetFriendGroupsUseCase
    private lateinit var createFriendGroupUseCase: CreateFriendGroupUseCase
    private lateinit var updateFriendGroupUseCase: UpdateFriendGroupUseCase
    private lateinit var deleteFriendGroupUseCase: DeleteFriendGroupUseCase
    private lateinit var setFriendGroupsUseCase: SetFriendGroupsUseCase

    @Before
    fun setup() {
        fakeRepository = FakeFriendGroupRepository()
        getFriendGroupsUseCase = GetFriendGroupsUseCase(fakeRepository)
        createFriendGroupUseCase = CreateFriendGroupUseCase(fakeRepository)
        updateFriendGroupUseCase = UpdateFriendGroupUseCase(fakeRepository)
        deleteFriendGroupUseCase = DeleteFriendGroupUseCase(fakeRepository)
        setFriendGroupsUseCase = SetFriendGroupsUseCase(fakeRepository)
    }

    @Test
    fun createGroup_succeedsWithMembers() = runBlocking {
        val result = createFriendGroupUseCase("Churrasco", setOf(1, 2))
        assertTrue(result is SaveFriendGroupResult.Success)
        val groups = getFriendGroupsUseCase().first()
        assertEquals(1, groups.size)
        assertEquals("Churrasco", groups.first().name)
        assertEquals(setOf(1, 2), groups.first().memberIds)
    }

    @Test
    fun createGroup_rejectsBlankAndDuplicateNames() = runBlocking {
        val blankResult = createFriendGroupUseCase("   ", emptySet())
        assertTrue(blankResult is SaveFriendGroupResult.Error)

        createFriendGroupUseCase("Trabalho", setOf(3))
        val dupResult = createFriendGroupUseCase("trabalho", setOf(4))
        assertTrue(dupResult is SaveFriendGroupResult.Error)
    }

    @Test
    fun updateAndDeleteGroup_updatesStateCorrectly() = runBlocking {
        val created = createFriendGroupUseCase("Futebol", setOf(1)) as SaveFriendGroupResult.Success
        val updateResult = updateFriendGroupUseCase(created.groupId, "Futebol Quinta", setOf(1, 2, 3))
        assertTrue(updateResult is SaveFriendGroupResult.Success)

        val updated = getFriendGroupsUseCase().first().first()
        assertEquals("Futebol Quinta", updated.name)
        assertEquals(setOf(1, 2, 3), updated.memberIds)

        deleteFriendGroupUseCase(created.groupId)
        assertTrue(getFriendGroupsUseCase().first().isEmpty())
    }

    @Test
    fun setFriendGroups_replacesMembershipsWithoutAffectingOtherFriends() = runBlocking {
        val g1 = (createFriendGroupUseCase("Churrasco", setOf(1, 2)) as SaveFriendGroupResult.Success).groupId
        val g2 = (createFriendGroupUseCase("Trabalho", setOf(2)) as SaveFriendGroupResult.Success).groupId

        setFriendGroupsUseCase(friendId = 1, groupIds = setOf(g2))

        val groups = getFriendGroupsUseCase().first().associateBy { it.id }
        assertEquals(setOf(2), groups[g1]?.memberIds)
        assertEquals(setOf(1, 2), groups[g2]?.memberIds)
    }

    @Test
    fun friendScreenState_filtersBySelectedGroupAndShowsAllWhenNull() {
        val ana = Friend(id = 1, name = "Ana", isActive = true)
        val carlos = Friend(id = 2, name = "Carlos", isActive = true)
        val marina = Friend(id = 3, name = "Marina", isActive = true)
        val churrasco = FriendGroup(id = 10, name = "Churrasco", memberIds = setOf(1, 2))

        val allState = FriendScreenState(
            friends = listOf(ana, carlos, marina),
            groups = listOf(churrasco),
            selectedGroupId = null
        )
        assertEquals(3, allState.filteredFriends.size)
        assertEquals(listOf(churrasco), allState.groupsForFriend(1))
        assertTrue(allState.groupsForFriend(3).isEmpty())

        val filteredState = allState.copy(selectedGroupId = 10)
        assertEquals(listOf(ana, carlos), filteredState.filteredFriends)
    }

    private class FakeFriendGroupRepository : FriendGroupRepository {
        private var nextId = 1
        private val groupsFlow = MutableStateFlow<List<FriendGroup>>(emptyList())

        override fun getAllGroupsWithMembers(): Flow<List<FriendGroup>> = groupsFlow

        override suspend fun findGroupByName(name: String): FriendGroup? {
            return groupsFlow.value.firstOrNull { it.name.equals(name, ignoreCase = true) }
        }

        override suspend fun createGroup(name: String, memberIds: Set<Int>): Long {
            val id = nextId++
            groupsFlow.value = groupsFlow.value + FriendGroup(id = id, name = name, memberIds = memberIds)
            return id.toLong()
        }

        override suspend fun updateGroup(groupId: Int, name: String, memberIds: Set<Int>) {
            groupsFlow.value = groupsFlow.value.map {
                if (it.id == groupId) it.copy(name = name, memberIds = memberIds) else it
            }
        }

        override suspend fun deleteGroup(groupId: Int) {
            groupsFlow.value = groupsFlow.value.filterNot { it.id == groupId }
        }

        override suspend fun setFriendGroups(friendId: Int, groupIds: Set<Int>) {
            groupsFlow.value = groupsFlow.value.map { group ->
                val newMembers = if (group.id in groupIds) {
                    group.memberIds + friendId
                } else {
                    group.memberIds - friendId
                }
                group.copy(memberIds = newMembers)
            }
        }
    }
}
