package com.covildev.splitup.history.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.covildev.splitup.check.domain.CalculateCheckTotalUseCase
import com.covildev.splitup.check.domain.Check
import com.covildev.splitup.check.domain.GetItemsByCheckUseCase
import com.covildev.splitup.check.domain.GetParticipantsUseCase
import com.covildev.splitup.history.domain.GetPaidChecksUseCase
import com.covildev.splitup.history.domain.SearchPaidChecksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getPaidChecksUseCase: GetPaidChecksUseCase,
    private val searchPaidChecksUseCase: SearchPaidChecksUseCase,
    private val getParticipantsUseCase: GetParticipantsUseCase,
    private val getItemsByCheckUseCase: GetItemsByCheckUseCase,
    private val calculateCheckTotalUseCase: CalculateCheckTotalUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryScreenState())
    val uiState: StateFlow<HistoryScreenState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")
    private val participantJobsByCheckId = mutableMapOf<Int, Job>()
    private val totalJobsByCheckId = mutableMapOf<Int, Job>()
    private val dateFormatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    init {
        Timber.i("HistoryViewModel inicializada.")
        observeHistory()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchQueryFlow.value = query
    }

    fun onClearSearch() {
        onSearchQueryChange("")
    }

    private fun observeHistory() {
        val allPaidFlow = getPaidChecksUseCase()
        val debouncedSearchFlow = searchQueryFlow
            .debounce(250L)
            .distinctUntilChanged()
            .flatMapLatest { query ->
                combine(
                    searchPaidChecksUseCase(query),
                    allPaidFlow
                ) { dbMatches, allPaid ->
                    val trimmed = query.trim()
                    val merged = if (trimmed.isBlank()) {
                        allPaid
                    } else {
                        val dateMatches = allPaid.filter { check ->
                            val dateStr = dateFormatter.format(Date(check.closingDate ?: check.creationDate))
                            dateStr.contains(trimmed, ignoreCase = true)
                        }
                        val seenIds = dbMatches.map { it.id }.toSet()
                        dbMatches + dateMatches.filter { it.id !in seenIds }
                    }
                    merged to allPaid.isNotEmpty()
                }
            }

        debouncedSearchFlow
            .onEach { (checks, hasAny) ->
                _uiState.update {
                    it.copy(
                        checks = checks,
                        hasAnyPaidChecks = hasAny,
                        isLoading = false
                    )
                }
                observeCheckSummaries(checks)
            }
            .launchIn(viewModelScope)
    }

    private fun observeCheckSummaries(checks: List<Check>) {
        val activeIds = checks.map { it.id }.toSet()

        participantJobsByCheckId.keys
            .filter { it !in activeIds }
            .forEach { checkId ->
                participantJobsByCheckId.remove(checkId)?.cancel()
            }

        totalJobsByCheckId.keys
            .filter { it !in activeIds }
            .forEach { checkId ->
                totalJobsByCheckId.remove(checkId)?.cancel()
            }

        checks.forEach { check ->
            if (participantJobsByCheckId[check.id] == null) {
                participantJobsByCheckId[check.id] = getParticipantsUseCase(check.id)
                    .onEach { participants ->
                        _uiState.update { state ->
                            state.copy(
                                participantsByCheckId = state.participantsByCheckId + (
                                    check.id to participants.map { it.name }
                                )
                            )
                        }
                    }
                    .launchIn(viewModelScope)
            }

            if (totalJobsByCheckId[check.id] == null) {
                totalJobsByCheckId[check.id] = getItemsByCheckUseCase(check.id)
                    .onEach { items ->
                        val total = calculateCheckTotalUseCase(items)
                        _uiState.update { state ->
                            state.copy(totalByCheckId = state.totalByCheckId + (check.id to total))
                        }
                    }
                    .launchIn(viewModelScope)
            }
        }
    }
}
