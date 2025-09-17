package com.kartik.task.stockdemo.data.api

import com.squareup.moshi.Json

data class HoldingsResponse(@Json(name = "data") val data: HoldingList)

data class HoldingList(@Json(name = "userHolding") val userHolding: List<UserHolding>)

data class UserHolding(
    @Json(name = "symbol") val symbol: String,
    @Json(name = "quantity") val quantity: String,
    @Json(name = "ltp") val ltp: Double,
    @Json(name = "avgPrice") val avgPrice: Double,
    @Json(name = "close") val close: Double
)
