package com.kartik.task.stockdemo.domain.model

data class UserHoldingModel(
    val symbol: String,
    val quantity: String,
    val ltp: Double,
    val avgPrice: Double,
    val close: Double
)