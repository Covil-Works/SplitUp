package com.covildev.splitup.friend.ui

import com.covildev.splitup.friend.domain.Friend
import com.covildev.splitup.friend.domain.FriendGroup

data class FriendScreenState(
    val userFriend: Friend? = null,
    val friends: List<Friend> = emptyList(),
    val groups: List<FriendGroup> = emptyList(),
    val selectedGroupId: Int? = null,
    val groupErrorMessage: String? = null,
    val isLoading: Boolean = true,
    val dialogState: DialogState = DialogState.Hidden
) {
    val filteredFriends: List<Friend>
        get() {
            val activeGroupId = selectedGroupId ?: return friends
            val group = groups.find { it.id == activeGroupId } ?: return friends
            return friends.filter { it.id in group.memberIds }
        }

    fun groupsForFriend(friendId: Int): List<FriendGroup> {
        return groups.filter { friendId in it.memberIds }
    }
}
