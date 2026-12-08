package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import com.example.data.StoredAppSettings
import com.example.notifications.DailyDateNotificationManager
import com.example.ui.NavayeUiState
import com.example.ui.animations.LocalReducedMotion
import com.example.ui.components.BrowserStyleBottomLoadingBar
import com.example.ui.components.PremiumSplashOverlay
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ContactUsScreen
import com.example.ui.screens.DhikrScreen
import com.example.ui.screens.MyketTributeScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.theme.NavayeArameshTheme
import com.example.util.HijriDate
import com.example.util.IRAN_CITIES
import com.example.util.JalaliDate
import com.example.util.OccasionType
import com.example.util.PrayerCalcMethod
import com.example.util.PrayerTimesCalculator
import com.example.util.SpiritualOccasions
import com.example.util.toPersianDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NavayeArameshTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `jalali and hijri conversions and harmonized occasions work accurately`() {
        val nowruz = JalaliDate.fromGregorian(2026, 3, 21)
        assertEquals(1405, nowruz.year)
        assertEquals(1, nowruz.month)
        assertEquals(1, nowruz.day)
        assertEquals("۱۴۰۵", nowruz.year.toPersianDigits())

        val hijriSample = HijriDate.fromGregorian(2026, 12, 8)
        assertTrue(hijriSample.year >= 1447)
        assertTrue(hijriSample.month in 1..12)

        val nowruzOccasions = SpiritualOccasions.getOccasionsForDate(
            JalaliDate(1405, 1, 1),
            HijriDate(1447, 10, 1)
        )
        assertTrue(nowruzOccasions.any { it.type == OccasionType.SOLAR })
        assertTrue(nowruzOccasions.any { it.type == OccasionType.LUNAR })
    }

    @Test
    fun `prayer times calculation produces ordered daily times for tehran`() {
        val tehran = IRAN_CITIES.first { it.id == "tehran" }
        val times = PrayerTimesCalculator.calculate(2026, 12, 8, tehran, PrayerCalcMethod.TEHRAN_GEOPHYSICS)
        assertTrue(times.fajrMinutes < times.sunriseMinutes)
        assertTrue(times.sunriseMinutes < times.dhuhrMinutes)
        assertTrue(times.dhuhrMinutes < times.asrMinutes)
        assertTrue(times.asrMinutes < times.sunsetMinutes)
        assertTrue(times.sunsetMinutes < times.maghribMinutes)
        assertTrue(times.maghribMinutes < times.ishaMinutes)
    }

    @Test
    fun `circular solar day notification icon bitmap is generated properly`() {
        val smallBmp = DailyDateNotificationManager.createCircularDaySmallIconBitmap(17)
        val largeBmp = DailyDateNotificationManager.createCircularDayLargeIconBitmap(JalaliDate(1405, 9, 17))
        assertEquals(96, smallBmp.width)
        assertEquals(96, smallBmp.height)
        assertEquals(144, largeBmp.width)
        assertEquals(144, largeBmp.height)
    }

    @Test
    fun `prayer times screen renders city picker, adhan preview, and prayer toggles`() {
        composeRule.setContent {
            NavayeArameshTheme {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    PrayerTimesScreen(
                        uiState = NavayeUiState(),
                        onSelectCity = {},
                        onSelectMethod = {},
                        onToggleAdhan = { _, _, _ -> },
                        onToggleAdhanPreview = {},
                        onTestAdhanNotification = {},
                        onRequestNotificationPermission = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("اوقات شرعی و اذان").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_city_picker_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("play_adhan_btn").assertIsDisplayed()
    }

    @Test
    fun `calendar screen displays harmonized solar lunar and gregorian dates`() {
        composeRule.setContent {
            NavayeArameshTheme {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    CalendarScreen(
                        uiState = NavayeUiState(),
                        onSelectDay = { _, _, _ -> },
                        onChangeMonth = {},
                        onGoToDhikr = {},
                        onGoToPrayerTimes = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("تقویم همنوای نوای آرامش").assertIsDisplayed()
        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(2)
        composeRule.onNodeWithText("مناسبت‌های همنوا‌شده این روز").assertIsDisplayed()
    }

    @Test
    fun `myket tribute screen displays required copy and actions`() {
        composeRule.setContent {
            NavayeArameshTheme {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    MyketTributeScreen(
                        uiState = NavayeUiState(),
                        onActionProgress = {},
                        onOpenAdminSettings = {},
                        onShowMessage = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("قدردانی از مایکت").assertIsDisplayed()
        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(2)
        composeRule.onNodeWithTag("open_myket_listing_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(3)
        composeRule.onNodeWithText("با عشق، برای آرامش شما ❤️").assertIsDisplayed()
    }

    @Test
    fun `contact us screen displays eitaa, channel, email, developer, and copy buttons`() {
        composeRule.setContent {
            NavayeArameshTheme {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    ContactUsScreen(
                        onActionProgress = {},
                        onShowMessage = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("contact_eitaa_personal_card").assertIsDisplayed()
        composeRule.onNodeWithText("@api1100").assertIsDisplayed()
        composeRule.onNodeWithText("@app_api110").assertIsDisplayed()
        composeRule.onNodeWithText("Mohammad12@vatanmail.ir").assertIsDisplayed()
        composeRule.onNodeWithTag("copy_email_btn").performClick()
    }

    @Test
    fun `dhikr orb click triggers increment callback`() {
        var incremented = false
        composeRule.setContent {
            NavayeArameshTheme {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    DhikrScreen(
                        uiState = NavayeUiState(settings = StoredAppSettings(dhikrCount = 5)),
                        onIncrement = { incremented = true },
                        onReset = {},
                        onSelectPreset = {},
                        onSelectTarget = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dhikr_increment_orb").performClick()
        assertEquals(true, incremented)
    }

    @Test
    fun `splash overlay and bottom loading bar render expected brand text`() {
        composeRule.setContent {
            NavayeArameshTheme {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    PremiumSplashOverlay(visible = true, onDismissEarly = {})
                    BrowserStyleBottomLoadingBar(isVisible = true, progress = 0.65f)
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("آرامش در هر روز، نور در هر لحظه").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom_loading_bar").assertIsDisplayed()
    }
}
