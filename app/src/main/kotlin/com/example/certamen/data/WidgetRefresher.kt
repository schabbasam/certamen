package com.example.certamen.data

import android.content.Context
import com.example.certamen.widget.updateAllWidgets
import kotlinx.coroutines.sync.Mutex

class WidgetRefresher(
    private val context: Context,
    private val repository: CertamenRepository,
    private val localStore: LocalStore,
    private val apiKeyStore: ApiKeyStore,
) {
    private val mutex = Mutex()

    suspend fun refreshWidgets() {
        updateAllWidgets(context)
    }

    suspend fun refreshNow(): WidgetRefreshOutcome = mutex.withLock {
        if (apiKeyStore.read() == null) {
            return WidgetRefreshOutcome.NoKey
        }
    }
}
