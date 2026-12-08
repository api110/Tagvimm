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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.NavayeUiState
import com.example.ui.animations.GlassmorphicCard
import com.example.ui.animations.InteractiveGlowButton
import com.example.ui.animations.LiveBellIcon
import com.example.ui.animations.StaggeredEntrance
import com.example.ui.theme.LocalNavayeColors
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PureGold
import com.example.ui.theme.SerenityTeal
import com.example.util.IRAN_CITIES
import com.example.util.PrayerCalcMethod
import com.example.util.PrayerKey

@Composable
fun PrayerTimesScreen(
    uiState: NavayeUiState,
    onSelectCity: (String) -> Unit,
    onSelectMethod: (PrayerCalcMethod) -> Unit,
    onToggleAdhan: (Boolean?, Boolean?, Boolean?) -> Unit,
    onToggleAdhanPreview: () -> Unit,
    onTestAdhanNotification: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNavayeColors.current
    val nextAdhan = uiState.nextAdhanInfo
    val times = uiState.todayPrayerTimes
    val settings = uiState.settings
    var showCityDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Next Adhan Live Countdown Card
        item {
            StaggeredEntrance(index = 0) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    glowIntensity = 0.65f,
                    borderAccent = LuminousGold
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mosque,
                                    contentDescription = null,
                                    tint = colors.goldAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "اوقات شرعی و اذان",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.textPrimary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.goldAccent.copy(alpha = 0.16f))
                                    .border(1.dp, colors.goldAccent.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                    .clickable { showCityDialog = true }
                                    .testTag("prayer_city_picker_btn")
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationCity,
                                        contentDescription = "انتخاب شهر",
                                        tint = colors.goldAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "افق ${uiState.selectedCity.nameFa}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.goldAccent
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(colors.glassSurfaceElevated.copy(alpha = 0.45f))
                                .border(1.dp, colors.goldAccent.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "زمان باقی‌مانده تا ${nextAdhan.key.titleFa} (${nextAdhan.timeTextFa})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = nextAdhan.remainingTextFa,
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.goldAccent
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            InteractiveGlowButton(
                                onClick = onToggleAdhanPreview,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("play_adhan_btn"),
                                minHeight = 48.dp
                            ) {
                                Icon(
                                    imageVector = if (uiState.isPlayingAdhan) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (uiState.isPlayingAdhan) "توقف اذان" else "پخش نوای اذان",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    if (!uiState.hasNotificationPermission) {
                                        onRequestNotificationPermission()
                                    } else {
                                        onTestAdhanNotification()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("test_adhan_notif_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (uiState.hasNotificationPermission) "اعلان اذان" else "اجازه اعلان",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Prayer Times Grid + Adhan Toggles
        item {
            StaggeredEntrance(index = 1) {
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
                            LiveBellIcon(
                                hasActiveReminders = settings.adhanFajrEnabled || settings.adhanDhuhrEnabled || settings.adhanMaghribEnabled,
                                size = 24.dp
                            )
                            Text(
                                text = "جدول اوقات شرعی و هشدار اذان",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                        }

                        PrayerKey.entries.forEach { key ->
                            val isNext = nextAdhan.key == key
                            val adhanToggleState: Boolean? = when (key) {
                                PrayerKey.FAJR -> settings.adhanFajrEnabled
                                PrayerKey.DHUHR -> settings.adhanDhuhrEnabled
                                PrayerKey.MAGHRIB -> settings.adhanMaghribEnabled
                                else -> null
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isNext) colors.goldAccent.copy(alpha = 0.16f)
                                        else colors.glassSurfaceElevated.copy(alpha = 0.3f)
                                    )
                                    .border(
                                        1.dp,
                                        if (isNext) colors.goldAccent.copy(alpha = 0.65f)
                                        else colors.glassBorder.copy(alpha = 0.2f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = key.titleFa,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isNext) colors.goldAccent else colors.textPrimary
                                    )
                                    if (isNext) {
                                        Text(
                                            text = "اذان پیش‌رو",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SerenityTeal
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = times.formatTime(key),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isNext) colors.goldAccent else colors.textPrimary
                                    )
                                    if (adhanToggleState != null) {
                                        Switch(
                                            checked = adhanToggleState,
                                            onCheckedChange = { checked ->
                                                when (key) {
                                                    PrayerKey.FAJR -> onToggleAdhan(checked, null, null)
                                                    PrayerKey.DHUHR -> onToggleAdhan(null, checked, null)
                                                    PrayerKey.MAGHRIB -> onToggleAdhan(null, null, checked)
                                                    else -> Unit
                                                }
                                            },
                                            modifier = Modifier.testTag("adhan_switch_${key.name}"),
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
                }
            }
        }

        // Calculation Method Card
        item {
            StaggeredEntrance(index = 2) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "مبنای محاسبه اوقات شرعی",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        PrayerCalcMethod.entries.forEach { method ->
                            val selected = settings.prayerCalcMethod == method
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
                                    .clickable { onSelectMethod(method) }
                                    .testTag("prayer_method_${method.name}")
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = method.titleFa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (selected) colors.goldAccent else colors.textPrimary,
                                    modifier = Modifier.weight(1f)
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
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("انتخاب شهر برای افق شرعی") },
            text = {
                LazyColumn(
                    modifier = Modifier.height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(IRAN_CITIES) { city ->
                        val selected = city.id == uiState.selectedCity.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) PureGold.copy(alpha = 0.22f)
                                    else colors.glassSurfaceElevated.copy(alpha = 0.3f)
                                )
                                .clickable {
                                    onSelectCity(city.id)
                                    showCityDialog = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = city.nameFa,
                                style = MaterialTheme.typography.bodyLarge,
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
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) {
                    Text("بستن")
                }
            }
        )
    }
}
