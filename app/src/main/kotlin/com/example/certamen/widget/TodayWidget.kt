package com.example.certamen.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.certamen.CertamenApp
import com.example.certamen.MainActivity
import com.example.certamen.data.WidgetSnapshot
import com.example.certamen.data.WidgetStyle
import com.example.certamen.hackatime.domain.formatDuration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class TodayWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val container = (context.applicationContext as CertamenApp).container

        val inputs =
            withContext(Dispatchers.IO) {
                val profile = container.localStore.profile.first()
                WidgetInputs(
                    snapshot = container.localStore.widgetSnapshot.first(),
                    style = container.localStore.widgetStyle.first(),
                    selected = container.localStore.selectedProjects.first(),
                    timezone =
                        profile?.timezone?.let { name ->
                            runCatching { ZoneId.of(name) }.getOrNull()
                        } ?: ZoneId.systemDefault(),
                )
            }

        provideContent { TodayContent(inputs) }
    }
}

private data class WidgetInputs(
    val snapshot: WidgetSnapshot?,
    val style: WidgetStyle,
    val selected: List<String>,
    val timezone: ZoneId,
)

@Composable
private fun TodayContent(inputs: WidgetInputs) {
    val palette = paletteFor(inputs.style)

    val rootModifier =
        GlanceModifier.fillMaxSize()
            .appWidgetBackground()
            .background(Color(palette.card))
            .cornerRadius(palette.cardCorner)
            .padding(12.dp)
            .clickable(actionStartActivity<MainActivity>())

    val snapshot = inputs.snapshot

    if (snapshot == null || snapshot.updatedAtEpochMillis == 0L) {
        Column(
            modifier = rootModifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Open app",
                maxLines = 1,
                modifier = GlanceModifier.fillMaxWidth(),
                style =
                    TextStyle(
                        color = ColorProvider(Color(palette.text)),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    ),
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = "Set up Hackatime",
                maxLines = 1,
                modifier = GlanceModifier.fillMaxWidth(),
                style =
                    TextStyle(
                        color = ColorProvider(Color(palette.muted)),
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                    ),
            )
        }
        return
    }

    val seconds = calendarWeekSeconds(snapshot, inputs.selected, inputs.timezone)
    val timeText = formatDuration(seconds)
    val timeSize =
        when {
            timeText.length <= 4 -> 34.sp
            timeText.length == 5 -> 30.sp
            timeText.length == 6 -> 27.sp
            timeText.length == 7 -> 25.sp
            else -> 22.sp
        }
    val updatedTime =
        DateTimeFormatter.ofPattern("HH:mm")
            .withZone(ZoneId.systemDefault())
            .format(Instant.ofEpochMilli(snapshot.updatedAtEpochMillis))
    val topLabel = if (inputs.style == WidgetStyle.Nothing) "THIS WEEK" else "This week"

    Column(
        modifier = rootModifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = topLabel,
            maxLines = 1,
            modifier = GlanceModifier.fillMaxWidth(),
            style =
                TextStyle(
                    color = ColorProvider(Color(palette.muted)),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                ),
        )
        Spacer(GlanceModifier.height(4.dp))
        Text(
            text = timeText,
            maxLines = 1,
            modifier = GlanceModifier.fillMaxWidth(),
            style =
                TextStyle(
                    color = ColorProvider(Color(palette.text)),
                    fontSize = timeSize,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                ),
        )
        Spacer(GlanceModifier.height(4.dp))
        Text(
            text = "${scopeLabel(inputs.selected)} · $updatedTime",
            maxLines = 1,
            modifier = GlanceModifier.fillMaxWidth(),
            style =
                TextStyle(
                    color = ColorProvider(Color(palette.muted)),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                ),
        )
    }
}

// Total for the current calendar week (Monday to today).
// weekProjects in the snapshot already holds Monday-to-today project totals.
// If the snapshot is from an earlier week, the new week starts at zero.
private fun calendarWeekSeconds(
    snapshot: WidgetSnapshot,
    selected: List<String>,
    timezone: ZoneId,
): Long {
    val snapshotDate = runCatching { LocalDate.parse(snapshot.endDate) }.getOrNull() ?: return 0L
    val today = LocalDate.now(timezone)

    if (mondayOf(snapshotDate) != mondayOf(today)) {
        return 0L
    }

    if (selected.isEmpty()) {
        return snapshot.weekProjects.sumOf { it.seconds }
    }
    return snapshot.weekProjects.filter { it.name in selected }.sumOf { it.seconds }
}

private fun mondayOf(date: LocalDate): LocalDate =
    date.minusDays((date.dayOfWeek.value - 1).toLong())

private fun scopeLabel(selected: List<String>): String =
    when {
        selected.isEmpty() -> "all projects"
        selected.size == 1 && selected[0].length <= 12 -> selected[0]
        selected.size == 1 -> "1 project"
        else -> "${selected.size} projects"
    }
