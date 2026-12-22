package com.widjet.app.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.data.weather.RefreshResult
import com.widjet.app.data.weather.WeatherRepository
import java.util.concurrent.TimeUnit

/**
 * Rafraîchissement d'arrière-plan sobre : une tentative par heure au maximum, réseau requis,
 * cache de 30 minutes et temporisation si la batterie est faible.
 */
class WeatherRefreshWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = WidgetPreferences(applicationContext)
        val repository = WeatherRepository(applicationContext, prefs)
        return when (repository.refresh(force = false)) {
            is RefreshResult.Success, RefreshResult.Skipped -> Result.success()
            is RefreshResult.Failure -> if (runAttemptCount < 3) Result.retry() else Result.success()
        }
    }
}

object RefreshScheduler {
    private const val UNIQUE_WORK_NAME = "widjet_weather_periodic_refresh"

    fun schedule(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<WeatherRefreshWorker>(
            repeatInterval = 60,
            repeatIntervalTimeUnit = TimeUnit.MINUTES,
            flexTimeInterval = 15,
            flexTimeIntervalUnit = TimeUnit.MINUTES,
        )
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag("widjet_weather")
            .build()
        runCatching {
            WorkManager.getInstance(context.applicationContext)
                .enqueueUniquePeriodicWork(UNIQUE_WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
        }
    }
}
