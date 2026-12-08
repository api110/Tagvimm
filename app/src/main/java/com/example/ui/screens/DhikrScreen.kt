package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DHIKR_PRESETS
import com.example.ui.NavayeUiState
import com.example.ui.animations.GlassmorphicCard
import com.example.ui.animations.LivePrayerCounterIcon
import com.example.ui.animations.LocalReducedMotion
import com.example.ui.animations.NavayeSprings
import com.example.ui.animations.StaggeredEntrance
import com.example.ui.theme.LocalNavayeColors
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PureGold
import com.example.ui.theme.SerenityTeal
import com.example.util.toPersianDigits
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DhikrScreen(
    uiState: NavayeUiState,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSelectPreset: (Int) -> Unit,
    onSelectTarget: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNavayeColors.current
    val reducedMotion = LocalReducedMotion.current
    val view = LocalView.current
    val settings = uiState.settings
    val preset = DHIKR_PRESETS.getOrElse(settings.selectedDhikrIndex) { DHIKR_PRESETS[0] }
    val target = settings.dhikrTarget
    val progress = if (target > 0) (settings.dhikrCount.toFloat() / target).coerceIn(0f, 1f) else 1f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = NavayeSprings.smooth,
        label = "dhikr_ring_progress"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) 0.94f else 1f,
        animationSpec = NavayeSprings.tactile,
        label = "tasbih_press"
    )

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
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LivePrayerCounterIcon(isActive = true, size = 34.dp)
                        Column {
                            Text(
                                text = "شمارنده دعا و ذکر",
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "مجموع کل: ${settings.dhikrTotalCount.toPersianDigits()} ذکر",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.goldAccent
                            )
                        }
                    }
                }
            }
        }

        // Dhikr Preset Selector
        item {
            StaggeredEntrance(index = 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DHIKR_PRESETS.forEachIndexed { index, item ->
                        val selected = index == settings.selectedDhikrIndex
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) PureGold else colors.glassSurface
                                )
                                .border(
                                    1.dp,
                                    if (selected) LuminousGold else colors.glassBorder,
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { onSelectPreset(index) }
                                .testTag("dhikr_preset_$index")
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = item.arabicText,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MidnightNavy else colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // Main Interactive Tasbih Orb
        item {
            StaggeredEntrance(index = 2) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    glowIntensity = 0.55f
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = preset.arabicText,
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.goldAccent,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = preset.persianMeaning,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )

                        // Interactive Counting Orb
                        Box(
                            modifier = Modifier
                                .size(230.dp)
                                .scale(buttonScale)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = ripple(color = LuminousGold)
                                ) {
                                    if (settings.hapticsEnabled) {
                                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                    }
                                    onIncrement()
                                }
                                .testTag("dhikr_increment_orb"),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 12.dp.toPx()
                                val inset = strokeWidth * 1.5f
                                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                                val topLeft = Offset(inset, inset)

                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(
                                            colors.goldAccent.copy(alpha = 0.22f),
                                            colors.glassSurface.copy(alpha = 0.6f)
                                        )
                                    ),
                                    radius = size.minDimension * 0.42f
                                )
                                drawArc(
                                    color = colors.glassBorder.copy(alpha = 0.3f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        listOf(PureGold, SerenityTeal, LuminousGold, PureGold)
                                    ),
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedProgress,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                                // Active glowing bead at tip
                                val angleRad = (-90.0 + 360.0 * animatedProgress) * PI / 180.0
                                val radius = arcSize.width / 2f
                                val cx = size.width / 2f + (radius * cos(angleRad)).toFloat()
                                val cy = size.height / 2f + (radius * sin(angleRad)).toFloat()
                                drawCircle(
                                    color = LuminousGold,
                                    radius = 8.dp.toPx(),
                                    center = Offset(cx, cy)
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AnimatedContent(
                                    targetState = settings.dhikrCount,
                                    transitionSpec = {
                                        (fadeIn() + scaleIn(initialScale = 0.85f)) togetherWith
                                            (fadeOut() + scaleOut(targetScale = 1.15f))
                                    },
                                    label = "count_anim"
                                ) { count ->
                                    Text(
                                        text = count.toPersianDigits(),
                                        fontSize = 46.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                }
                                Text(
                                    text = if (target > 0) "از ${target.toPersianDigits()}" else "شمارش آزاد",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.goldAccent
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "لمس کنید",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        // Target Selector + Reset
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(33, 99, 100, 0).forEach { goal ->
                                    val isGoalSelected = target == goal
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isGoalSelected) colors.goldAccent.copy(alpha = 0.25f)
                                                else colors.glassSurfaceElevated.copy(alpha = 0.4f)
                                            )
                                            .border(
                                                1.dp,
                                                if (isGoalSelected) colors.goldAccent else colors.glassBorder.copy(alpha = 0.3f),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { onSelectTarget(goal) }
                                            .testTag("dhikr_target_$goal")
                                            .padding(horizontal = 10.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = if (goal == 0) "آزاد" else goal.toPersianDigits(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isGoalSelected) colors.goldAccent else colors.textSecondary
                                        )
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = onReset,
                                modifier = Modifier.testTag("dhikr_reset_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "بازنشانی",
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = " بازنشانی",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
