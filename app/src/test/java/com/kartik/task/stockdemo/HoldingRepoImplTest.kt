package com.kartik.task.stockdemo

import com.kartik.task.stockdemo.data.api.HoldingApiService
import com.kartik.task.stockdemo.data.api.HoldingList
import com.kartik.task.stockdemo.data.api.HoldingsResponse
import com.kartik.task.stockdemo.data.api.UserHolding
import com.kartik.task.stockdemo.data.database.UserHoldingDao
import com.kartik.task.stockdemo.data.database.UserHoldingEntity
import com.kartik.task.stockdemo.data.repository.HoldingRepoImpl
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers.anyList
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.kotlin.check
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever


class HoldingRepoImplTest {

    private lateinit var apiService: HoldingApiService
    private lateinit var dao: UserHoldingDao
    private lateinit var repository: HoldingRepoImpl

    @Before
    fun setup() {
        apiService = mock()
        dao = mock()
        repository = HoldingRepoImpl(apiService, dao)
    }

    @Test
    fun when_local_cache_has_extra_holdings_then_they_are_deleted() = runTest {
        val userHoldings = listOf(
            UserHolding(
                symbol = "ICICI",
                quantity = "100",
                ltp = 118.25,
                avgPrice = 110.0,
                close = 105.0
            ),
            UserHolding(
                symbol = "INFOSYS",
                quantity = "121",
                ltp = 1305.0,
                avgPrice = 1245.45,
                close = 1103.85
            )
        )
        val apiResponse = HoldingsResponse(HoldingList(userHolding = userHoldings))

        whenever(apiService.getHoldings()).thenReturn(apiResponse)

        val localHoldings = listOf(
            UserHoldingEntity(
                symbol = "ICICI",
                quantity = "100",
                ltp = 118.25,
                avgPrice = 110.0,
                close = 105.0
            ),
            UserHoldingEntity(
                symbol = "SBI",
                quantity = "150",
                ltp = 550.05,
                avgPrice = 501.0,
                close = 590.0
            ),
        )

        whenever(dao.getAllUserHolding()).thenReturn(localHoldings)

        repository.getHoldingsApi()

        verify(dao).deleteHoldings(
            listOf(
                UserHoldingEntity(
                    symbol = "SBI",
                    quantity = "150",
                    ltp = 550.05,
                    avgPrice = 501.0,
                    close = 590.0
                )
            )
        )

        verify(dao).insertAll(check {
            assertEquals(2, it.size)
            assertTrue(it.any { e -> e.symbol == "ICICI" })
            assertTrue(it.any { e -> e.symbol == "INFOSYS" })
        })
    }

    @Test
    fun when_local_cache_is_empty_then_only_insert_happens() = runTest {
        val userHoldings = listOf(
            UserHolding(
                symbol = "ICICI",
                quantity = "100",
                ltp = 118.25,
                avgPrice = 110.0,
                close = 105.0
            )
        )

        val apiResponse = HoldingsResponse(HoldingList(userHolding = userHoldings))

        whenever(apiService.getHoldings()).thenReturn(apiResponse)
        whenever(dao.getAllUserHolding()).thenReturn(emptyList())

        repository.getHoldingsApi()

        verify(dao, never()).deleteHoldings(anyList())

        verify(dao).insertAll(
            listOf(
                UserHoldingEntity(
                    symbol = "ICICI",
                    quantity = "100",
                    ltp = 118.25,
                    avgPrice = 110.0,
                    close = 105.0
                )
            )
        )
    }
}