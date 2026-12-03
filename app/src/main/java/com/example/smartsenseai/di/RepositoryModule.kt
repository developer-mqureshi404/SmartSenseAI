package com.example.smartsenseai.di

import com.example.smartsenseai.data.repository.AiRepositoryImpl
import com.example.smartsenseai.data.repository.AlertRepositoryImpl
import com.example.smartsenseai.data.repository.AnalyticsRepositoryImpl
import com.example.smartsenseai.data.repository.HistoryRepositoryImpl
import com.example.smartsenseai.data.repository.NotificationRepositoryImpl
import com.example.smartsenseai.data.repository.SensorRepositoryImpl
import com.example.smartsenseai.domain.repository.AiRepository
import com.example.smartsenseai.domain.repository.AlertRepository
import com.example.smartsenseai.domain.repository.AnalyticsRepository
import com.example.smartsenseai.domain.repository.HistoryRepository
import com.example.smartsenseai.domain.repository.NotificationRepository
import com.example.smartsenseai.domain.repository.SensorRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindSensorRepository(impl: SensorRepositoryImpl): SensorRepository

    @Binds @Singleton
    abstract fun bindAlertRepository(impl: AlertRepositoryImpl): AlertRepository

    @Binds @Singleton
    abstract fun bindAiRepository(impl: AiRepositoryImpl): AiRepository

    @Binds @Singleton
    abstract fun bindAnalyticsRepository(impl: AnalyticsRepositoryImpl): AnalyticsRepository

    @Binds @Singleton
    abstract fun bindHistoryRepository(impl: HistoryRepositoryImpl): HistoryRepository

    @Binds @Singleton
    abstract fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository
}
