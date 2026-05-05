package com.kartik.task.stockdemo.data.datasource

import com.kartik.task.stockdemo.data.api.HoldingApiService
import com.kartik.task.stockdemo.data.api.HoldingsResponse
import com.kartik.task.stockdemo.data.database.UserHoldingEntity
import javax.inject.Inject

class RemoteDataSource @Inject constructor(private val apiService: HoldingApiService) {
    suspend fun getHoldings(): HoldingsResponse {
        return apiService.getHoldings()
    }
}