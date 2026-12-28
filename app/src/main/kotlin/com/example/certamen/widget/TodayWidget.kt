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
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.certamen.CertamenApp
import com.example.certamen.MainActivity
import com.example.certamen.data.WidgetSnapshot
import com.example.certamen.data.WidgetStyle
import com.example.certamen.hackatime.domain.formatDuration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class TodayWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val container = (context.applicationContext as CertamenApp).container

        val (snapshot, style, selected) =
            withContext(Dispatchers.IO) {
                Triple(
                    container.localStore.widgetSnapshot.first(),
                    container.localStore.widgetStyle.first(),
                    container.localStore.selectedProjects.first(),
                )
            }

        provideContent { TodayContent(snapshot, style, selected) }
    }
}

@Composable
private fun TodayContent(
    snapshot: WidgetSnapshot?,
    style: WidgetStyle,
    selected: List<String>,
) {
    val palette = paletteFor(style)

    val rootModifier =
        GlanceModifier.fillMaxSize()
            .appWidgetBackground()
            .background(Color(palette.card))
            .cornerRadius(palette.cardCorner)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>())

    if (snapshot == null || snapshot.updatedAtEpochMillis == 0L) {
        Column(
            modifier = rootModifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Open certamen",
                style =
                    TextStyle(
                        color = ColorProvider(Color(palette.text)),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = "Set up Hackatime",
                style =
                    TextStyle(
                        color = ColorProvider(Color(palette.muted)),
                        fontSize = 12.sp,
                    ),
            )
        }
        return
    }

    val projectSeconds =
        if (selected.isEmpty()) {
            snapshot.todayTotalSeconds
        } else {
            snapshot.todayProjects.filter { it.name in selected }.sumOf { it.seconds }
        }

    val topLabel =
        if (selected.isEmpty()) {
            "TODAY · ALL PROJECTS"
        } else {
            "TODAY · " + selected.joinToString(" + ")
        }

    val subLine =
        if (selected.isEmpty()) {
            val time =
                DateTimeFormatter.ofPattern("HH:mm")
                    .withZone(ZoneId.systemDefault())
                    .format(Instant.ofEpochMilli(snapshot.updatedAtEpochMillis))
            "Updated $time"
        } else {
            "All today ${formatDuration(snapshot.todayTotalSeconds)}"
        }

    Column(modifier = rootModifier) {
        Text(
            text = topLabel,
            maxLines = 1,
            style =
                TextStyle(
                    color = ColorProvider(Color(palette.muted)),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                ),
        )
        Spacer(GlanceModifier.height(6.dp))
        Text(
            text = formatDuration(projectSeconds),
            maxLines = 1,
            style =
                TextStyle(
                    color = ColorProvider(Color(palette.text)),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                ),
        )
        Spacer(GlanceModifier.height(2.dp))
        Text(
            text = subLine,
            maxLines = 1,
            style =
                TextStyle(
                    color = ColorProvider(Color(palette.muted)),
                    fontSize = 12.sp,
                ),
        )
    }
}
