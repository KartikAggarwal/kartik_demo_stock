package com.kartik.task.stockdemo

import com.kartik.task.stockdemo.domain.model.UserHoldingModel
import com.kartik.task.stockdemo.domain.usecases.HoldingUseCase
import com.kartik.task.stockdemo.presentation.network.NetworkConnectivityObserver
import com.kartik.task.stockdemo.presentation.viewmodel.HoldingViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.kotlin.whenever

class HoldingViewModelTest {
    private lateinit var useCase: HoldingUseCase
    private lateinit var networkObserver: NetworkConnectivityObserver
    private lateinit var viewModel: HoldingViewModel
    private val isConnectedFlow = MutableStateFlow(true)

    @Before
    fun setup() {
        useCase = mock()
        networkObserver = mock()
        whenever(networkObserver.isConnected).thenReturn(isConnectedFlow)
        viewModel = HoldingViewModel(useCase, networkObserver)
    }

    @Test
    fun toggleSummary_should_flip_state() {
        val initial = viewModel.isSummaryExpanded
        viewModel.toggleSummary()
        assertNotEquals(initial, viewModel.isSummaryExpanded)
    }

    @Test
    fun fetchUserHoldings_with_network_connected_should_call_getHoldingsRemote() = runTest {
        val holdings = listOf(
            UserHoldingModel(
                symbol = "ICICI",
                quantity = "100",
                ltp = 118.25,
                avgPrice = 110.0,
                close = 105.0
            ),
            UserHoldingModel(
                symbol = "INFOSYS",
                quantity = "121",
                ltp = 1305.0,
                avgPrice = 1245.45,
                close = 1103.85
            )
        )
        whenever(useCase.getHoldingsRemote()).thenReturn(holdings)
        viewModel.fetchUserHoldings()
        verify(useCase).getHoldingsRemote()
    }

    @Test
    fun fetchUserHoldings_with_network_disconnected_should_call_getLocalHoldings() = runTest {
        isConnectedFlow.value = false
        val holdings = listOf(
            UserHoldingModel(
                symbol = "INFOSYS",
                quantity = "121",
                ltp = 1305.0,
                avgPrice = 1245.45,
                close = 1103.85
            )
        )
        whenever(useCase.getLocalHoldings()).thenReturn(holdings)
        viewModel.fetchUserHoldings()
        verify(useCase).getLocalHoldings()
    }

    @Test
    fun fetchUserHoldings_when_empty_should_set_isDataAvailable_false() = runTest {
        whenever(useCase.getHoldingsRemote()).thenReturn(emptyList())
        viewModel.fetchUserHoldings()
        assertFalse(viewModel.isDataAvailable.value)
        assertTrue(viewModel.userHoldings.value.isEmpty())
    }

    @Test
    fun onCleared_should_stop_networkObserver() {
        viewModel.onCleared()
        verify(networkObserver).stopObserving()
    }
}