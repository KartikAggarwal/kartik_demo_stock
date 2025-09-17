package com.kartik.task.stockdemo.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [UserHoldingEntity::class], version = 1)
abstract class AppDatabase: RoomDatabase() {
    abstract fun userHoldingDao(): UserHoldingDao
}