package com.covildev.splitup.history.domain

import com.covildev.splitup.check.domain.Check
import com.covildev.splitup.check.domain.CheckRepository
import com.covildev.splitup.check.domain.CheckStatus
import com.covildev.splitup.common.utils.CurrencyUtils
import com.covildev.splitup.friend.domain.Friend
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchPaidChecksUseCaseTest {

    @Test
    fun searchPaidChecks_delegatesQueryToRepository() = runBlocking {
        val paidChecks = listOf(
            Check(id = 1, name = "Jantar Sexta", creationDate = 1000L, closingDate = 2000L, status = CheckStatus.PAID),
            Check(id = 2, name = "Happy Hour", creationDate = 1500L, closingDate = 2500L, status = CheckStatus.PAID)
        )
        val fakeRepo = object : CheckRepository {
            override fun getAllChecks(): Flow<List<Check>> = MutableStateFlow(paidChecks)
            override fun getChecksByStatus(status: CheckStatus): Flow<List<Check>> = MutableStateFlow(paidChecks)
            override fun getCheckByIdFlow(id: Int): Flow<Check?> = MutableStateFlow(paidChecks.find { it.id == id })
            override suspend fun getCheckById(id: Int): Check? = paidChecks.find { it.id == id }
            override suspend fun saveCheck(check: Check): Long = check.id.toLong()
            override suspend fun deleteCheck(check: Check) = Unit
            override suspend fun addParticipant(checkId: Int, friendId: Int) = Unit
            override suspend fun removeParticipant(checkId: Int, friendId: Int) = Unit
            override fun getParticipants(checkId: Int): Flow<List<Friend>> = MutableStateFlow(emptyList())
            override suspend fun addParticipants(checkId: Int, friendIds: List<Int>) = Unit
            override suspend fun getOpenChecksForFriend(friendId: Int): List<Check> = emptyList()
            override suspend fun hasAnyParticipation(friendId: Int): Boolean = false
            override fun searchPaidChecks(query: String): Flow<List<Check>> {
                return MutableStateFlow(
                    paidChecks.filter { it.name.contains(query, ignoreCase = true) }
                )
            }
        }

        val useCase = SearchPaidChecksUseCase(fakeRepo)
        val result = useCase("Jantar").first()
        assertEquals(1, result.size)
        assertEquals("Jantar Sexta", result.first().name)
    }

    @Test
    fun formatBrl_formatsCentsToBrazilianReal() {
        assertEquals("R$ 145,00", CurrencyUtils.formatBrl(14500L))
        assertEquals("R$ 0,50", CurrencyUtils.formatBrl(50L))
        assertEquals("R$ 0,00", CurrencyUtils.formatBrl(0L))
    }
}
