package com.kartik.task.stockdemo.presentation.model

data class PortfolioSummary(
    var currentValue: Double = 0.0,
    var totalInvestment: Double = 0.0,
    var totalPNL: Double = 0.0,
    var totalPNLPer: Double = 0.0,
    var todayPNL: Double = 0.0
)
