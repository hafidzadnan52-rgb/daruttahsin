package com.example.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class BackgroundSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        if (!BackgroundServicePreferences.isServiceEnabled(applicationContext)) {
            return Result.success()
        }
        return runCatching {
            BackgroundServiceController.runDataProcessingCycle(applicationContext)
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }
}
