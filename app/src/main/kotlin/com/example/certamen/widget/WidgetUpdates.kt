package com.example.certamen.widget

import android.content.Context

suspend fun updateAllWidgets(context: Context) {
    // runCatching because if one widget fails, the others should still run
    runCatching {
        TodayWidget().updateAll(context)
    }
}
