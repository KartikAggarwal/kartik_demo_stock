package com.kartik.task.stockdemo.presentation.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kartik.task.stockdemo.domain.model.UserHoldingModel
import com.kartik.task.stockdemo.domain.usecases.HoldingUseCase
import com.kartik.task.stockdemo.presentation.model.PortfolioSummary
import com.kartik.task.stockdemo.presentation.network.NetworkConnectivityObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class HoldingViewModel @Inject constructor(
    private val useCase: HoldingUseCase,
    private val networkObserver: NetworkConnectivityObserver
) : ViewModel() {

    private val _userHoldings = MutableStateFlow<List<UserHoldingModel>>(emptyList())
    val userHoldings: StateFlow<List<UserHoldingModel>> = _userHoldings

    private val _isSummaryExpanded = mutableStateOf(false)
    val isSummaryExpanded: Boolean get() = _isSummaryExpanded.value

    private val _totalPnL = mutableStateOf("₹ 0.0 (0.0%)")
    val totalPnL: String get() = _totalPnL.value

    val summary: PortfolioSummary = PortfolioSummary()

    val isNetworkConnected: StateFlow<Boolean> = networkObserver.isConnected

    private val _isDataAvailable = MutableStateFlow(false)
    val isDataAvailable: StateFlow<Boolean> = _isDataAvailable

    init {
        networkObserver.startObserving()
    }

    fun toggleSummary() {
        _isSummaryExpanded.value = !_isSummaryExpanded.value
    }

    fun fetchUserHoldings() {
        viewModelScope.launch {
            val list = if (isNetworkConnected.value)
                useCase.getHoldingsRemote()
            else
                useCase.getLocalHoldings()

            if (list.isEmpty())
                _isDataAvailable.value = false
            else {
                _isDataAvailable.value = true

                val currentValue = list.sumOf { it.ltp * it.quantity.toInt() }
                val totalInvestment = list.sumOf { it.avgPrice * it.quantity.toInt() }
                val totalPNL = currentValue - totalInvestment
                val todayPNL = list.sumOf { (it.close - it.ltp) * it.quantity.toInt() }

                summary.currentValue = currentValue
                summary.totalInvestment = totalInvestment
                summary.totalPNL = totalPNL
                summary.todayPNL = todayPNL
                summary.totalPNLPer = (totalPNL / totalInvestment) * 100

                _totalPnL.value =
                    "₹ ${"%.2f".format(summary.totalPNL)} (${"%.2f".format(summary.totalPNLPer)}%)"
                _userHoldings.value = list
            }
        }
    }

    public override fun onCleared() {
        super.onCleared()
        networkObserver.stopObserving()
    }
}