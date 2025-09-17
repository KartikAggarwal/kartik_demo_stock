package com.kartik.task.stockdemo.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_holdings")
data class UserHoldingEntity(
    @PrimaryKey val symbol: String,
    val quantity: String,
    val ltp: Double,
    val avgPrice: Double,
    val close: Double
)