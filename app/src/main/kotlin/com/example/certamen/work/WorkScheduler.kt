package com.example.certamen.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestKt.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class WorkScheduler(context: Context) {

    private val appContext = context.applicationContext

    fun scheduleWidgetRefresh() {

        // tells the work manager to only run this if phone has internet
        val constraints =
            Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

        val request =
            PeriodicWorkRequestBuilder<WidgetRefreshWorker>(
                    WIDGET_REFRESH_INTERVAL_MINUTES,
                    TimeUnit.MINUTES,
                )
                .setConstraints(constraints)
                .build()

        // one unique name so opening the app multiple times doesn't launch multiple instances
        // if a job with this name is already running, leave it be
        WorkManager.getInstance(appContext)
            .enqueueUniquePeriodicWork(
                WIDGET_REFRESH_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
    }

    fun cancelWidgetRefresh() {
        WorkManager.getInstance(appContext).cancelUniqueWork(WIDGET_REFRESH_WORK_NAME)
    }

    // one source of truth
    companion object {
        // long because WorkManager requests a long
        private const val WIDGET_REFRESH_INTERVAL_MINUTES = 30L
        private const val WIDGET_REFRESH_WORK_NAME = "certamen-widget-refresh"
    }
}
