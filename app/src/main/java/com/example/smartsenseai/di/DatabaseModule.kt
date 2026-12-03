package com.example.smartsenseai.di

import android.content.Context
import androidx.room.Room
import com.example.smartsenseai.data.local.dao.AlertDao
import com.example.smartsenseai.data.local.dao.SensorDao
import com.example.smartsenseai.data.local.dao.SensorHistoryDao
import com.example.smartsenseai.data.local.database.AppDatabase
import com.example.smartsenseai.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            Constants.DATABASE_NAME
        )
        .fallbackToDestructiveMigration()
        .build()

    @Provides @Singleton
    fun provideSensorDao(db: AppDatabase): SensorDao = db.sensorDao()

    @Provides @Singleton
    fun provideAlertDao(db: AppDatabase): AlertDao = db.alertDao()

    @Provides @Singleton
    fun provideSensorHistoryDao(db: AppDatabase): SensorHistoryDao = db.sensorHistoryDao()
}