package com.example.ui.animations

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EitaaAmber
import com.example.ui.theme.EitaaOrange
import com.example.ui.theme.LocalNavayeColors
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.MyketCyan
import com.example.ui.theme.MyketTeal
import com.example.ui.theme.PureGold
import com.example.ui.theme.RoseHeart
import com.example.ui.theme.VazirmatnFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiveHomeIcon(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalNavayeColors.current.goldAccent
) {
    val reducedMotion = LocalReducedMotion.current
    val glowPulse = if (reducedMotion || !isActive) {
        if (isActive) 0.7f else 0.25f
    } else {
        val inf = rememberInfiniteTransition(label = "home_glow")
        val v by inf.animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "home_pulse"
        )
        v
    }

    val activeScale by animateFloatAsState(
        targetValue = if (isActive) 1.12f else 1f,
        animationSpec = NavayeSprings.tactile,
        label = "home_scale"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        scale(activeScale) {
            if (isActive) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(tint.copy(alpha = 0.35f * glowPulse), Color.Transparent)
                    ),
                    radius = w * 0.65f,
                    center = Offset(w * 0.5f, h * 0.55f)
                )
            }
            val roofPath = Path().apply {
                moveTo(w * 0.5f, h * 0.14f)
                lineTo(w * 0.14f, h * 0.46f)
                lineTo(w * 0.24f, h * 0.46f)
                lineTo(w * 0.24f, h * 0.84f)
                lineTo(w * 0.76f, h * 0.84f)
                lineTo(w * 0.76f, h * 0.46f)
                lineTo(w * 0.86f, h * 0.46f)
                close()
            }
            if (isActive) {
                drawPath(roofPath, color = tint.copy(alpha = 0.2f))
            }
            drawPath(
                path = roofPath,
                color = tint,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Warm hearth arch inside
            drawRoundRect(
                color = tint.copy(alpha = if (isActive) glowPulse else 0.6f),
                topLeft = Offset(w * 0.41f, h * 0.54f),
                size = Size(w * 0.18f, h * 0.30f),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
            )
        }
    }
}

@Composable
fun LiveCalendarIcon(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalNavayeColors.current.goldAccent
) {
    val reducedMotion = LocalReducedMotion.current
    val curlProgress = if (reducedMotion) {
        0.2f
    } else {
        val inf = rememberInfiniteTransition(label = "calendar_flip")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 3600
                    0f at 0
                    0f at 2200
                    1f at 2900 using FastOutSlowInEasing
                    0f at 3600
                },
                repeatMode = RepeatMode.Restart
            ),
            label = "page_curl"
        )
        v
    }

    val activeScale by animateFloatAsState(
        targetValue = if (isActive) 1.1f else 1f,
        animationSpec = NavayeSprings.tactile,
        label = "cal_scale"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        scale(activeScale) {
            val strokeW = 1.9.dp.toPx()
            // Rings
            drawLine(tint, Offset(w * 0.34f, h * 0.12f), Offset(w * 0.34f, h * 0.26f), strokeW, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.66f, h * 0.12f), Offset(w * 0.66f, h * 0.26f), strokeW, StrokeCap.Round)

            // Outer frame
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.16f, h * 0.21f),
                size = Size(w * 0.68f, h * 0.65f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                style = Stroke(width = strokeW)
            )
            // Header bar
            drawLine(tint, Offset(w * 0.16f, h * 0.38f), Offset(w * 0.84f, h * 0.38f), strokeW * 0.9f)

            // Animated page curl corner at bottom-right
            val curlSize = w * (0.14f + 0.12f * curlProgress)
            val cornerPath = Path().apply {
                moveTo(w * 0.84f - curlSize, h * 0.86f)
                lineTo(w * 0.84f - curlSize * 0.2f, h * 0.86f - curlSize)
                lineTo(w * 0.84f, h * 0.86f - curlSize * 0.2f)
                close()
            }
            drawPath(cornerPath, color = tint.copy(alpha = 0.45f + 0.4f * curlProgress))

            // Day dots
            val dotR = 1.4.dp.toPx()
            drawCircle(tint, dotR, Offset(w * 0.36f, h * 0.54f))
            drawCircle(tint, dotR, Offset(w * 0.50f, h * 0.54f))
            drawCircle(tint, dotR, Offset(w * 0.64f, h * 0.54f))
            drawCircle(tint, dotR * 1.25f, Offset(w * 0.36f, h * 0.70f))
        }
    }
}

