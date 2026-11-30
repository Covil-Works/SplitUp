package com.covildev.splitup.history.domain

import com.covildev.splitup.check.domain.Check
import com.covildev.splitup.check.domain.CheckRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchPaidChecksUseCase @Inject constructor(
    private val repository: CheckRepository
) {
    operator fun invoke(query: String): Flow<List<Check>> {
        return repository.searchPaidChecks(query)
    }
}
