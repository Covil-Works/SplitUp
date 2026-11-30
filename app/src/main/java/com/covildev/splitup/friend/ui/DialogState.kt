package com.covildev.splitup.friend.ui

import com.covildev.splitup.friend.domain.Friend
import com.covildev.splitup.friend.domain.FriendGroup

sealed interface DialogState {
    object Hidden : DialogState
    data class ConfirmDeactivation(val friend: Friend) : DialogState
    data class ConfirmReactivation(val friend: Friend) : DialogState
    data class ShowEdit(val friend: Friend) : DialogState
    data class CannotDelete(val friend: Friend, val checkNames: List<String>) : DialogState
    data class ConfirmHardDelete(val friend: Friend) : DialogState
    object CreateGroup : DialogState
    data class EditGroup(val group: FriendGroup) : DialogState
    data class ConfirmDeleteGroup(val group: FriendGroup) : DialogState
}
