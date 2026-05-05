package com.kartik.task.stockdemo.di

import android.content.Context
import androidx.room.Room
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.kartik.task.stockdemo.data.api.HoldingApiService
import com.kartik.task.stockdemo.data.database.AppDatabase
import com.kartik.task.stockdemo.data.database.UserHoldingDao
import com.kartik.task.stockdemo.data.datasource.LocalDataSource
import com.kartik.task.stockdemo.data.repository.HoldingRepoImpl
import com.kartik.task.stockdemo.domain.repo.HoldingRepository
import com.kartik.task.stockdemo.domain.usecases.HoldingUseCase
import com.kartik.task.stockdemo.presentation.network.NetworkConnectivityObserver
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun provideOkHttp(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, moshi: Moshi): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://35dee773a9ec441e9f38d5fc249406ce.api.mockbin.io/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

    @Provides
    fun provideHoldingApi(retrofit: Retrofit): HoldingApiService =
        retrofit.create(HoldingApiService::class.java)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "holdingDB")
            .fallbackToDestructiveMigration(false)
            .build()

    @Provides
    fun provideCurrencyDao(db: AppDatabase): UserHoldingDao =
        db.userHoldingDao()

    @Provides
    @Singleton
    fun provideNetworkConnectivityObserver(
        @ApplicationContext context: Context
    ): NetworkConnectivityObserver {
        return NetworkConnectivityObserver(context)
    }
}


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindHoldingRepository(
        impl: HoldingRepoImpl
    ): HoldingRepository
}
