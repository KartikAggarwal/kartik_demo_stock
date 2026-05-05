package com.kartik.task.stockdemo.domain.repo

import com.kartik.task.stockdemo.data.database.UserHoldingEntity

interface HoldingRepository {
    suspend fun getHoldingsApi()
    suspend fun getLocalHoldings(): List<UserHoldingEntity>

}