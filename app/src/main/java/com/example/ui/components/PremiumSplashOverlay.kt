package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.animations.LocalReducedMotion
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PureGold
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.StarlightWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class FloatingStar(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val phase: Float
)

@Composable
fun PremiumSplashOverlay(
    visible: Boolean,
    onDismissEarly: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val logoScale = remember { Animatable(if (reducedMotion) 1f else 0.72f) }
    val titleAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(visible, reducedMotion) {
        if (visible) {
            if (reducedMotion) {
                logoScale.snapTo(1f)
                titleAlpha.snapTo(1f)
            } else {
                logoScale.snapTo(0.72f)
                titleAlpha.snapTo(0f)
                logoScale.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
                titleAlpha.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
            }
        }
    }

    val stars = remember {
        val rng = Random(2026)
        List(36) {
            FloatingStar(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radiusDp = 1.2f + rng.nextFloat() * 2.4f,
                phase = rng.nextFloat() * 2f * PI.toFloat()
            )
        }
    }

    val rayPhase = if (reducedMotion) {
        0.5f
    } else {
        val inf = rememberInfiniteTransition(label = "splash_ambient")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(7000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "splash_phase"
        )
        v
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(250)),
        exit = fadeOut(tween(520, easing = FastOutSlowInEasing)) +
            scaleOut(targetScale = 1.06f, animationSpec = tween(520))
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(MidnightNavy, DeepNavy, RoyalNavy, MidnightNavy)
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            // Soft Light Rays & Floating Twinkling Stars
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cx = w * 0.5f
                val cy = h * 0.39f

                // Soft volumetric golden light rays
                rotate(if (reducedMotion) 12f else rayPhase * 360f, pivot = Offset(cx, cy)) {
                    for (i in 0 until 10) {
                        rotate(i * 36f, pivot = Offset(cx, cy)) {
                            drawLine(
                                brush = Brush.verticalGradient(
                                    listOf(
                                        LuminousGold.copy(alpha = 0.20f),
                                        Color.Transparent
                                    ),
                                    startY = cy,
                                    endY = cy - h * 0.55f
                                ),
                                start = Offset(cx, cy),
                                end = Offset(cx, cy - h * 0.55f),
                                strokeWidth = 22.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                // Floating twinkling stars
                stars.forEach { star ->
                    val angle = rayPhase * 2f * PI.toFloat() + star.phase
                    val driftY = if (reducedMotion) 0f else sin(angle) * 8.dp.toPx()
                    val twinkle = if (reducedMotion) 0.7f else (0.35f + 0.65f * ((cos(angle * 2f) + 1f) / 2f))
                    val sx = star.xFrac * w
                    val sy = (star.yFrac * h + driftY).coerceIn(0f, h)
                    drawCircle(
                        color = LuminousGold.copy(alpha = twinkle * 0.85f),
                        radius = star.radiusDp.dp.toPx(),
                        center = Offset(sx, sy)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Animated App Logo + Golden Crescent Moon
                Box(
                    modifier = Modifier
                        .size(176.dp)
                        .scale(logoScale.value),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val cx = w / 2f
                        val cy = h / 2f

                        // Outer spiritual halo
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(
                                    LuminousGold.copy(alpha = 0.36f),
                                    PureGold.copy(alpha = 0.12f),
                                    Color.Transparent
                                )
                            ),
                            radius = w * 0.55f,
                            center = Offset(cx, cy)
                        )

                        // Golden Crescent Moon
                        val outerCircle = Path().apply {
                            addOval(
                                androidx.compose.ui.geometry.Rect(
                                    left = w * 0.14f,
                                    top = h * 0.14f,
                                    right = w * 0.86f,
                                    bottom = h * 0.86f
                                )
                            )
                        }
                        val innerCut = Path().apply {
                            addOval(
                                androidx.compose.ui.geometry.Rect(
                                    left = w * 0.30f,
                                    top = h * 0.10f,
                                    right = w * 0.96f,
                                    bottom = h * 0.76f
                                )
                            )
                        }
                        val crescent = Path.combine(
                            androidx.compose.ui.graphics.PathOperation.Difference,
                            outerCircle,
                            innerCut
                        )
                        drawPath(
                            path = crescent,
                            brush = Brush.linearGradient(
                                listOf(LuminousGold, PureGold, Color(0xFFB87C1E))
                            )
                        )

                        // Animated acoustic serenity wave arcs inside crescent
                        val waveAlpha = if (reducedMotion) 0.7f else (0.45f + 0.45f * sin(rayPhase * 4f * PI.toFloat()))
                        for (ring in 1..3) {
                            val r = w * (0.14f + ring * 0.08f)
                            drawArc(
                                color = LuminousGold.copy(alpha = (waveAlpha - ring * 0.12f).coerceIn(0.15f, 0.9f)),
                                startAngle = -45f,
                                sweepAngle = 90f,
                                useCenter = false,
                                topLeft = Offset(cx * 1.15f - r, cy * 0.95f - r),
                                size = Size(r * 2f, r * 2f),
                                style = Stroke(
                                    width = 2.4.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    pathEffect = if (ring == 3) PathEffect.dashPathEffect(floatArrayOf(10f, 8f)) else null
                                )
                            )
                        }

                        // Glowing star inside the crescent
                        val starCenter = Offset(w * 0.62f, h * 0.46f)
                        drawCircle(LuminousGold, radius = 5.5.dp.toPx(), center = starCenter)
                        drawCircle(LuminousGold.copy(alpha = 0.35f), radius = 12.dp.toPx(), center = starCenter)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = LuminousGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(titleAlpha.value)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.app_slogan),
                    style = MaterialTheme.typography.titleMedium,
                    color = StarlightWhite.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(titleAlpha.value)
                )

                Spacer(modifier = Modifier.height(38.dp))

                Box(
                    modifier = Modifier
                        .alpha(titleAlpha.value)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable(onClick = onDismissEarly)
                        .testTag("splash_skip_btn")
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "ورود به نوای آرامش",
                        style = MaterialTheme.typography.labelLarge,
                        color = LuminousGold
                    )
                }
            }
        }
    }
}
