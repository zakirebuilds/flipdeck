package com.example.reminders

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppDatabase
import com.example.data.FlashcardRepository
import com.example.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Fires the daily study reminder notification and schedules the next day's alarm.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = SettingsRepository(appContext).getSettingsOnce()
                if (!settings.remindersEnabled) return@launch

                // Schedule tomorrow's reminder right away
                ReminderScheduler.scheduleDaily(
                    context = appContext,
                    hour = settings.reminderHour,
                    minute = settings.reminderMinute
                )

                // Check notification runtime permission on Android 13+
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        appContext,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) return@launch
                }

                ReminderScheduler.ensureChannel(appContext)
                val repository = FlashcardRepository(AppDatabase.getInstance(appContext))
                val dueCount = repository.countDueCardsOnce()

                val bodyText = if (dueCount > 0) {
                    appContext.getString(R.string.reminder_notif_body_due, dueCount)
                } else {
                    appContext.getString(R.string.reminder_notif_body_empty)
                }

                val openIntent = Intent(appContext, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val contentIntent = PendingIntent.getActivity(
                    appContext,
                    0,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notification = NotificationCompat.Builder(appContext, ReminderScheduler.CHANNEL_ID)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(appContext.getString(R.string.reminder_notif_title))
                    .setContentText(bodyText)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
                    .setAutoCancel(true)
                    .setContentIntent(contentIntent)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .build()

                val manager = appContext.getSystemService(NotificationManager::class.java)
                manager?.notify(ReminderScheduler.NOTIFICATION_ID, notification)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
