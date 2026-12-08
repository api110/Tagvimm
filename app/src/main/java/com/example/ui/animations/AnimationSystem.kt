package com.example.ui.animations

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalNavayeColors
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PureGold
import com.example.ui.theme.WarmAmberGold
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

val LocalReducedMotion = staticCompositionLocalOf { false }

fun isSystemReducedMotion(context: Context): Boolean {
    return try {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        scale == 0f
    } catch (_: Exception) {
        false
    }
}

object NavayeSprings {
    val tactile = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
    val smooth = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )
}

private data class GoldenParticle(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val phaseOffset: Float,
    val baseAlpha: Float
)

@Composable
fun GoldenParticlesCanvas(
    modifier: Modifier = Modifier,
    particleCount: Int = 28,
    tint: Color = LuminousGold
) {
    val reducedMotion = LocalReducedMotion.current
    val particles = remember(particleCount) {
        val rng = Random(1100)
        List(particleCount) {
            GoldenParticle(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat(),
                radiusDp = 1.4f + rng.nextFloat() * 2.6f,
                speedFactor = 0.5f + rng.nextFloat() * 1.1f,
                phaseOffset = rng.nextFloat() * (2f * PI.toFloat()),
                baseAlpha = 0.18f + rng.nextFloat() * 0.48f
            )
        }
    }

    val progress = if (reducedMotion) {
        0.25f
    } else {
        val transition = rememberInfiniteTransition(label = "golden_particles")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "particles_phase"
        )
        anim
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        particles.forEach { p ->
            val angle = progress * 2f * PI.toFloat() * p.speedFactor + p.phaseOffset
            val driftX = if (reducedMotion) 0f else sin(angle) * 14.dp.toPx()
            val verticalShift = if (reducedMotion) 0f else ((progress * p.speedFactor) % 1f) * h
            val y = ((p.yFraction * h) - verticalShift + h) % h
            val x = (p.xFraction * w + driftX).coerceIn(0f, w)
            val twinkle = if (reducedMotion) 1f else (0.55f + 0.45f * cos(angle * 1.5f))
            val r = p.radiusDp.dp.toPx()
            val alpha = (p.baseAlpha * twinkle).coerceIn(0.05f, 0.75f)

            drawCircle(
                color = tint.copy(alpha = alpha * 0.35f),
                radius = r * 2.4f,
                center = Offset(x, y)
            )
            drawCircle(
                color = tint.copy(alpha = alpha),
                radius = r,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun NavayeAtmosphericBackground(
    modifier: Modifier = Modifier,
    showParticles: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalNavayeColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.backgroundStart,
                        colors.backgroundEnd,
                        colors.backgroundStart
                    )
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.goldSoftGlow.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.18f, size.height * 0.12f),
                        radius = size.width * 0.75f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x2638BDF8).copy(alpha = if (colors.isDark) 0.16f else 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.78f),
                        radius = size.width * 0.65f
                    )
                )
            }
    ) {
        if (showParticles) {
            GoldenParticlesCanvas(
                modifier = Modifier.fillMaxSize(),
                particleCount = 24,
                tint = colors.goldAccent
            )
        }
        content()
    }
}

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    glowIntensity: Float = 0.28f,
    borderAccent: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalNavayeColors.current
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null && !reducedMotion) 0.975f else 1f,
        animationSpec = NavayeSprings.tactile,
        label = "glass_card_scale"
    )

    val shimmerPhase = if (reducedMotion) {
        0.5f
    } else {
        val inf = rememberInfiniteTransition(label = "glass_shimmer")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(4200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "shimmer_alpha"
        )
        v
    }

    val effectiveBorderColor = (borderAccent ?: colors.goldAccent)
        .copy(alpha = (0.28f + glowIntensity * 0.45f * shimmerPhase).coerceIn(0.2f, 0.85f))

    val cardModifier = modifier
        .scale(scale)
        .clip(shape)
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = colors.goldAccent),
                    onClick = onClick
                )
            } else {
                Modifier
            }
        )

    Surface(
        modifier = cardModifier,
        shape = shape,
        color = colors.glassSurface,
        border = BorderStroke(1.2.dp, effectiveBorderColor),
        tonalElevation = 4.dp,
        shadowElevation = if (colors.isDark) 8.dp else 4.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            colors.glassSurfaceElevated.copy(alpha = 0.55f),
                            colors.glassSurface.copy(alpha = 0.92f)
                        )
                    )
                )
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun InteractiveGlowButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minHeight: Dp = 52.dp,
    containerBrush: Brush = Brush.horizontalGradient(
        listOf(WarmAmberGold, PureGold, LuminousGold)
    ),
    contentColor: Color = Color(0xFF091224),
    content: @Composable RowScope.() -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) 0.96f else 1f,
        animationSpec = NavayeSprings.tactile,
        label = "glow_button_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .heightIn(min = minHeight)
            .clip(RoundedCornerShape(18.dp))
            .background(containerBrush)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides contentColor
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val visible = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            visible.snapTo(1f)
        } else {
            delay((index * 55L).coerceAtMost(350L))
            visible.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        }
    }

    AnimatedVisibility(
        visible = visible.value > 0.05f || reducedMotion,
        modifier = modifier,
        enter = if (reducedMotion) {
            fadeIn(tween(1))
        } else {
            fadeIn(tween(340)) + slideInVertically(
                animationSpec = tween(340, easing = FastOutSlowInEasing),
                initialOffsetY = { it / 8 }
            )
        }
    ) {
        content()
    }
}
