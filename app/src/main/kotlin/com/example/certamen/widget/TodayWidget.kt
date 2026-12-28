package com.example.certamen.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.certamen.CertamenApp
import com.example.certamen.MainActivity
import com.example.certamen.data.WidgetSnapshot
import com.example.certamen.data.WidgetStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class TodayWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val container = (context.applicationContext as CertamenApp).container

        // the triple has no special meaning, just wanted to do it in one withContext
        val (snapshot, style, selection) =
            withContext(Dispatchers.IO) {
                Triple(
                    container.localStore.widgetSnapshot.first(),
                    container.localStore.widgetStyle.first(),
                    container.localStore.selectedProjects.first(),
                )
            }

        provideContext { TodayContent(snapshot, style, selection) }
    }
}

@androidx.glance.GlanceComposable
fun TodayContent(
    snapshot: WidgetSnapshot?,
    style: WidgetStyle,
    selection: List<String>,
) {
    val palette = paletteFor(style)

    // this modifier will be used multiple times, thats why it is in a variable
    val rootModifier =
        GlanceModifier.fillMaxSize()
            .appWidgetBackground()
            .background(Color(palette.card))
            .cornerRadius(palette.cardCorner)
            .padding(Dimens.m)
            .clickable(actionStartActivity<MainActivity>())

    if (snapshot == null || snapshot.updatedAtEpochMillis == 0L) {
        Column(
            modifier = rootModifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "open certamen",
                style =
                    TextStyle(
                        color = ColorProvider(Color(palette.text)),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                "set up Hackatime",
                style =
                    TextStyle(
                        color = ColorProvider(Color(palette.muted)),
                        fontSize = 12.sp,
                    ),
            )
        }

        // if it isn't set up yet, skip the entire rest of the file
        return
    }
}
