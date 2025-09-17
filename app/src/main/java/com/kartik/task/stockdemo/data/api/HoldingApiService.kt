package com.kartik.task.stockdemo.data.api

import retrofit2.http.GET

interface HoldingApiService {
    @GET("/")
    suspend fun getHoldings(): HoldingsResponse
}