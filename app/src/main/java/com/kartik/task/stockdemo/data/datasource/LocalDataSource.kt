package com.kartik.task.stockdemo.data.datasource

import androidx.room.Insert
import com.kartik.task.stockdemo.data.database.UserHoldingDao
import com.kartik.task.stockdemo.data.database.UserHoldingEntity
import javax.inject.Inject

class LocalDataSource @Inject constructor(private val dao: UserHoldingDao) {

    suspend fun insertHolding(rates: List<UserHoldingEntity>) {
        dao.insertHolding(rates)
    }

    suspend fun deleteHoldings(rates: List<UserHoldingEntity>) {
        dao.deleteHoldings(rates)
    }

    suspend fun getAllUserHolding(): List<UserHoldingEntity> = dao.getAllUserHolding()
}