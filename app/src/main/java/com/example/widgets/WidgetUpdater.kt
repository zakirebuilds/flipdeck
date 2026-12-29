package com.example.widgets

import android.content.Context
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Refreshes both Flipdeck home screen widgets whenever app data changes.
 */
object WidgetUpdater {
    fun requestUpdate(context: Context) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                DueStreakWidget().updateAll(appContext)
                RandomCardWidget().updateAll(appContext)
            } catch (_: Exception) {
                // Safe no-op if widgets are not supported or none are placed
            }
        }
    }
}
