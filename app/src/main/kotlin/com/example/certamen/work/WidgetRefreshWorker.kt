package com.example.certamen.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.certamen.CertamenApp
import com.example.certamen.data.WidgetRefreshOutcome

class WidgetRefreshWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as CertamenApp).container

        return when (container.widgetRefresher.refreshNow()) {
            is WidgetRefreshOutcome.Failure -> Result.retry()
            is WidgetRefreshOutcome.NoKey -> Result.success()
            is WidgetRefreshOutcome.Refreshed -> Result.success()
        }
    }
}
