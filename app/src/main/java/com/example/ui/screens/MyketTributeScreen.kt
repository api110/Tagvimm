package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.NavayeUiState
import com.example.ui.animations.GlassmorphicCard
import com.example.ui.animations.GoldenParticlesCanvas
import com.example.ui.animations.InteractiveGlowButton
import com.example.ui.animations.LiveHeartIcon
import com.example.ui.animations.LiveMyketLogo
import com.example.ui.animations.LocalReducedMotion
import com.example.ui.animations.StaggeredEntrance
import com.example.ui.theme.LocalNavayeColors
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.MyketCyan
import com.example.ui.theme.MyketTeal
import com.example.ui.theme.PureGold
import com.example.ui.theme.RoseHeart
import com.example.util.ExternalLinkHelper

@Composable
fun MyketTributeScreen(
    uiState: NavayeUiState,
    onActionProgress: () -> Unit,
    onOpenAdminSettings: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNavayeColors.current
    val reducedMotion = LocalReducedMotion.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val rayRotation = if (reducedMotion) {
        15f
    } else {
        val inf = rememberInfiniteTransition(label = "myket_golden_rays")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(22000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rays_angle"
        )
        v
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Tribute Emblem Card with Golden Light Rays & Particles
        item {
            StaggeredEntrance(index = 0) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    glowIntensity = 0.72f,
                    borderAccent = LuminousGold,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GoldenParticlesCanvas(
                            modifier = Modifier.matchParentSize(),
                            particleCount = 30,
                            tint = LuminousGold
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Official Myket Emblem + Rotating Golden Rays
                            Box(
                                modifier = Modifier.size(128.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            listOf(
                                                LuminousGold.copy(alpha = 0.30f),
                                                MyketCyan.copy(alpha = 0.14f),
                                                Color.Transparent
                                            )
                                        ),
                                        radius = size.minDimension * 0.52f
                                    )
                                    rotate(rayRotation, pivot = Offset(cx, cy)) {
                                        for (i in 0 until 12) {
                                            rotate(i * 30f, pivot = Offset(cx, cy)) {
                                                drawLine(
                                                    brush = Brush.verticalGradient(
                                                        listOf(
                                                            LuminousGold.copy(alpha = 0.35f),
                                                            Color.Transparent
                                                        ),
                                                        startY = cy,
                                                        endY = 0f
                                                    ),
                                                    start = Offset(cx, cy),
                                                    end = Offset(cx, 0f),
                                                    strokeWidth = 3.dp.toPx()
                                                )
                                            }
                                        }
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(CircleShape)
                                        .background(colors.glassSurface)
                                        .border(1.5.dp, LuminousGold.copy(alpha = 0.7f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    LiveMyketLogo(size = 64.dp)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(MyketTeal.copy(alpha = 0.16f))
                                    .border(1.dp, MyketCyan.copy(alpha = 0.5f), RoundedCornerShape(50))
                                    .padding(horizontal = 14.dp, vertical = 5.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Celebration,
                                        contentDescription = null,
                                        tint = LuminousGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "جشن انتشار رسمی در مایکت",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = LuminousGold
                                    )
                                }
                            }

                            Text(
                                text = stringResource(R.string.myket_tribute_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = colors.goldAccent,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = stringResource(R.string.myket_thank_you_message),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Special Release Celebration + Beating Heart & Golden Glow
        item {
            StaggeredEntrance(index = 1) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    glowIntensity = 0.5f,
                    borderAccent = PureGold
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(
                                            LuminousGold.copy(alpha = 0.35f),
                                            RoseHeart.copy(alpha = 0.16f),
                                            Color.Transparent
                                        )
                                    ),
                                    radius = size.minDimension * 0.55f
                                )
                            }
                            LiveHeartIcon(size = 38.dp, tint = RoseHeart, showHalo = true)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = LuminousGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "پیام ویژه انتشار در مایکت",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.goldAccent
                            )
                        }

                        Text(
                            text = stringResource(R.string.myket_release_celebration),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "پشتیبانی شما در مایکت انگیزه‌ای گرانبها برای افزودن نواهای تازه، بهبود تجربه کاربری و حفظ کیفیت ممتاز نوای آرامش است.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Clickable Action Card: Open App on Myket
        item {
            StaggeredEntrance(index = 2) {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    glowIntensity = 0.45f
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        InteractiveGlowButton(
                            onClick = {
                                onActionProgress()
                                ExternalLinkHelper.openWebUrl(
                                    context = context,
                                    url = uiState.settings.myketUrl,
                                    clipboard = clipboard,
                                    onFeedback = onShowMessage
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_myket_listing_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.myket_open_button),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        TextButton(
                            onClick = onOpenAdminSettings,
                            modifier = Modifier.testTag("myket_configure_url_btn")
                        ) {
                            Text(
                                text = "تنظیم نشانی مایکت توسط مدیر",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // Special Footer
        item {
            StaggeredEntrance(index = 3) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.myket_footer),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.goldAccent,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
