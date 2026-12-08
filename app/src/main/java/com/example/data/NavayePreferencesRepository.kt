package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemeMode
import com.example.util.PrayerCalcMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.navayeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "navaye_aramesh_prefs"
)

data class ReminderItem(
    val id: String,
    val title: String,
    val timeText: String,
    val subtitle: String,
    val enabled: Boolean
)

data class StoredAppSettings(
    val splashDurationSeconds: Float = 3.2f,
    val myketUrl: String = DEFAULT_MYKET_URL,
    val themeMode: AppThemeMode = AppThemeMode.NAVY_GOLD,
    val reducedMotion: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val lastRoute: String = "home",
    val dhikrCount: Int = 0,
    val dhikrTotalCount: Int = 0,
    val selectedDhikrIndex: Int = 0,
    val dhikrTarget: Int = 33,
    val reminders: List<ReminderItem> = defaultReminders(),
    val dailyDateNotificationEnabled: Boolean = true,
    val dailyDateNotificationOngoing: Boolean = true,
    val selectedCityId: String = "tehran",
    val prayerCalcMethod: PrayerCalcMethod = PrayerCalcMethod.TEHRAN_GEOPHYSICS,
    val hijriOffsetDays: Int = 0,
    val adhanFajrEnabled: Boolean = true,
    val adhanDhuhrEnabled: Boolean = true,
    val adhanMaghribEnabled: Boolean = true
) {
    companion object {
        const val DEFAULT_MYKET_URL = "https://myket.ir/app/com.aistudio.navayearamesh.krmvpt"

        fun defaultReminders(): List<ReminderItem> = listOf(
            ReminderItem(
                id = "morning",
                title = "نوای آغاز روز و شکرگزاری",
                timeText = "۰۶:۳۰",
                subtitle = "شروع روز با آرامش قلب و ذکر صبحگاهی",
                enabled = true
            ),
            ReminderItem(
                id = "noon",
                title = "مکث آرامش میانه روز",
                timeText = "۱۳:۰۰",
                subtitle = "تنفس عمیق و رهایی از شلوغی ذهن",
                enabled = true
            ),
            ReminderItem(
                id = "evening",
                title = "آرامش عصرگاهی",
                timeText = "۱۸:۳۰",
                subtitle = "دعای نور و مرور لحظات نیکو",
                enabled = false
            ),
            ReminderItem(
                id = "night",
                title = "نیایش و خواب آرام",
                timeText = "۲۲:۳۰",
                subtitle = "پایان شب با آرامش و نوای لطیف",
                enabled = true
            )
        )
    }
}

class NavayePreferencesRepository(private val context: Context) {

    private object Keys {
        val SPLASH_DURATION = floatPreferencesKey("splash_duration_seconds")
        val MYKET_URL = stringPreferencesKey("myket_listing_url")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val LAST_ROUTE = stringPreferencesKey("last_selected_route")
        val DHIKR_COUNT = intPreferencesKey("dhikr_count")
        val DHIKR_TOTAL = intPreferencesKey("dhikr_total_count")
        val DHIKR_INDEX = intPreferencesKey("dhikr_selected_index")
        val DHIKR_TARGET = intPreferencesKey("dhikr_target")
        val REMINDERS_SERIALIZED = stringPreferencesKey("reminders_serialized")
        val DAILY_DATE_NOTIF_ENABLED = booleanPreferencesKey("daily_date_notif_enabled")
        val DAILY_DATE_NOTIF_ONGOING = booleanPreferencesKey("daily_date_notif_ongoing")
        val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
        val PRAYER_CALC_METHOD = stringPreferencesKey("prayer_calc_method")
        val HIJRI_OFFSET_DAYS = intPreferencesKey("hijri_offset_days")
        val ADHAN_FAJR_ENABLED = booleanPreferencesKey("adhan_fajr_enabled")
        val ADHAN_DHUHR_ENABLED = booleanPreferencesKey("adhan_dhuhr_enabled")
        val ADHAN_MAGHRIB_ENABLED = booleanPreferencesKey("adhan_maghrib_enabled")
    }

