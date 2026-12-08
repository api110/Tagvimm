package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.NavayeUiState
import com.example.ui.animations.GlassmorphicCard
import com.example.ui.animations.InteractiveGlowButton
import com.example.ui.animations.LiveCalendarIcon
import com.example.ui.animations.StaggeredEntrance
import com.example.ui.theme.LocalNavayeColors
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PureGold
import com.example.ui.theme.RoseHeart
import com.example.ui.theme.SerenityTeal
import com.example.util.HijriDate
import com.example.util.JalaliDate
import com.example.util.OccasionType
import com.example.util.SpiritualOccasions
import com.example.util.toPersianDigits

@Composable
fun CalendarScreen(
    uiState: NavayeUiState,
    onSelectDay: (Int, Int, Int) -> Unit,
    onChangeMonth: (Int) -> Unit,
    onGoToDhikr: () -> Unit,
    onGoToPrayerTimes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNavayeColors.current
    val year = uiState.selectedJalaliYear
    val month = uiState.selectedJalaliMonth
    val selectedDay = uiState.selectedJalaliDay
    val today = uiState.todayJalali
    val hijriOffset = uiState.settings.hijriOffsetDays
    val monthName = JalaliDate.MONTH_NAMES[(month - 1).coerceIn(0, 11)]
    val daysInMonth = JalaliDate.daysInMonth(year, month)
    val startOffset = JalaliDate.firstWeekdayOfMonth(year, month)
    val gregorian = JalaliDate.toGregorian(year, month, selectedDay)
    val selectedJalali = JalaliDate(year, month, selectedDay)
    val selectedHijri = uiState.selectedHijri
    val occasions = uiState.selectedOccasions
    val selectedInsight = SpiritualOccasions.getInsightForDay(month, selectedDay)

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
                    LiveCalendarIcon(isActive = true, size = 34.dp)
                    Column {
                        Text(
                            text = "تقویم همنوای نوای آرامش",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "همنوایی تاریخ شمسی، قمری و میلادی با مناسبت‌های رسمی و معنوی",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }

        item {
            StaggeredEntrance(index = 1) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Month Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { onChangeMonth(-1) },
                                modifier = Modifier.testTag("calendar_prev_month_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "ماه قبل",
                                    tint = colors.goldAccent
                                )
                            }

                            AnimatedContent(
                                targetState = "$monthName ${year.toPersianDigits()}",
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "month_title"
                            ) { label ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.goldAccent
                                    )
                                    Text(
                                        text = "${selectedHijri.monthName} ${selectedHijri.year.toPersianDigits()} قمری",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SerenityTeal
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onChangeMonth(1) },
                                modifier = Modifier.testTag("calendar_next_month_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = "ماه بعد",
                                    tint = colors.goldAccent
                                )
                            }
                        }

                        // Weekday headers
                        Row(modifier = Modifier.fillMaxWidth()) {
                            JalaliDate.WEEKDAY_NAMES_SHORT.forEach { dayName ->
                                Text(
                                    text = dayName,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        // Month Grid with Harmonized Occasion Indicators
                        val totalCells = startOffset + daysInMonth
                        val rows = (totalCells + 6) / 7
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (r in 0 until rows) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (c in 0 until 7) {
                                        val index = r * 7 + c
                                        val dayNum = index - startOffset + 1
                                        if (dayNum in 1..daysInMonth) {
                                            val cellJalali = JalaliDate(year, month, dayNum)
                                            val cellHijri = HijriDate.fromJalali(year, month, dayNum, hijriOffset)
                                            val cellOccasions = SpiritualOccasions.getOccasionsForDate(cellJalali, cellHijri)
                                            val hasHoliday = cellOccasions.any { it.isHoliday }
                                            val hasOccasion = cellOccasions.isNotEmpty()
                                            val isSelected = dayNum == selectedDay
                                            val isToday = year == today.year && month == today.month && dayNum == today.day
                                            val isFriday = c == 6

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            isSelected -> PureGold
                                                            isToday -> colors.goldAccent.copy(alpha = 0.16f)
                                                            else -> Color.Transparent
                                                        }
                                                    )
                                                    .then(
                                                        if (isToday && !isSelected) {
                                                            Modifier.border(1.2.dp, LuminousGold, CircleShape)
                                                        } else {
                                                            Modifier
                                                        }
                                                    )
                                                    .clickable { onSelectDay(year, month, dayNum) }
                                                    .testTag("calendar_day_$dayNum"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Text(
                                                        text = dayNum.toPersianDigits(),
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                        color = when {
                                                            isSelected -> MidnightNavy
                                                            isFriday || hasHoliday -> RoseHeart
                                                            else -> colors.textPrimary
                                                        }
                                                    )
                                                    if (hasOccasion) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    when {
                                                                        isSelected -> MidnightNavy
                                                                        hasHoliday -> RoseHeart
                                                                        else -> SerenityTeal
                                                                    }
                                                                )
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        // Synchronized 3-Calendar Bar (Solar / Lunar / Gregorian)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.glassSurfaceElevated.copy(alpha = 0.35f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "شمسی: ${selectedJalali.formatFullPersian()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.goldAccent
                                )
                                Text(
                                    text = "امروز",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.goldAccent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.goldAccent.copy(alpha = 0.16f))
                                        .clickable { onSelectDay(today.year, today.month, today.day) }
                                        .testTag("calendar_jump_today_btn")
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "قمری: ${selectedHijri.formatFullPersian()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SerenityTeal
                                )
                                Text(
                                    text = "میلادی: ${JalaliDate.formatGregorianFa(gregorian.first, gregorian.second, gregorian.third)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Harmonized Occasions Card for Selected Date
        item {
            StaggeredEntrance(index = 2) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    glowIntensity = if (occasions.isNotEmpty()) 0.52f else 0.25f
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EventAvailable,
                                contentDescription = null,
                                tint = colors.goldAccent
                            )
                            Text(
                                text = "مناسبت‌های همنوا‌شده این روز",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.goldAccent
                            )
                        }

                        if (occasions.isEmpty()) {
                            Text(
                                text = "در تقویم شمسی و قمری، برای این روز مناسبت رسمی ثبت نشده است؛ روزی آرام و پربرکت برایتان آرزومندیم.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        } else {
                            occasions.forEach { occasion ->
                                val badgeColor = if (occasion.type == OccasionType.LUNAR) SerenityTeal else PureGold
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(badgeColor.copy(alpha = 0.12f))
                                        .border(1.dp, badgeColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = occasion.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (occasion.isHoliday) RoseHeart else colors.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(badgeColor.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = occasion.type.labelFa,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = badgeColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily Reflection + Shortcuts
        item {
            StaggeredEntrance(index = 3) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "${selectedDay.toPersianDigits()} $monthName • ${selectedInsight.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.goldAccent
                        )
                        Text(
                            text = selectedInsight.reflection,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(SerenityTeal.copy(alpha = 0.12f))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "ذکر پیشنهادی: ${selectedInsight.recommendedDhikr}",
                                style = MaterialTheme.typography.labelLarge,
                                color = SerenityTeal
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            InteractiveGlowButton(
                                onClick = onGoToDhikr,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("calendar_open_dhikr_btn")
                            ) {
                                Text(
                                    text = "شمارنده دعا",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            OutlinedButton(
                                onClick = onGoToPrayerTimes,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("calendar_open_prayers_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mosque,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(" اوقات شرعی", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
