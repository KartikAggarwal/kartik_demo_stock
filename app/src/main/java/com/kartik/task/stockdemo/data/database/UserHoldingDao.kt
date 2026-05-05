package com.kartik.task.stockdemo.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserHoldingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHolding(rates: List<UserHoldingEntity>)

    @Delete
    suspend fun deleteHoldings(rates: List<UserHoldingEntity>)

    @Query("SELECT * FROM user_holdings")
    suspend fun getAllUserHolding(): List<UserHoldingEntity>
}