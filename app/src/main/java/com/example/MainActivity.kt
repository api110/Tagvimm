package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.NavayeViewModel
import com.example.ui.animations.LiveBellIcon
import com.example.ui.animations.LiveSettingsIcon
import com.example.ui.animations.LocalReducedMotion
import com.example.ui.animations.NavayeAtmosphericBackground
import com.example.ui.animations.isSystemReducedMotion
import com.example.ui.components.BrowserStyleBottomLoadingBar
import com.example.ui.components.ExpandedNavRail
import com.example.ui.components.FloatingLiveNavBar
import com.example.ui.components.PremiumSplashOverlay
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ContactUsScreen
import com.example.ui.screens.DhikrScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyketTributeScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalNavayeColors
import com.example.ui.theme.NavayeArameshTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NavayeArameshApp()
        }
    }
}

@Composable
fun NavayeArameshApp(viewModel: NavayeViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val systemReducedMotion = remember { isSystemReducedMotion(context) }
    val effectiveReducedMotion = uiState.settings.reducedMotion || systemReducedMotion

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var askedPermissionOnce by rememberSaveable { mutableStateOf(false) }

    val showMessage: (String) -> Unit = { message ->
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.refreshPermissionStatus()
        if (isGranted) {
            showMessage("مجوز اعلان فعال شد؛ تاریخ شمسی، قمری و میلادی در پنل اعلان نمایش داده می‌شود.")
        } else {
            showMessage("برای نمایش تاریخ روز و اذان در نوار اعلان، مجوز اعلان را از تنظیمات فعال کنید.")
        }
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.refreshPermissionStatus()
            viewModel.syncDailyNotificationAndAlarms()
            showMessage("اعلان تاریخ روز با موفقیت فعال و به‌روزرسانی شد.")
        }
    }

    // Ask for POST_NOTIFICATIONS permission automatically on Android 13+ once splash ends
    LaunchedEffect(uiState.isSplashVisible, uiState.isInitialized) {
        if (uiState.isInitialized && !uiState.isSplashVisible && !askedPermissionOnce) {
            askedPermissionOnce = true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !uiState.hasNotificationPermission &&
                uiState.settings.dailyDateNotificationEnabled
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.syncDailyNotificationAndAlarms()
            }
        }
    }

    LaunchedEffect(uiState.currentRoute, uiState.isInitialized) {
        if (!uiState.isInitialized) return@LaunchedEffect
        val activeRoute = navController.currentBackStackEntry?.destination?.route
        if (activeRoute != uiState.currentRoute) {
            navController.navigate(uiState.currentRoute) {
                popUpTo("home") { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    NavayeArameshTheme(themeMode = uiState.settings.themeMode) {
        CompositionLocalProvider(LocalReducedMotion provides effectiveReducedMotion) {
            Box(modifier = Modifier.fillMaxSize()) {
                NavayeAtmosphericBackground(
                    showParticles = !uiState.isSplashVisible
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isExpandedScreen = maxWidth >= 840.dp

                        Row(modifier = Modifier.fillMaxSize()) {
                            if (isExpandedScreen) {
                                ExpandedNavRail(
                                    currentRoute = uiState.currentRoute,
                                    onSelectRoute = { route -> viewModel.navigateTo(route) }
                                )
                            }

                            Scaffold(
                                modifier = Modifier.weight(1f),
                                containerColor = Color.Transparent,
                                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                                snackbarHost = {
                                    SnackbarHost(
                                        hostState = snackbarHostState,
                                        modifier = Modifier.padding(bottom = 104.dp)
                                    )
                                },
                                topBar = {
                                    NavayeTopHeader(
                                        currentRoute = uiState.currentRoute,
                                        hasActiveReminders = uiState.settings.reminders.any { it.enabled },
                                        onBackHome = { viewModel.navigateTo("home") },
                                        onOpenPrayerTimes = { viewModel.navigateTo("prayer_times") },
                                        onOpenReminders = { viewModel.navigateTo("reminders") },
                                        onOpenSettings = { viewModel.navigateTo("settings") }
                                    )
                                }
                            ) { innerPadding ->
                                val transitionMs = if (effectiveReducedMotion) 1 else 280
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    NavHost(
                                        navController = navController,
                                        startDestination = "home",
                                        enterTransition = {
                                            fadeIn(tween(transitionMs)) +
                                                slideInHorizontally(tween(transitionMs)) { it / 16 }
                                        },
                                        exitTransition = {
                                            fadeOut(tween(transitionMs)) +
                                                slideOutHorizontally(tween(transitionMs)) { -it / 16 }
                                        }
                                    ) {
                                        composable("home") {
                                            HomeScreen(
                                                uiState = uiState,
                                                onNavigate = { viewModel.navigateTo(it) },
                                                onToggleSoundscape = { viewModel.toggleSoundscape(it) },
                                                onRequestNotificationPermission = requestNotificationPermission,
                                                onRefreshDailyNotification = { viewModel.syncDailyNotificationAndAlarms() },
                                                onShowMessage = showMessage
                                            )
                                        }
                                        composable("calendar") {
                                            BackHandler { viewModel.navigateTo("home") }
                                            CalendarScreen(
                                                uiState = uiState,
                                                onSelectDay = { y, m, d -> viewModel.selectCalendarDay(y, m, d) },
                                                onChangeMonth = { delta -> viewModel.changeCalendarMonth(delta) },
                                                onGoToDhikr = { viewModel.navigateTo("dhikr") },
                                                onGoToPrayerTimes = { viewModel.navigateTo("prayer_times") }
                                            )
                                        }
                                        composable("prayer_times") {
                                            BackHandler { viewModel.navigateTo("home") }
                                            PrayerTimesScreen(
                                                uiState = uiState,
                                                onSelectCity = { viewModel.selectCity(it) },
                                                onSelectMethod = { viewModel.selectPrayerMethod(it) },
                                                onToggleAdhan = { f, d, m -> viewModel.toggleAdhanForPrayer(f, d, m) },
                                                onToggleAdhanPreview = { viewModel.toggleAdhanPreview() },
                                                onTestAdhanNotification = {
                                                    viewModel.previewAdhanNotificationNow()
                                                    showMessage("اعلان آزمایشی اذان ارسال شد")
                                                },
                                                onRequestNotificationPermission = requestNotificationPermission
                                            )
                                        }
                                        composable("dhikr") {
                                            BackHandler { viewModel.navigateTo("home") }
                                            DhikrScreen(
                                                uiState = uiState,
                                                onIncrement = { viewModel.incrementDhikr() },
                                                onReset = { viewModel.resetCurrentDhikr() },
                                                onSelectPreset = { viewModel.selectDhikrPreset(it) },
                                                onSelectTarget = { viewModel.setDhikrTarget(it) }
                                            )
                                        }
                                        composable("myket") {
                                            BackHandler { viewModel.navigateTo("home") }
                                            MyketTributeScreen(
                                                uiState = uiState,
                                                onActionProgress = { viewModel.triggerNavigationProgress() },
                                                onOpenAdminSettings = { viewModel.navigateTo("settings") },
                                                onShowMessage = showMessage
                                            )
                                        }
                                        composable("contact") {
                                            BackHandler { viewModel.navigateTo("home") }
                                            ContactUsScreen(
                                                onActionProgress = { viewModel.triggerNavigationProgress() },
                                                onShowMessage = showMessage
                                            )
                                        }
                                        composable("reminders") {
                                            BackHandler { viewModel.navigateTo("home") }
                                            RemindersScreen(
                                                uiState = uiState,
                                                onToggleReminder = { viewModel.toggleReminder(it) },
                                                onAddReminder = { t, tm, sub -> viewModel.addCustomReminder(t, tm, sub) },
                                                onDeleteReminder = { viewModel.deleteReminder(it) },
                                                onTestChime = {
                                                    viewModel.playReminderChimePreview()
                                                    showMessage("نوای زنگ آرامش پخش شد")
                                                }
                                            )
                                        }
                                        composable("settings") {
                                            BackHandler { viewModel.navigateTo("home") }
                                            SettingsScreen(
                                                uiState = uiState,
                                                systemReducedMotion = systemReducedMotion,
                                                onSelectTheme = { viewModel.setThemeMode(it) },
                                                onToggleReducedMotion = { viewModel.setReducedMotion(it) },
                                                onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                                                onToggleDailyDateNotification = { en, ong ->
                                                    viewModel.setDailyDateNotificationConfig(en, ong)
                                                },
                                                onSetHijriOffset = { viewModel.setHijriOffsetDays(it) },
                                                onRequestNotificationPermission = requestNotificationPermission,
                                                onSaveAdminConfig = { sec, url -> viewModel.saveAdminConfig(sec, url) },
                                                onReplaySplash = { viewModel.replaySplashPreview() },
                                                onShowMessage = showMessage
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (!isExpandedScreen && !uiState.isSplashVisible) {
                            FloatingLiveNavBar(
                                currentRoute = uiState.currentRoute,
                                onSelectRoute = { route -> viewModel.navigateTo(route) },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }

                        if (!uiState.isSplashVisible) {
                            BrowserStyleBottomLoadingBar(
                                isVisible = uiState.isProgressBarVisible,
                                progress = uiState.loadProgress,
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }

                PremiumSplashOverlay(
                    visible = uiState.isSplashVisible,
                    onDismissEarly = { viewModel.dismissSplashEarly() }
                )
            }
        }
    }
}

@Composable
private fun NavayeTopHeader(
    currentRoute: String,
    hasActiveReminders: Boolean,
    onBackHome: () -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val colors = LocalNavayeColors.current
    val routeTitle = when (currentRoute) {
        "home" -> stringResource(R.string.app_name)
        "calendar" -> stringResource(R.string.nav_calendar)
        "prayer_times" -> stringResource(R.string.nav_prayer_times)
        "dhikr" -> stringResource(R.string.nav_dhikr)
        "myket" -> stringResource(R.string.myket_tribute_title)
        "contact" -> stringResource(R.string.contact_title)
        "reminders" -> stringResource(R.string.nav_reminders)
        "settings" -> stringResource(R.string.nav_settings)
        else -> stringResource(R.string.app_name)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (currentRoute != "home") {
                IconButton(
                    onClick = onBackHome,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.glassSurface)
                        .testTag("top_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "بازگشت به خانه",
                        tint = colors.goldAccent
                    )
                }
            }
            Column {
                Text(
                    text = routeTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.goldAccent
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onOpenPrayerTimes,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        if (currentRoute == "prayer_times") colors.goldAccent.copy(alpha = 0.2f)
                        else colors.glassSurface
                    )
                    .testTag("top_prayer_times_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mosque,
                    contentDescription = stringResource(R.string.nav_prayer_times),
                    tint = colors.goldAccent,
                    modifier = Modifier.size(22.dp)
                )
            }

            IconButton(
                onClick = onOpenReminders,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        if (currentRoute == "reminders") colors.goldAccent.copy(alpha = 0.2f)
                        else colors.glassSurface
                    )
                    .testTag("top_reminders_btn")
            ) {
                LiveBellIcon(
                    hasActiveReminders = hasActiveReminders,
                    size = 24.dp,
                    tint = colors.goldAccent
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        if (currentRoute == "settings") colors.goldAccent.copy(alpha = 0.2f)
                        else colors.glassSurface
                    )
                    .testTag("top_settings_btn")
            ) {
                LiveSettingsIcon(
                    isActive = currentRoute == "settings",
                    size = 24.dp,
                    tint = colors.goldAccent
                )
            }
        }
    }
}
