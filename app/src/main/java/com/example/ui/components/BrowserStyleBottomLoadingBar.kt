package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.animations.LocalReducedMotion
import com.example.ui.animations.SpiritualMascotBadge
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PureGold
import com.example.ui.theme.SerenityTeal
import kotlin.math.roundToInt

/**
 * Browser-style advanced bottom loading indicator fixed at the bottom of the screen.
 * Shows a glowing navy-and-gold progress line and an animated spiritual mascot walking
 * along the top of the bar holding a "نوای آرامش" sign.
 */
@Composable
fun BrowserStyleBottomLoadingBar(
    isVisible: Boolean,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val smoothProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(
            durationMillis = if (reducedMotion) 80 else 240,
            easing = FastOutSlowInEasing
        ),
        label = "browser_bar_progress"
    )

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(140)),
        exit = fadeOut(tween(300)),
        modifier = modifier.testTag("bottom_loading_bar")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, DeepNavy.copy(alpha = 0.88f))
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val maxPx = constraints.maxWidth.toFloat()
                    val mascotTravelPx = (maxPx - 210f).coerceAtLeast(0f) * smoothProgress

                    SpiritualMascotBadge(
                        isMoving = smoothProgress < 0.99f,
                        modifier = Modifier.offset {
                            IntOffset(x = mascotTravelPx.roundToInt(), y = 0)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                // Glowing progress track
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.12f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(smoothProgress.coerceAtLeast(0.04f))
                            .height(4.5.dp)
                            .clip(RoundedCornerShape(50))
                            .shadow(6.dp, RoundedCornerShape(50), ambientColor = LuminousGold, spotColor = LuminousGold)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(PureGold, LuminousGold, SerenityTeal)
                                )
                            )
                    )
                }
            }
        }
    }
}
