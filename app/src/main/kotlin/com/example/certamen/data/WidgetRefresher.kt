package com.example.certamen.data

import android.content.Context
import com.example.certamen.hackatime.domain.api.HackatimeResult
import com.example.certamen.hackatime.domain.model.LeaderboardPeriod
import com.example.certamen.hackatime.domain.model.fillDays
import com.example.certamen.hackatime.domain.model.projectTotals
import com.example.certamen.widget.updateAllWidgets
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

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

        val previous = localStore.widgetSnapshot.first()

        // parse time zone, fallback is system default
        val zone = runCatching {
            ZoneId.of(profile.timezone)
        }
            .getOrDefault(ZoneId.systemDefault())

        val today = LocalDate.now(zone)

        // week starts at monday
        val weekStart = today.minusDays((today.dayOfWeek.value - 1).toLong())
        // go back 7 weeks (widget will show 8 weeks)
        val gridStart = weekStart.minusWeeks(7)

        val filled =
            when (val summaries = repository.summaries(gridStart, today)) {
                is HackatimeResult.Success -> fillDays(summaries.value, gridStart, today)
                is HackatimeResult.Failure ->
                    return WidgetRefreshOutcome.Failure(summaries.error.toBackgroundMessage())
            }

        // top 10 project names across the entire 8 weeks
        val knownProjects = projectTotals(filled).take(10).map { it.name }

        // freshly fetched data
        val todayTotalResult = repository.todayTotal()
        val leaderboardResult = repository.leaderboard(LeaderboardPeriod.Daily, force = true)

        // only the days from monday to today (this week)
        val weekDays = filled.filter { !it.date.isBefore(weekStart) }
        // project totals for current week
        val weekProjects =
            projectTotals(weekDays).map {
                WidgetProject(
                    name = it.name,
                    seconds = it.seconds,
                )
            }

        // locate today's entry in filled if present
        val todayDay = filled.firstOrNull { it.date == today }

        // per project data for today only
        val todayProjects =
            todayDay?.projects.orEmpty().map {
                WidgetProject(
                    name = it.name,
                    seconds = it.seconds,
                )
            }

        val todayTotal =
            when (todayTotalResult) {
                is HackatimeResult.Success -> todayTotalResult.value
                is HackatimeResult.Failure -> todayDay?.totalSeconds ?: 0
            }

        // replace any existing entry of today with todayTotal
        val finalDays =
            filled
                .filterNot { it.date == today }
                .map {
                    WidgetDay(
                        date = it.date.toString(),
                        totalSeconds = it.totalSeconds,
                    )
                }
                .plus(
                    WidgetDay(
                        date = today.toString(),
                        totalSeconds = todayTotal,
                    ),
                )
                .sortedBy { it.date }

        // note: A to B = Pair(A, B)
        val (rank, boardDate) =
            when (leaderboardResult) {
                is HackatimeResult.Success -> {
                    val board = leaderboardResult.value
                    val entry = board.entries.firstOrNull { it.user.id.toString() == profile.id }
                    entry?.rank to board.startDate.toString()
                }
                is HackatimeResult.Failure -> previous?.rank to previous?.boardDate
            }

        // keep saved friends' names and avatars up to date
        when (leaderboardResult) {
            is HackatimeResult.Success ->
                localStore.syncFriendsFromBoard(leaderboardResult.value.entries)
            is HackatimeResult.Failure -> Unit
        }

        val snapshot =
            WidgetSnapshot(
                updatedAtEpochMillis = System.currentTimeMillis(),
                endDate = today.toString(),
                days = finalDays,
                rank = rank,
                boardDate = boardDate,
                todayTotalSeconds = todayTotal,
                todayProjects = todayProjects,
                knownProjects = knownProjects,
                weekProjects = weekProjects,
            )

        localStore.saveWidgetSnapshot(snapshot)
        refreshWidgets()

        WidgetRefreshOutcome.Refreshed(finalDays.size, rank)
    }
}
