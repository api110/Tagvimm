package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.NavayeUiState
import com.example.ui.animations.GlassmorphicCard
import com.example.ui.animations.InteractiveGlowButton
import com.example.ui.animations.LiveSettingsIcon
import com.example.ui.animations.StaggeredEntrance
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalNavayeColors
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureGold
import com.example.util.toPersianDigits
import java.util.Locale

@Composable
fun SettingsScreen(
    uiState: NavayeUiState,
    systemReducedMotion: Boolean,
    onSelectTheme: (AppThemeMode) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleDailyDateNotification: (Boolean, Boolean) -> Unit,
    onSetHijriOffset: (Int) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onSaveAdminConfig: (Float, String) -> Unit,
    onReplaySplash: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNavayeColors.current
    val settings = uiState.settings

    var splashDurationDraft by remember { mutableFloatStateOf(settings.splashDurationSeconds) }
    var myketUrlDraft by remember { mutableStateOf(settings.myketUrl) }

    LaunchedEffect(settings.splashDurationSeconds, settings.myketUrl) {
        splashDurationDraft = settings.splashDurationSeconds
        myketUrlDraft = settings.myketUrl
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            StaggeredEntrance(index = 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LiveSettingsIcon(isActive = true, size = 34.dp)
                    Column {
                        Text(
                            text = "تنظیمات و پیکربندی",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "اعلان تقویم، پوسته ظاهری، دسترسی‌پذیری و مدیریت",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }

        // Daily Circular-Date Notification & Lunar Hijri Offset Card
        item {
            StaggeredEntrance(index = 1) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = colors.goldAccent
                            )
                            Text(
                                text = "اعلان روزانه تقویم و تاریخ قمری",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "اعلان روز شمسی، قمری و میلادی",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "نمایش تاریخ شمسی داخل دایره در پنل اعلان گوشی",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            Switch(
                                checked = settings.dailyDateNotificationEnabled,
                                onCheckedChange = { enabled ->
                                    if (enabled && !uiState.hasNotificationPermission) {
                                        onRequestNotificationPermission()
                                    }
                                    onToggleDailyDateNotification(enabled, settings.dailyDateNotificationOngoing)
                                },
                                modifier = Modifier.testTag("daily_date_notif_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MidnightNavy,
                                    checkedTrackColor = PureGold
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "اعلان ثابت (همیشگی) در نوار اعلان",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "به‌روزرسانی خودکار نیمه‌شب بدون بسته شدن تصادفی",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            Switch(
                                checked = settings.dailyDateNotificationOngoing,
                                onCheckedChange = { ongoing ->
                                    onToggleDailyDateNotification(settings.dailyDateNotificationEnabled, ongoing)
                                },
                                modifier = Modifier.testTag("daily_date_ongoing_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MidnightNavy,
                                    checkedTrackColor = PureGold
                                )
                            )
                        }

                        if (!uiState.hasNotificationPermission) {
                            InteractiveGlowButton(
                                onClick = onRequestNotificationPermission,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_request_notif_btn"),
                                minHeight = 44.dp
                            ) {
                                Text(
                                    text = "اعطای مجوز اعلان اندروید",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        Text(
                            text = "تنظیم اختلاف روز قمری (تطبیق رؤیت هلال ماه):",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (-2..2).forEach { offset ->
                                val selected = settings.hijriOffsetDays == offset
                                val label = when {
                                    offset > 0 -> "+${offset.toPersianDigits()}"
                                    offset < 0 -> "-${(-offset).toPersianDigits()}"
                                    else -> "۰"
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) PureGold
                                            else colors.glassSurfaceElevated.copy(alpha = 0.35f)
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) PureGold else colors.glassBorder.copy(alpha = 0.25f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { onSetHijriOffset(offset) }
                                        .testTag("hijri_offset_$offset")
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) MidnightNavy else colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Theme Mode Card
        item {
            StaggeredEntrance(index = 2) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = colors.goldAccent
                            )
                            Text(
                                text = "انتخاب قالب ظاهری",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                        }

                        AppThemeMode.entries.forEach { mode ->
                            val selected = settings.themeMode == mode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) colors.goldAccent.copy(alpha = 0.16f)
                                        else colors.glassSurfaceElevated.copy(alpha = 0.3f)
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) colors.goldAccent else colors.glassBorder.copy(alpha = 0.25f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onSelectTheme(mode) }
                                    .testTag("theme_option_${mode.name}")
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = mode.titleFa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (selected) colors.goldAccent else colors.textPrimary
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = colors.goldAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Accessibility & Motion Preferences
        item {
            StaggeredEntrance(index = 3) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "دسترس‌پذیری و انیمیشن‌ها",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "کاهش حرکت انیمیشن‌ها (Reduced Motion)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (systemReducedMotion) {
                                        "در تنظیمات سیستم اندروید نیز فعال است"
                                    } else {
                                        "ذرات و انیمیشن‌های پیوسته را به حداقل می‌رساند"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            Switch(
                                checked = settings.reducedMotion || systemReducedMotion,
                                onCheckedChange = onToggleReducedMotion,
                                modifier = Modifier.testTag("reduced_motion_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MidnightNavy,
                                    checkedTrackColor = PureGold
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "بازخورد لمسی شمارنده دعا",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "لرزش ملایم هنگام لمس تسبیح",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            Switch(
                                checked = settings.hapticsEnabled,
                                onCheckedChange = onToggleHaptics,
                                modifier = Modifier.testTag("haptics_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MidnightNavy,
                                    checkedTrackColor = PureGold
                                )
                            )
                        }
                    }
                }
            }
        }

        // Admin Configuration Card (Splash Duration + Myket URL)
        item {
            StaggeredEntrance(index = 4) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    glowIntensity = 0.5f
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = colors.goldAccent
                            )
                            Text(
                                text = "تنظیمات مدیریت (پیکربندی)",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.goldAccent
                            )
                        }

                        val formattedSeconds = String.format(Locale.US, "%.1f", splashDurationDraft).toPersianDigits()
                        Text(
                            text = "مدت زمان صفحه شروع (اسپلش اسکرین): $formattedSeconds ثانیه",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )

                        Slider(
                            value = splashDurationDraft,
                            onValueChange = { splashDurationDraft = it },
                            valueRange = 1.5f..6.0f,
                            steps = 8,
                            modifier = Modifier.testTag("splash_duration_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = PureGold,
                                activeTrackColor = PureGold
                            )
                        )

                        Text(
                            text = "نشانی اینترنتی فهرست برنامه در مایکت",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            OutlinedTextField(
                                value = myketUrlDraft,
                                onValueChange = { myketUrlDraft = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = PlusJakartaFontFamily
                                ),
                                placeholder = { Text("https://myket.ir/app/...") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("myket_url_input")
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        val savedText = stringResource(R.string.settings_saved)
                        InteractiveGlowButton(
                            onClick = {
                                onSaveAdminConfig(splashDurationDraft, myketUrlDraft)
                                onShowMessage(savedText)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_admin_config_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ذخیره تنظیمات مدیریت",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                onSaveAdminConfig(splashDurationDraft, myketUrlDraft)
                                onReplaySplash()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("replay_splash_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircleOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ذخیره و پیش‌نمایش صفحه شروع",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
