package com.covildev.splitup.history.ui

import com.covildev.splitup.check.domain.Check

data class HistoryScreenState(
    val checks: List<Check> = emptyList(),
    val searchQuery: String = "",
    val participantsByCheckId: Map<Int, List<String>> = emptyMap(),
    val totalByCheckId: Map<Int, Long> = emptyMap(),
    val hasAnyPaidChecks: Boolean = false,
    val isLoading: Boolean = true
)
