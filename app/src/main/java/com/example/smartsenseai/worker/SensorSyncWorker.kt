package com.example.smartsenseai.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.smartsenseai.domain.repository.SensorRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Background worker that periodically syncs sensor data.
 * Scheduled via WorkManager with a periodic request.
 */
@HiltWorker
class SensorSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val sensorRepository: SensorRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            sensorRepository.syncSensors()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "SensorSyncWorker"
    }
}
