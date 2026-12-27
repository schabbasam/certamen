package com.example.certamen.data

import android.content.Context
import com.example.certamen.widget.updateAllWidgets
import java.time.LocalDate
import java.time.ZoneId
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
            localStore.clearWidgetSnapshot()
            refreshWidgets()
            return WidgetRefreshOutcome.NoKey
        }

        val profile =
            localStore.profile.first()
                ?: return WidgetRefreshOutcome.Failure("Your profile is not saved yet.")

        // parse time zone, fallback is system default
        val zone = runCatching {
            ZoneId.of(profile.timezone)
        }
            .getOrDefault(ZoneId.systemDefault())

        val today = LocalDate.now(zone)

        val weekStart = today.minusDays(today.dayOfWeek.value % 7L)
        val start = weekStart.minusWeeks(7)
    }
}