    val settingsFlow: Flow<StoredAppSettings> = context.navayeDataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_MODE] ?: AppThemeMode.NAVY_GOLD.name
        val themeMode = AppThemeMode.entries.firstOrNull { it.name == themeName } ?: AppThemeMode.NAVY_GOLD
        val methodName = prefs[Keys.PRAYER_CALC_METHOD] ?: PrayerCalcMethod.TEHRAN_GEOPHYSICS.name
        val calcMethod = PrayerCalcMethod.entries.firstOrNull { it.name == methodName }
            ?: PrayerCalcMethod.TEHRAN_GEOPHYSICS
        val serializedReminders = prefs[Keys.REMINDERS_SERIALIZED]
        val reminders = if (serializedReminders.isNullOrBlank()) {
            StoredAppSettings.defaultReminders()
        } else {
            deserializeReminders(serializedReminders)
        }
        StoredAppSettings(
            splashDurationSeconds = (prefs[Keys.SPLASH_DURATION] ?: 3.2f).coerceIn(1.5f, 6.0f),
            myketUrl = prefs[Keys.MYKET_URL]?.takeIf { it.isNotBlank() }
                ?: StoredAppSettings.DEFAULT_MYKET_URL,
            themeMode = themeMode,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            lastRoute = prefs[Keys.LAST_ROUTE] ?: "home",
            dhikrCount = prefs[Keys.DHIKR_COUNT] ?: 0,
            dhikrTotalCount = prefs[Keys.DHIKR_TOTAL] ?: 0,
            selectedDhikrIndex = prefs[Keys.DHIKR_INDEX] ?: 0,
            dhikrTarget = prefs[Keys.DHIKR_TARGET] ?: 33,
            reminders = reminders,
            dailyDateNotificationEnabled = prefs[Keys.DAILY_DATE_NOTIF_ENABLED] ?: true,
            dailyDateNotificationOngoing = prefs[Keys.DAILY_DATE_NOTIF_ONGOING] ?: true,
            selectedCityId = prefs[Keys.SELECTED_CITY_ID] ?: "tehran",
            prayerCalcMethod = calcMethod,
            hijriOffsetDays = (prefs[Keys.HIJRI_OFFSET_DAYS] ?: 0).coerceIn(-2, 2),
            adhanFajrEnabled = prefs[Keys.ADHAN_FAJR_ENABLED] ?: true,
            adhanDhuhrEnabled = prefs[Keys.ADHAN_DHUHR_ENABLED] ?: true,
            adhanMaghribEnabled = prefs[Keys.ADHAN_MAGHRIB_ENABLED] ?: true
        )
    }

    suspend fun saveLastRoute(route: String) {
        context.navayeDataStore.edit { it[Keys.LAST_ROUTE] = route }
    }

    suspend fun saveThemeMode(mode: AppThemeMode) {
        context.navayeDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun saveReducedMotion(enabled: Boolean) {
        context.navayeDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun saveHapticsEnabled(enabled: Boolean) {
        context.navayeDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun saveAdminConfig(splashDurationSeconds: Float, myketUrl: String) {
        context.navayeDataStore.edit { prefs ->
            prefs[Keys.SPLASH_DURATION] = splashDurationSeconds.coerceIn(1.5f, 6.0f)
            val cleanUrl = myketUrl.trim().ifEmpty { StoredAppSettings.DEFAULT_MYKET_URL }
            prefs[Keys.MYKET_URL] = cleanUrl
        }
    }

    suspend fun saveDhikrState(count: Int, totalCount: Int, selectedIndex: Int, target: Int) {
        context.navayeDataStore.edit { prefs ->
            prefs[Keys.DHIKR_COUNT] = count
            prefs[Keys.DHIKR_TOTAL] = totalCount
            prefs[Keys.DHIKR_INDEX] = selectedIndex
            prefs[Keys.DHIKR_TARGET] = target
        }
    }

    suspend fun saveReminders(reminders: List<ReminderItem>) {
        context.navayeDataStore.edit { prefs ->
            prefs[Keys.REMINDERS_SERIALIZED] = serializeReminders(reminders)
        }
    }

    suspend fun saveDailyDateNotificationConfig(enabled: Boolean, ongoing: Boolean) {
        context.navayeDataStore.edit { prefs ->
            prefs[Keys.DAILY_DATE_NOTIF_ENABLED] = enabled
            prefs[Keys.DAILY_DATE_NOTIF_ONGOING] = ongoing
        }
    }

    suspend fun savePrayerConfig(
        cityId: String,
        method: PrayerCalcMethod,
        hijriOffsetDays: Int
    ) {
        context.navayeDataStore.edit { prefs ->
            prefs[Keys.SELECTED_CITY_ID] = cityId
            prefs[Keys.PRAYER_CALC_METHOD] = method.name
            prefs[Keys.HIJRI_OFFSET_DAYS] = hijriOffsetDays.coerceIn(-2, 2)
        }
    }

    suspend fun saveAdhanToggles(fajr: Boolean, dhuhr: Boolean, maghrib: Boolean) {
        context.navayeDataStore.edit { prefs ->
            prefs[Keys.ADHAN_FAJR_ENABLED] = fajr
            prefs[Keys.ADHAN_DHUHR_ENABLED] = dhuhr
            prefs[Keys.ADHAN_MAGHRIB_ENABLED] = maghrib
        }
    }

    private fun serializeReminders(list: List<ReminderItem>): String {
        return list.joinToString("\n") { item ->
            listOf(
                item.id.replace("|", ""),
                item.title.replace("|", " "),
                item.timeText.replace("|", ""),
                item.subtitle.replace("|", " "),
                item.enabled.toString()
            ).joinToString("|")
        }
    }

    private fun deserializeReminders(raw: String): List<ReminderItem> {
        val parsed = raw.lines().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size >= 5) {
                ReminderItem(
                    id = parts[0],
                    title = parts[1],
                    timeText = parts[2],
                    subtitle = parts[3],
                    enabled = parts[4].toBooleanStrictOrNull() ?: false
                )
            } else null
        }
        return parsed.ifEmpty { StoredAppSettings.defaultReminders() }
    }
}
