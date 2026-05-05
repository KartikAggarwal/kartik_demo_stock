package com.kartik.task.stockdemo.data.repository

import com.kartik.task.stockdemo.data.api.HoldingApiService
import com.kartik.task.stockdemo.data.database.UserHoldingDao
import com.kartik.task.stockdemo.data.database.UserHoldingEntity
import com.kartik.task.stockdemo.data.datasource.LocalDataSource
import com.kartik.task.stockdemo.data.datasource.RemoteDataSource
import com.kartik.task.stockdemo.domain.repo.HoldingRepository
import javax.inject.Inject

class HoldingRepoImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource
) : HoldingRepository {
    override suspend fun getHoldingsApi() {
        val apiResponse = remoteDataSource.getHoldings()
        val localCacheResponse = localDataSource.getAllUserHolding()

        if (localCacheResponse.isNotEmpty()) {
            val apiHoldingsSet = apiResponse.data.userHolding.map { it.symbol }.toSet()
            val localHoldingsSet = localCacheResponse.map { it.symbol }.toSet()

            val toInsert = apiResponse.data.userHolding.filter { it.symbol !in localHoldingsSet }
                .map { UserHoldingEntity(it.symbol, it.quantity, it.ltp, it.avgPrice, it.close) }
            localDataSource.insertHolding(toInsert)

            val toDelete = localCacheResponse.filter { it.symbol !in apiHoldingsSet }
            localDataSource.deleteHoldings(toDelete)
        } else {
            val entities = apiResponse.data.userHolding.map {
                UserHoldingEntity(it.symbol, it.quantity, it.ltp, it.avgPrice, it.close)
            }
            localDataSource.insertHolding(entities)
        }
    }

    override suspend fun getLocalHoldings(): List<UserHoldingEntity> =
        localDataSource.getAllUserHolding()
}