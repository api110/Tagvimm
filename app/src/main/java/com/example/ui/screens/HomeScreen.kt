package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundscapeTrack
import com.example.ui.NavayeUiState
import com.example.ui.animations.GlassmorphicCard
import com.example.ui.animations.InteractiveGlowButton
import com.example.ui.animations.LiveBellIcon
import com.example.ui.animations.LiveCalendarIcon
import com.example.ui.animations.LiveEitaaLogo
import com.example.ui.animations.LiveHeartIcon
import com.example.ui.animations.LiveMyketLogo
import com.example.ui.animations.LivePrayerCounterIcon
import com.example.ui.animations.LiveSettingsIcon
import com.example.ui.animations.LocalReducedMotion
import com.example.ui.animations.StaggeredEntrance
import com.example.ui.theme.LocalNavayeColors
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PureGold
import com.example.ui.theme.SerenityTeal
import com.example.util.JalaliDate
import com.example.util.toPersianDigits
import java.util.Calendar

@Composable
fun HomeScreen(
    uiState: NavayeUiState,
    onNavigate: (String) -> Unit,
    onToggleSoundscape: (SoundscapeTrack) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onRefreshDailyNotification: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNavayeColors.current
    val clipboard = LocalClipboardManager.current
    val today = uiState.todayJalali
    val todayHijri = uiState.todayHijri
    val weekdayName = JalaliDate.WEEKDAY_NAMES_FULL[JalaliDate.todayWeekdayIndex()]
    val cal = Calendar.getInstance()
    val gregorianFa = JalaliDate.formatGregorianFa(
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )
    val nextAdhan = uiState.nextAdhanInfo

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner Card with Circular Solar Day Badge & 3-Calendar Harmony
        item {
            StaggeredEntrance(index = 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .height(225.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .border(1.2.dp, colors.goldAccent.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.serenity_hero_banner_1796641026102),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x55070F1F),
                                        Color(0xD9070F1F)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        // Circular Solar Hijri Day Medallion
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(MidnightNavy.copy(alpha = 0.85f))
                                .border(2.dp, LuminousGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = today.day.toPersianDigits(),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LuminousGold
                                )
                                Text(
                                    text = today.monthName,
                                    fontSize = 10.sp,
                                    color = Color.White
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.align(Alignment.BottomStart),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PureGold.copy(alpha = 0.22f))
                                    .border(0.8.dp, LuminousGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "$weekdayName ${today.formatFullPersian()}  •  ${todayHijri.formatFullPersian()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LuminousGold
                                )
                            }
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Text(
                                text = "میلادی: $gregorianFa • ${stringResource(R.string.app_slogan)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE2E8F0)
                            )
                        }
                    }
                }
            }
        }

        // Daily Circular-Date Notification Prompt / Status + Next Adhan Live Card
        item {
            StaggeredEntrance(index = 1) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    glowIntensity = 0.48f,
                    borderAccent = LuminousGold
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Next Adhan row (clickable to Prayer Times)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.glassSurfaceElevated.copy(alpha = 0.42f))
                                .clickable { onNavigate("prayer_times") }
                                .testTag("home_prayer_times_card")
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mosque,
                                    contentDescription = null,
                                    tint = colors.goldAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column {
                                    Text(
                                        text = "${nextAdhan.key.titleFa} (${uiState.selectedCity.nameFa}): ${nextAdhan.timeTextFa}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "باقی‌مانده: ${nextAdhan.remainingTextFa}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SerenityTeal
                                    )
                                }
                            }
                            Text(
                                text = "اوقات شرعی",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.goldAccent
                            )
                        }

                        // Notification Permission & Daily Circular Date Notification Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.goldAccent.copy(alpha = 0.12f))
                                .border(1.dp, colors.goldAccent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = colors.goldAccent
                                )
                                Column {
                                    Text(
                                        text = if (uiState.hasNotificationPermission) {
                                            "اعلان تاریخ شمسی، قمری و میلادی فعال است"
                                        } else {
                                            "مجوز نمایش تاریخ روز در پنل اعلان"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "نشان دایره‌ای تاریخ شمسی (${today.day.toPersianDigits()}) در نوار اعلان",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            InteractiveGlowButton(
                                onClick = {
                                    if (uiState.hasNotificationPermission) {
                                        onRefreshDailyNotification()
                                        onShowMessage("اعلان تاریخ روز به‌روزرسانی شد")
                                    } else {
                                        onRequestNotificationPermission()
                                    }
                                },
                                minHeight = 40.dp,
                                modifier = Modifier.testTag("home_notification_action_btn")
                            ) {
                                Text(
                                    text = if (uiState.hasNotificationPermission) "به‌روزرسانی" else "اجازه اعلان",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Ambient Soundscape Player
        item {
            StaggeredEntrance(index = 2) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    glowIntensity = if (uiState.activeSoundscape != null) 0.7f else 0.25f
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                    imageVector = Icons.Rounded.Spa,
                                    contentDescription = null,
                                    tint = colors.goldAccent
                                )
                                Text(
                                    text = "نوای آرامش‌بخش لحظه",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                            }
                            if (uiState.activeSoundscape != null) {
                                AnimatedEqualizerBars(tint = colors.goldAccent)
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SoundscapeTrack.entries.forEach { track ->
                                val isPlaying = uiState.activeSoundscape == track
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (isPlaying) colors.goldAccent.copy(alpha = 0.16f)
                                            else colors.glassSurfaceElevated.copy(alpha = 0.35f)
                                        )
                                        .border(
                                            1.dp,
                                            if (isPlaying) colors.goldAccent.copy(alpha = 0.7f)
                                            else colors.glassBorder.copy(alpha = 0.25f),
                                            RoundedCornerShape(16.dp)
                                        )
                                        .clickable { onToggleSoundscape(track) }
                                        .testTag("soundscape_${track.id}")
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.titleFa,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isPlaying) colors.goldAccent else colors.textPrimary
                                        )
                                        Text(
                                            text = track.subtitleFa,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(if (isPlaying) PureGold else colors.glassSurface),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (isPlaying) "توقف" else "پخش",
                                            tint = if (isPlaying) MidnightNavy else colors.goldAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily Reflection & Dhikr Highlight
        item {
            StaggeredEntrance(index = 3) {
                val insight = uiState.todayInsight
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LiveHeartIcon(size = 24.dp, showHalo = false)
                                Text(
                                    text = insight.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.goldAccent
                                )
                            }
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString("${insight.reflection}\n${insight.recommendedDhikr}"))
                                    onShowMessage("پیام آرامش امروز در حافظه کپی شد")
                                },
                                modifier = Modifier.testTag("copy_daily_insight_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.action_copy),
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = insight.reflection,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = insight.recommendedDhikr,
                                style = MaterialTheme.typography.labelLarge,
                                color = SerenityTeal,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            InteractiveGlowButton(
                                onClick = { onNavigate("dhikr") },
                                minHeight = 42.dp,
                                modifier = Modifier.testTag("home_go_dhikr_btn")
                            ) {
                                Text(
                                    text = "شمارنده دعا (${uiState.settings.dhikrCount.toPersianDigits()})",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Navigation Feature Grid
        item {
            StaggeredEntrance(index = 4) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "بخش‌های نوای آرامش",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickFeatureCard(
                            title = "اوقات شرعی و اذان",
                            subtitle = "${nextAdhan.key.titleFa} ${nextAdhan.timeTextFa}",
                            onClick = { onNavigate("prayer_times") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_prayer_times_card"),
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Mosque,
                                    contentDescription = null,
                                    tint = colors.goldAccent,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        )
                        QuickFeatureCard(
                            title = "تقویم و مناسبت‌ها",
                            subtitle = "${today.monthName} • ${todayHijri.monthName}",
                            onClick = { onNavigate("calendar") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_calendar_card"),
                            icon = { LiveCalendarIcon(isActive = true, size = 34.dp) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickFeatureCard(
                            title = "قدردانی از مایکت",
                            subtitle = "همراه انتشار برنامه",
                            onClick = { onNavigate("myket") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_myket_card"),
                            icon = { LiveMyketLogo(size = 36.dp) }
                        )
                        QuickFeatureCard(
                            title = "تماس با ما",
                            subtitle = "ایتا، کانال و ایمیل",
                            onClick = { onNavigate("contact") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_contact_card"),
                            icon = { LiveEitaaLogo(size = 36.dp) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickFeatureCard(
                            title = "یادآورهای آرامش",
                            subtitle = "${uiState.settings.reminders.count { it.enabled }.toPersianDigits()} یادآور فعال",
                            onClick = { onNavigate("reminders") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_reminders_card"),
                            icon = { LiveBellIcon(hasActiveReminders = true, size = 34.dp) }
                        )
                        QuickFeatureCard(
                            title = "شمارنده دعا",
                            subtitle = "مجموع: ${uiState.settings.dhikrTotalCount.toPersianDigits()}",
                            onClick = { onNavigate("dhikr") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_dhikr_card"),
                            icon = { LivePrayerCounterIcon(isActive = true, size = 34.dp) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickFeatureCard(
                            title = "تنظیمات و مدیریت",
                            subtitle = "اعلان، تم، اسپلش و مایکت",
                            onClick = { onNavigate("settings") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_settings_card"),
                            icon = { LiveSettingsIcon(isActive = true, size = 34.dp) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickFeatureCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    val colors = LocalNavayeColors.current
    GlassmorphicCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            icon()
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AnimatedEqualizerBars(tint: Color) {
    val reducedMotion = LocalReducedMotion.current
    val phase = if (reducedMotion) {
        0.5f
    } else {
        val inf = rememberInfiniteTransition(label = "eq")
        val v by inf.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(550, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "eq_bar"
        )
        v
    }
    Canvas(modifier = Modifier.size(width = 24.dp, height = 18.dp)) {
        val barW = size.width / 5f
        val heights = listOf(0.45f + 0.5f * phase, 1.0f - 0.45f * phase, 0.35f + 0.6f * phase)
        heights.forEachIndexed { i, hFrac ->
            val bh = size.height * hFrac
            drawRoundRect(
                color = tint,
                topLeft = Offset(i * barW * 1.7f, size.height - bh),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}
