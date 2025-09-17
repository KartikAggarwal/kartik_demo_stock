package com.kartik.task.stockdemo

import com.kartik.task.stockdemo.data.database.UserHoldingEntity
import com.kartik.task.stockdemo.data.repository.HoldingRepoImpl
import com.kartik.task.stockdemo.domain.usecases.HoldingUseCase
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.kotlin.whenever


class HoldingUseCaseTest {

    private lateinit var repository: HoldingRepoImpl
    private lateinit var useCase: HoldingUseCase

    @Before
    fun setup() {
        repository = mock()
        useCase = HoldingUseCase(repository)
    }

    @Test
    fun getHoldingsRemote_should_call_repository_and_return_mapped_domain_models() = runTest {

        val entities = listOf(
            UserHoldingEntity(
                symbol = "ICICI",
                quantity = "100",
                ltp = 118.25,
                avgPrice = 110.0,
                close = 105.0
            ),
            UserHoldingEntity(
                symbol = "INFOSYS",
                quantity = "121",
                ltp = 1305.0,
                avgPrice = 1245.45,
                close = 1103.85
            )
        )

        whenever(repository.getLocalHoldings()).thenReturn(entities)

        val result = useCase.getHoldingsRemote()

        verify(repository).getHoldingsApi()
        verify(repository).getLocalHoldings()

        assertEquals(2, result.size)
        assertEquals("ICICI", result[0].symbol)
        assertEquals(118.25, result[0].ltp, 0.0)
    }

    @Test
    fun getLocalHoldings_should_return_mapped_domain_models() = runTest {
        val entities = listOf(
            UserHoldingEntity(
                symbol = "INFOSYS",
                quantity = "121",
                ltp = 1305.0,
                avgPrice = 1245.45,
                close = 1103.85
            )
        )
        whenever(repository.getLocalHoldings()).thenReturn(entities)

        val result = useCase.getLocalHoldings()

        verify(repository).getLocalHoldings()
        assertEquals(1, result.size)
        assertEquals("INFOSYS", result[0].symbol)
        assertEquals("121", result[0].quantity)
    }
}