@Composable
fun LivePrayerCounterIcon(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalNavayeColors.current.goldAccent
) {
    val reducedMotion = LocalReducedMotion.current
    val rotation = if (reducedMotion) {
        0f
    } else {
        val inf = rememberInfiniteTransition(label = "tasbih_spin")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(if (isActive) 8000 else 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bead_rot"
        )
        v
    }

    val activeScale by animateFloatAsState(
        targetValue = if (isActive) 1.12f else 1f,
        animationSpec = NavayeSprings.tactile,
        label = "tasbih_scale"
    )

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val ringR = this.size.minDimension * 0.33f
        scale(activeScale) {
            rotate(rotation, pivot = Offset(cx, cy)) {
                val beadCount = 9
                for (i in 0 until beadCount) {
                    val angle = (2.0 * PI * i) / beadCount
                    val bx = cx + (ringR * cos(angle)).toFloat()
                    val by = cy + (ringR * sin(angle)).toFloat()
                    val beadR = if (i == 0) 2.5.dp.toPx() else 1.8.dp.toPx()
                    drawCircle(
                        color = if (i == 0) LuminousGold else tint.copy(alpha = 0.85f),
                        radius = beadR,
                        center = Offset(bx, by)
                    )
                }
            }
            drawCircle(
                color = tint.copy(alpha = if (isActive) 0.9f else 0.5f),
                radius = 2.6.dp.toPx(),
                center = Offset(cx, cy)
            )
        }
    }
}

@Composable
fun LiveHeartIcon(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    tint: Color = RoseHeart,
    showHalo: Boolean = true
) {
    val reducedMotion = LocalReducedMotion.current
    val beat = if (reducedMotion) {
        1f
    } else {
        val inf = rememberInfiniteTransition(label = "heartbeat")
        val v by inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 1500
                    1.00f at 0
                    1.18f at 180
                    1.02f at 340
                    1.14f at 500
                    1.00f at 780
                    1.00f at 1500
                },
                repeatMode = RepeatMode.Restart
            ),
            label = "heart_scale"
        )
        v
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        if (showHalo) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        tint.copy(alpha = 0.35f * (beat - 0.8f).coerceIn(0.2f, 0.5f)),
                        Color.Transparent
                    )
                ),
                radius = w * 0.72f * beat,
                center = Offset(w / 2f, h / 2f)
            )
        }
        scale(beat) {
            val heartPath = Path().apply {
                moveTo(w * 0.5f, h * 0.84f)
                cubicTo(w * 0.12f, h * 0.60f, w * 0.08f, h * 0.28f, w * 0.31f, h * 0.21f)
                cubicTo(w * 0.43f, h * 0.17f, w * 0.5f, h * 0.28f, w * 0.5f, h * 0.33f)
                cubicTo(w * 0.5f, h * 0.28f, w * 0.57f, h * 0.17f, w * 0.69f, h * 0.21f)
                cubicTo(w * 0.92f, h * 0.28f, w * 0.88f, h * 0.60f, w * 0.5f, h * 0.84f)
                close()
            }
            drawPath(
                path = heartPath,
                brush = Brush.verticalGradient(
                    listOf(tint, tint.copy(alpha = 0.75f))
                )
            )
        }
    }
}

