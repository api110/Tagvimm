package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SerenitySoundEngine
import com.example.audio.SoundscapeTrack
import com.example.data.NavayePreferencesRepository
import com.example.data.ReminderItem
import com.example.data.StoredAppSettings
import com.example.notifications.DailyDateNotificationManager
import com.example.ui.theme.AppThemeMode
import com.example.util.CalendarOccasion
import com.example.util.DailyPrayerTimes
import com.example.util.HijriDate
import com.example.util.IRAN_CITIES
import com.example.util.IranianCity
import com.example.util.JalaliDate
import com.example.util.PrayerCalcMethod
import com.example.util.PrayerTimesCalculator
import com.example.util.SpiritualDayInsight
import com.example.util.SpiritualOccasions
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

data class DhikrPreset(
    val arabicText: String,
    val persianMeaning: String,
    val defaultTarget: Int
)

val DHIKR_PRESETS = listOf(
    DhikrPreset("سُبْحانَ اللّهِ", "پاک و منزه است خداوند", 33),
    DhikrPreset("اَلْحَمْدُ لِلّهِ", "سپاس و ستایش مخصوص خداست", 33),
    DhikrPreset("اَللّهُ اَکْبَرُ", "خداوند از هر وصفی بزرگ‌تر است", 34),
    DhikrPreset("اَللّهُمَّ صَلِّ عَلی مُحَمَّدٍ وَ آلِ مُحَمَّدٍ", "درود خداوند بر پیامبر و خاندانش", 100),
    DhikrPreset("لا اِلَهَ اِلَّا اللّهُ", "معبودی جز خدای یکتا نیست", 99),
    DhikrPreset("اَسْتَغْفِرُ اللّهَ رَبّی وَ اَتُوبُ اِلَیْهِ", "از پروردگارم آمرزش می‌طلبم", 70)
)

data class NavayeUiState(
    val isSplashVisible: Boolean = true,
    val isInitialized: Boolean = false,
    val settings: StoredAppSettings = StoredAppSettings(),
    val currentRoute: String = "home",
    val loadProgress: Float = 0f,
    val isProgressBarVisible: Boolean = false,
    val activeSoundscape: SoundscapeTrack? = null,
    val isPlayingAdhan: Boolean = false,
    val hasNotificationPermission: Boolean = false,
    val selectedJalaliYear: Int = JalaliDate.today().year,
    val selectedJalaliMonth: Int = JalaliDate.today().month,
    val selectedJalaliDay: Int = JalaliDate.today().day,
    val todayJalali: JalaliDate = JalaliDate.today(),
    val todayHijri: HijriDate = HijriDate.today(),
    val selectedHijri: HijriDate = HijriDate.today(),
    val selectedOccasions: List<CalendarOccasion> = emptyList(),
    val todayInsight: SpiritualDayInsight = SpiritualOccasions.getInsightForDay(
        JalaliDate.today().month,
        JalaliDate.today().day
    ),
    val selectedCity: IranianCity = IRAN_CITIES.first(),
    val todayPrayerTimes: DailyPrayerTimes = PrayerTimesCalculator.calculateToday(IRAN_CITIES.first()),
    val nextAdhanInfo: DailyPrayerTimes.NextPrayerInfo = PrayerTimesCalculator
        .calculateToday(IRAN_CITIES.first())
        .nextAdhanInfo()
)

class NavayeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = NavayePreferencesRepository(application)
    private val soundEngine = SerenitySoundEngine()

    private val _uiState = MutableStateFlow(NavayeUiState())
    val uiState: StateFlow<NavayeUiState> = _uiState.asStateFlow()

    private var splashJob: Job? = null
    private var loadingProgressJob: Job? = null

    init {
        refreshPermissionStatus()
        viewModelScope.launch {
            val initial = repository.settingsFlow.first()
            applySettingsToState(initial, setInitialRoute = true)
            startSplashCountdown(initial.splashDurationSeconds)
            syncDailyNotificationAndAlarms(initial)

            repository.settingsFlow.collect { updated ->
                applySettingsToState(updated, setInitialRoute = false)
                syncDailyNotificationAndAlarms(updated)
            }
        }

        // Live 1-second ticker for Adhan countdown
        viewModelScope.launch {
            while (isActive) {
                delay(1000)
                val state = _uiState.value
                _uiState.update {
                    it.copy(nextAdhanInfo = state.todayPrayerTimes.nextAdhanInfo(Calendar.getInstance()))
                }
            }
        }
    }

    private fun applySettingsToState(settings: StoredAppSettings, setInitialRoute: Boolean) {
        val city = IRAN_CITIES.firstOrNull { it.id == settings.selectedCityId } ?: IRAN_CITIES.first()
        val times = PrayerTimesCalculator.calculateToday(city, settings.prayerCalcMethod)
        val todayJ = JalaliDate.today()
        val todayH = HijriDate.today(settings.hijriOffsetDays)
        val cur = _uiState.value
        val selJ = JalaliDate(cur.selectedJalaliYear, cur.selectedJalaliMonth, cur.selectedJalaliDay)
        val selH = HijriDate.fromJalali(selJ.year, selJ.month, selJ.day, settings.hijriOffsetDays)

        _uiState.update {
            it.copy(
                isInitialized = true,
                settings = settings,
                currentRoute = if (setInitialRoute) settings.lastRoute else it.currentRoute,
                todayJalali = todayJ,
                todayHijri = todayH,
                selectedHijri = selH,
                selectedOccasions = SpiritualOccasions.getOccasionsForDate(selJ, selH),
                selectedCity = city,
                todayPrayerTimes = times,
                nextAdhanInfo = times.nextAdhanInfo(Calendar.getInstance())
            )
        }
    }

    fun refreshPermissionStatus() {
        val ctx = getApplication<Application>()
        val granted = DailyDateNotificationManager.hasNotificationPermission(ctx)
        _uiState.update { it.copy(hasNotificationPermission = granted) }
        if (granted) {
            syncDailyNotificationAndAlarms(_uiState.value.settings)
        }
    }

    fun syncDailyNotificationAndAlarms(settings: StoredAppSettings = _uiState.value.settings) {
        val ctx = getApplication<Application>()
        DailyDateNotificationManager.showOrUpdateDailyDateNotification(ctx, settings)
        DailyDateNotificationManager.scheduleDailyRefreshAndAdhans(ctx, settings)
    }

    fun startSplashCountdown(durationSeconds: Float) {
        splashJob?.cancel()
        _uiState.update { it.copy(isSplashVisible = true) }
        splashJob = viewModelScope.launch {
            val millis = (durationSeconds * 1000L).toLong().coerceIn(1200L, 7000L)
            delay(millis)
            _uiState.update { it.copy(isSplashVisible = false) }
            triggerNavigationProgress()
        }
    }

    fun dismissSplashEarly() {
        splashJob?.cancel()
        _uiState.update { it.copy(isSplashVisible = false) }
        triggerNavigationProgress()
    }

    fun replaySplashPreview() {
        startSplashCountdown(_uiState.value.settings.splashDurationSeconds)
    }

    fun navigateTo(route: String) {
        if (route == _uiState.value.currentRoute) {
            triggerNavigationProgress(fast = true)
            return
        }
        _uiState.update { it.copy(currentRoute = route) }
        triggerNavigationProgress()
        viewModelScope.launch {
            repository.saveLastRoute(route)
        }
    }

    fun triggerNavigationProgress(fast: Boolean = false) {
        loadingProgressJob?.cancel()
        loadingProgressJob = viewModelScope.launch {
            _uiState.update { it.copy(isProgressBarVisible = true, loadProgress = 0.14f) }
            delay(if (fast) 55 else 90)
            _uiState.update { it.copy(loadProgress = 0.48f) }
            delay(if (fast) 65 else 110)
            _uiState.update { it.copy(loadProgress = 0.82f) }
            delay(if (fast) 70 else 120)
            _uiState.update { it.copy(loadProgress = 1.0f) }
            delay(480)
            _uiState.update { it.copy(isProgressBarVisible = false, loadProgress = 0f) }
        }
    }

    fun toggleSoundscape(track: SoundscapeTrack) {
        val currentlyPlaying = _uiState.value.activeSoundscape
        if (currentlyPlaying == track) {
            soundEngine.stopAmbient()
            _uiState.update { it.copy(activeSoundscape = null) }
        } else {
            soundEngine.playAmbient(track)
            _uiState.update { it.copy(activeSoundscape = track) }
        }
    }

    fun toggleAdhanPreview() {
        if (_uiState.value.isPlayingAdhan) {
            soundEngine.stopAdhan()
            _uiState.update { it.copy(isPlayingAdhan = false) }
        } else {
            _uiState.update { it.copy(isPlayingAdhan = true) }
            soundEngine.playAdhanMelody {
                _uiState.update { it.copy(isPlayingAdhan = false) }
            }
        }
    }

    fun previewAdhanNotificationNow() {
        val state = _uiState.value
        DailyDateNotificationManager.showAdhanNotification(
            context = getApplication(),
            prayerTitle = state.nextAdhanInfo.key.titleFa,
            prayerTime = state.nextAdhanInfo.timeTextFa,
            cityName = state.selectedCity.nameFa
        )
        soundEngine.playPeacefulChime()
        triggerNavigationProgress(fast = true)
    }

    fun playReminderChimePreview() {
        soundEngine.playPeacefulChime()
        triggerNavigationProgress(fast = true)
    }

    fun incrementDhikr() {
        val current = _uiState.value.settings
        val nextCount = current.dhikrCount + 1
        val nextTotal = current.dhikrTotalCount + 1
        viewModelScope.launch {
            repository.saveDhikrState(
                count = nextCount,
                totalCount = nextTotal,
                selectedIndex = current.selectedDhikrIndex,
                target = current.dhikrTarget
            )
        }
    }

    fun resetCurrentDhikr() {
        val current = _uiState.value.settings
        viewModelScope.launch {
            repository.saveDhikrState(
                count = 0,
                totalCount = current.dhikrTotalCount,
                selectedIndex = current.selectedDhikrIndex,
                target = current.dhikrTarget
            )
        }
    }

    fun selectDhikrPreset(index: Int) {
        val current = _uiState.value.settings
        val preset = DHIKR_PRESETS.getOrElse(index) { DHIKR_PRESETS[0] }
        viewModelScope.launch {
            repository.saveDhikrState(
                count = 0,
                totalCount = current.dhikrTotalCount,
                selectedIndex = index,
                target = preset.defaultTarget
            )
        }
    }

    fun setDhikrTarget(target: Int) {
        val current = _uiState.value.settings
        viewModelScope.launch {
            repository.saveDhikrState(
                count = current.dhikrCount,
                totalCount = current.dhikrTotalCount,
                selectedIndex = current.selectedDhikrIndex,
                target = target
            )
        }
    }

    fun selectCalendarDay(year: Int, month: Int, day: Int) {
        val jalali = JalaliDate(year, month, day)
        val hijri = HijriDate.fromJalali(year, month, day, _uiState.value.settings.hijriOffsetDays)
        _uiState.update {
            it.copy(
                selectedJalaliYear = year,
                selectedJalaliMonth = month,
                selectedJalaliDay = day,
                selectedHijri = hijri,
                selectedOccasions = SpiritualOccasions.getOccasionsForDate(jalali, hijri),
                todayInsight = SpiritualOccasions.getInsightForDay(month, day)
            )
        }
        triggerNavigationProgress(fast = true)
    }

    fun changeCalendarMonth(delta: Int) {
        val st = _uiState.value
        var m = st.selectedJalaliMonth + delta
        var y = st.selectedJalaliYear
        if (m > 12) {
            m = 1
            y++
        } else if (m < 1) {
            m = 12
            y--
        }
        val maxDay = JalaliDate.daysInMonth(y, m)
        val d = st.selectedJalaliDay.coerceAtMost(maxDay)
        selectCalendarDay(y, m, d)
    }

    fun selectCity(cityId: String) {
        val s = _uiState.value.settings
        viewModelScope.launch {
            repository.savePrayerConfig(cityId, s.prayerCalcMethod, s.hijriOffsetDays)
        }
    }

    fun selectPrayerMethod(method: PrayerCalcMethod) {
        val s = _uiState.value.settings
        viewModelScope.launch {
            repository.savePrayerConfig(s.selectedCityId, method, s.hijriOffsetDays)
        }
    }

    fun setHijriOffsetDays(offset: Int) {
        val s = _uiState.value.settings
        viewModelScope.launch {
            repository.savePrayerConfig(s.selectedCityId, s.prayerCalcMethod, offset)
        }
    }

    fun toggleAdhanForPrayer(fajr: Boolean? = null, dhuhr: Boolean? = null, maghrib: Boolean? = null) {
        val s = _uiState.value.settings
        viewModelScope.launch {
            repository.saveAdhanToggles(
                fajr = fajr ?: s.adhanFajrEnabled,
                dhuhr = dhuhr ?: s.adhanDhuhrEnabled,
                maghrib = maghrib ?: s.adhanMaghribEnabled
            )
        }
    }

    fun setDailyDateNotificationConfig(enabled: Boolean, ongoing: Boolean) {
        viewModelScope.launch {
            repository.saveDailyDateNotificationConfig(enabled, ongoing)
        }
    }

    fun toggleReminder(id: String) {
        val updated = _uiState.value.settings.reminders.map {
            if (it.id == id) it.copy(enabled = !it.enabled) else it
        }
        viewModelScope.launch { repository.saveReminders(updated) }
    }

    fun addCustomReminder(title: String, timeText: String, subtitle: String) {
        if (title.isBlank()) return
        val newItem = ReminderItem(
            id = "custom_${System.currentTimeMillis()}",
            title = title.trim(),
            timeText = timeText.trim().ifEmpty { "۲۰:۰۰" },
            subtitle = subtitle.trim().ifEmpty { "یادآور شخصی آرامش" },
            enabled = true
        )
        val updated = _uiState.value.settings.reminders + newItem
        viewModelScope.launch { repository.saveReminders(updated) }
    }

    fun deleteReminder(id: String) {
        val updated = _uiState.value.settings.reminders.filterNot { it.id == id }
        viewModelScope.launch { repository.saveReminders(updated) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { repository.saveThemeMode(mode) }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { repository.saveReducedMotion(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.saveHapticsEnabled(enabled) }
    }

    fun saveAdminConfig(splashSeconds: Float, myketUrl: String) {
        triggerNavigationProgress()
        viewModelScope.launch {
            repository.saveAdminConfig(splashSeconds, myketUrl)
        }
    }

    override fun onCleared() {
        soundEngine.release()
        super.onCleared()
    }
}
