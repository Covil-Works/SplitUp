package com.covildev.splitup.check.ui

import com.covildev.splitup.check.domain.Check
import com.covildev.splitup.friend.domain.Friend

data class CheckScreenState(
    val checks: List<Check> = emptyList(),
    val isLoading: Boolean = true,
    val infoDialogMessage: String? = null,
    val participantsByCheckId: Map<Int, List<String>> = emptyMap(),
    val totalByCheckId: Map<Int, Long> = emptyMap(),
    val userFriend: Friend? = null
)