@Composable
fun LiveSettingsIcon(
    isActive: Boolean = false,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalNavayeColors.current.goldAccent
) {
    val reducedMotion = LocalReducedMotion.current
    val rotation = if (reducedMotion) {
        0f
    } else {
        val inf = rememberInfiniteTransition(label = "gear_rotate")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(if (isActive) 5500 else 11000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "gear_angle"
        )
        v
    }

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val rOuter = this.size.minDimension * 0.38f
        val rInner = this.size.minDimension * 0.16f
        rotate(rotation, pivot = Offset(cx, cy)) {
            drawCircle(
                color = tint,
                radius = rOuter * 0.76f,
                center = Offset(cx, cy),
                style = Stroke(width = 2.1.dp.toPx())
            )
            for (i in 0 until 8) {
                val angle = i * 45.0 * PI / 180.0
                val x1 = cx + (rOuter * 0.78f * cos(angle)).toFloat()
                val y1 = cy + (rOuter * 0.78f * sin(angle)).toFloat()
                val x2 = cx + (rOuter * 1.05f * cos(angle)).toFloat()
                val y2 = cy + (rOuter * 1.05f * sin(angle)).toFloat()
                drawLine(tint, Offset(x1, y1), Offset(x2, y2), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
            }
            drawCircle(
                color = tint,
                radius = rInner,
                center = Offset(cx, cy),
                style = Stroke(width = 1.8.dp.toPx())
            )
        }
    }
}

@Composable
fun LiveBellIcon(
    hasActiveReminders: Boolean = true,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalNavayeColors.current.goldAccent
) {
    val reducedMotion = LocalReducedMotion.current
    val swingAngle = if (reducedMotion || !hasActiveReminders) {
        0f
    } else {
        val inf = rememberInfiniteTransition(label = "bell_swing")
        val v by inf.animateFloat(
            initialValue = -10f,
            targetValue = 10f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 2800
                    0f at 0
                    11f at 220
                    -10f at 440
                    7f at 660
                    -5f at 880
                    0f at 1120
                    0f at 2800
                },
                repeatMode = RepeatMode.Restart
            ),
            label = "bell_angle"
        )
        v
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        rotate(swingAngle, pivot = Offset(w * 0.5f, h * 0.16f)) {
            val bellPath = Path().apply {
                moveTo(w * 0.5f, h * 0.18f)
                cubicTo(w * 0.30f, h * 0.18f, w * 0.25f, h * 0.38f, w * 0.25f, h * 0.56f)
                lineTo(w * 0.16f, h * 0.72f)
                lineTo(w * 0.84f, h * 0.72f)
                lineTo(w * 0.75f, h * 0.56f)
                cubicTo(w * 0.75f, h * 0.38f, w * 0.70f, h * 0.18f, w * 0.5f, h * 0.18f)
                close()
            }
            drawPath(
                path = bellPath,
                color = tint.copy(alpha = 0.18f)
            )
            drawPath(
                path = bellPath,
                color = tint,
                style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawCircle(tint, radius = 1.8.dp.toPx(), center = Offset(w * 0.5f, h * 0.14f))
            drawCircle(tint, radius = 2.3.dp.toPx(), center = Offset(w * 0.5f, h * 0.80f))
        }
    }
}

/**
 * Authentic Eitaa Logo (rounded orange-amber badge with stylized white crescent-alef curve)
 * Strictly NOT Telegram's paper-plane icon.
 */
@Composable
fun LiveEitaaLogo(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val reducedMotion = LocalReducedMotion.current
    val pulse = if (reducedMotion) {
        0.5f
    } else {
        val inf = rememberInfiniteTransition(label = "eitaa_pulse")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "eitaa_glow"
        )
        v
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Subtle ambient orange pulse halo
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    EitaaAmber.copy(alpha = 0.22f + 0.20f * pulse),
                    Color.Transparent
                )
            ),
            radius = w * 0.62f,
            center = Offset(w / 2f, h / 2f)
        )
        // Eitaa rounded badge
        drawRoundRect(
            brush = Brush.linearGradient(listOf(EitaaOrange, EitaaAmber)),
            topLeft = Offset(w * 0.10f, h * 0.10f),
            size = Size(w * 0.80f, h * 0.80f),
            cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
        )
        // Authentic Eitaa stylized white wave/crescent calligraphy mark ("ا" + ascending stroke)
        val eitaaWave = Path().apply {
            moveTo(w * 0.34f, h * 0.65f)
            cubicTo(w * 0.28f, h * 0.44f, w * 0.44f, h * 0.28f, w * 0.65f, h * 0.30f)
            cubicTo(w * 0.54f, h * 0.38f, w * 0.46f, h * 0.47f, w * 0.50f, h * 0.56f)
            cubicTo(w * 0.54f, h * 0.64f, w * 0.66f, h * 0.60f, w * 0.71f, h * 0.48f)
            cubicTo(w * 0.70f, h * 0.68f, w * 0.46f, h * 0.76f, w * 0.34f, h * 0.65f)
            close()
        }
        drawPath(path = eitaaWave, color = Color.White)
        // Small upper dot/spark characteristic of stylized Persian calligraphy
        drawCircle(
            color = Color.White,
            radius = w * 0.055f,
            center = Offset(w * 0.56f, h * 0.38f)
        )
    }
}

