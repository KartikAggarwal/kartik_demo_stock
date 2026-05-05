package com.kartik.task.stockdemo.presentation

import com.kartik.task.stockdemo.domain.model.UserHoldingModel
import com.kartik.task.stockdemo.presentation.model.PortfolioSummary

sealed interface HoldingUIState {
    data object Loading : HoldingUIState
    data class Success(
        val holdings: List<UserHoldingModel>,
        val summary: PortfolioSummary,
        val totalPnL: String,
        val isSummaryExpanded: Boolean = false
    ) : HoldingUIState

    data object Empty : HoldingUIState
    data class Error(val message: String) : HoldingUIState
}