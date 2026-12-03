package com.example.smartsenseai

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.smartsenseai.data.remote.fake.FakeAlertSeeder
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class SmartSenseApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var fakeAlertSeeder: FakeAlertSeeder

    override fun onCreate() {
        super.onCreate()
        // Seed demo alerts when no real MQTT sensors are connected
        fakeAlertSeeder.seedIfNeeded()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
