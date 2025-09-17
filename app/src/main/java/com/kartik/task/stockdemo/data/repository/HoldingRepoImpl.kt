package com.kartik.task.stockdemo.data.repository

import com.kartik.task.stockdemo.data.api.HoldingApiService
import com.kartik.task.stockdemo.data.database.UserHoldingDao
import com.kartik.task.stockdemo.data.database.UserHoldingEntity
import javax.inject.Inject

class HoldingRepoImpl @Inject constructor(
    private val apiService: HoldingApiService,
    private val dao: UserHoldingDao
) {
    suspend fun getHoldingsApi(){
        val apiResponse = apiService.getHoldings()
        val localCacheResponse = dao.getAllUserHolding()

        if (localCacheResponse.isNotEmpty()) {
            val apiHoldingsSet = apiResponse.data.userHolding.map { it.symbol }.toSet()
            val toDelete = localCacheResponse.filter { it.symbol !in apiHoldingsSet }
            dao.deleteHoldings(toDelete)
        }

        val entities = apiResponse.data.userHolding.map {
            UserHoldingEntity(it.symbol, it.quantity, it.ltp, it.avgPrice, it.close)
        }
        dao.insertAll(entities)
    }

    suspend fun getLocalHoldings(): List<UserHoldingEntity> = dao.getAllUserHolding()
}