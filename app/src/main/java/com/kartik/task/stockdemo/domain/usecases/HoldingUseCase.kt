package com.kartik.task.stockdemo.domain.usecases

import com.kartik.task.stockdemo.data.database.UserHoldingEntity
import com.kartik.task.stockdemo.data.repository.HoldingRepoImpl
import com.kartik.task.stockdemo.domain.model.UserHoldingModel
import com.kartik.task.stockdemo.domain.repo.HoldingRepository
import javax.inject.Inject

class HoldingUseCase @Inject constructor(
    private val repository: HoldingRepository
) {
    suspend fun getHoldingsRemote(): List<UserHoldingModel> {
        repository.getHoldingsApi()
        return repository.getLocalHoldings().toDomainModels()
    }

    suspend fun getLocalHoldings(): List<UserHoldingModel> =
        repository.getLocalHoldings().toDomainModels()

    private fun UserHoldingEntity.toDomainModel(): UserHoldingModel {
        return UserHoldingModel(
            symbol = symbol,
            quantity = quantity,
            ltp = ltp,
            avgPrice = avgPrice,
            close = close
        )
    }

    private fun List<UserHoldingEntity>.toDomainModels(): List<UserHoldingModel> =
        map { it.toDomainModel() }
}