/**
 * Official Myket-inspired geometric emblem (faceted teal-cyan market/play badge)
 */
@Composable
fun LiveMyketLogo(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    val reducedMotion = LocalReducedMotion.current
    val glow = if (reducedMotion) {
        0.5f
    } else {
        val inf = rememberInfiniteTransition(label = "myket_shimmer")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "myket_pulse"
        )
        v
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(
            brush = Brush.radialGradient(
                listOf(MyketCyan.copy(alpha = 0.28f + 0.18f * glow), Color.Transparent)
            ),
            radius = w * 0.64f,
            center = Offset(w / 2f, h / 2f)
        )
        // Outer rounded shield/bag silhouette
        drawRoundRect(
            brush = Brush.linearGradient(listOf(MyketTeal, MyketCyan)),
            topLeft = Offset(w * 0.12f, h * 0.18f),
            size = Size(w * 0.76f, h * 0.70f),
            cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
        )
        // Top handle arc
        drawArc(
            color = LuminousGold,
            startAngle = 190f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(w * 0.32f, h * 0.06f),
            size = Size(w * 0.36f, h * 0.26f),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
        // Crisp faceted Myket triangle/M emblem inside
        val playTriangle = Path().apply {
            moveTo(w * 0.40f, h * 0.36f)
            lineTo(w * 0.68f, h * 0.53f)
            lineTo(w * 0.40f, h * 0.70f)
            close()
        }
        drawPath(playTriangle, color = Color.White)
    }
}

/**
 * Miniature animated spiritual mascot with a tiny "نوای آرامش" sign for the bottom loading bar
 */
@Composable
fun SpiritualMascotBadge(
    isMoving: Boolean,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val bobOffset = if (reducedMotion || !isMoving) {
        0f
    } else {
        val inf = rememberInfiniteTransition(label = "mascot_walk")
        val v by inf.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(360, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "walk_bob"
        )
        v
    }

    Row(
        modifier = modifier.offset(y = bobOffset.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Tiny glowing spiritual lantern/crescent character
        Canvas(modifier = Modifier.size(22.dp)) {
            val w = size.width
            val h = size.height
            // Halo
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(LuminousGold.copy(alpha = 0.45f), Color.Transparent)
                ),
                radius = w * 0.6f,
                center = Offset(w / 2f, h * 0.45f)
            )
            // Robe/body
            val body = Path().apply {
                moveTo(w * 0.5f, h * 0.35f)
                lineTo(w * 0.25f, h * 0.85f)
                lineTo(w * 0.75f, h * 0.85f)
                close()
            }
            drawPath(body, color = PureGold)
            // Head
            drawCircle(color = Color(0xFFFFF8E1), radius = w * 0.18f, center = Offset(w * 0.5f, h * 0.28f))
            // Little walking feet
            val step = if (isMoving && !reducedMotion) bobOffset * 0.5f else 0f
            drawCircle(LuminousGold, radius = 1.6.dp.toPx(), center = Offset(w * 0.38f + step, h * 0.90f))
            drawCircle(LuminousGold, radius = 1.6.dp.toPx(), center = Offset(w * 0.62f - step, h * 0.90f))
        }
        Spacer(modifier = Modifier.width(4.dp))
        // Tiny sign displaying "نوای آرامش"
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xE611203D))
                .border(0.8.dp, LuminousGold.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                .padding(horizontal = 7.dp, vertical = 2.dp)
        ) {
            Text(
                text = "نوای آرامش",
                color = LuminousGold,
                fontFamily = VazirmatnFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.sp,
                lineHeight = 12.sp
            )
        }
    }
}
