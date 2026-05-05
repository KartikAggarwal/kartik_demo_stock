package com.kartik.task.stockdemo.presentation.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kartik.task.stockdemo.domain.model.UserHoldingModel
import com.kartik.task.stockdemo.domain.usecases.HoldingUseCase
import com.kartik.task.stockdemo.presentation.HoldingUIState
import com.kartik.task.stockdemo.presentation.model.PortfolioSummary
import com.kartik.task.stockdemo.presentation.network.NetworkConnectivityObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject


@HiltViewModel
class HoldingViewModel @Inject constructor(
    private val useCase: HoldingUseCase,
    private val networkObserver: NetworkConnectivityObserver
) : ViewModel() {
    private val _userHoldings = MutableStateFlow<HoldingUIState>(HoldingUIState.Loading)
    val userHoldings: StateFlow<HoldingUIState> = _userHoldings
    val isNetworkConnected: StateFlow<Boolean> = networkObserver.isConnected

    init {
        networkObserver.startObserving()
    }

    fun toggleSummary() {
        val currentState = _userHoldings.value
        if (currentState is HoldingUIState.Success) {
            _userHoldings.value = currentState.copy(
                isSummaryExpanded = !currentState.isSummaryExpanded
            )
        }
    }

    fun fetchUserHoldings() {
        viewModelScope.launch {
            _userHoldings.value = HoldingUIState.Loading
            try {
                val list = withContext(Dispatchers.IO) {
                    if (isNetworkConnected.value)
                        useCase.getHoldingsRemote()
                    else
                        useCase.getLocalHoldings()
                }

                if (list.isEmpty()) {
                    _userHoldings.value = HoldingUIState.Empty
                    return@launch
                }

                val summary: PortfolioSummary = withContext(Dispatchers.Default) {
                    val currentValue = list.sumOf { it.ltp * it.quantity.toInt() }
                    val totalInvestment = list.sumOf { it.avgPrice * it.quantity.toInt() }
                    val totalPNL = currentValue - totalInvestment
                    val todayPNL = list.sumOf { (it.close - it.ltp) * it.quantity.toInt() }

                    PortfolioSummary(
                        currentValue = currentValue,
                        totalInvestment = totalInvestment,
                        totalPNL = totalPNL,
                        todayPNL = todayPNL,
                        totalPNLPer = if (totalInvestment == 0.0) {
                            0.0
                        } else {
                            (totalPNL / totalInvestment) * 100
                        }
                    )
                }

                val totalPnl =
                    "₹ ${"%.2f".format(summary.totalPNL)} (${"%.2f".format(summary.totalPNLPer)}%)"

                val previousExpanded =
                    (_userHoldings.value as? HoldingUIState.Success)?.isSummaryExpanded ?: false

                _userHoldings.value = HoldingUIState.Success(
                    holdings = list,
                    summary = summary,
                    totalPnL = totalPnl,
                    isSummaryExpanded = previousExpanded
                )
            } catch (e: Exception) {
                _userHoldings.value = HoldingUIState.Error(
                    message = e.message ?: "Something went wrong"
                )
            }
        }
    }

    public override fun onCleared() {
        super.onCleared()
        networkObserver.stopObserving()
    }
}