package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.audio.SerenitySoundEngine
import com.example.data.NavayePreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DailyDateBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = NavayePreferencesRepository(context.applicationContext)
                val settings = repo.settingsFlow.first()
                DailyDateNotificationManager.showOrUpdateDailyDateNotification(
                    context.applicationContext,
                    settings
                )
                DailyDateNotificationManager.scheduleDailyRefreshAndAdhans(
                    context.applicationContext,
                    settings
                )

                if (intent.action == DailyDateNotificationManager.ACTION_TRIGGER_ADHAN) {
                    val title = intent.getStringExtra(DailyDateNotificationManager.EXTRA_PRAYER_TITLE)
                        ?: "اذان"
                    val time = intent.getStringExtra(DailyDateNotificationManager.EXTRA_PRAYER_TIME)
                        ?: ""
                    val city = intent.getStringExtra(DailyDateNotificationManager.EXTRA_CITY_NAME)
                        ?: "تهران"
                    DailyDateNotificationManager.showAdhanNotification(
                        context.applicationContext,
                        title,
                        time,
                        city
                    )
                    SerenitySoundEngine().playPeacefulChime()
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
