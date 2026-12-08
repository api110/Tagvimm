package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.animations.LiveCalendarIcon
import com.example.ui.animations.LiveEitaaLogo
import com.example.ui.animations.LiveHomeIcon
import com.example.ui.animations.LiveMyketLogo
import com.example.ui.animations.LivePrayerCounterIcon
import com.example.ui.animations.LocalReducedMotion
import com.example.ui.animations.NavayeSprings
import com.example.ui.theme.LocalNavayeColors

data class NavTabItem(
    val route: String,
    val labelRes: Int
)

val PRIMARY_NAV_TABS = listOf(
    NavTabItem("home", R.string.nav_home),
    NavTabItem("calendar", R.string.nav_calendar),
    NavTabItem("dhikr", R.string.nav_dhikr),
    NavTabItem("myket", R.string.nav_myket),
    NavTabItem("contact", R.string.nav_contact)
)

@Composable
fun FloatingLiveNavBar(
    currentRoute: String,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNavayeColors.current
    val reducedMotion = LocalReducedMotion.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            shape = RoundedCornerShape(28.dp),
            color = colors.navBarBackground,
            border = BorderStroke(1.2.dp, colors.goldAccent.copy(alpha = 0.42f)),
            shadowElevation = 14.dp,
            tonalElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PRIMARY_NAV_TABS.forEach { item ->
                    val isActive = currentRoute == item.route
                    val scale by animateFloatAsState(
                        targetValue = if (isActive && !reducedMotion) 1.06f else 1f,
                        animationSpec = NavayeSprings.tactile,
                        label = "nav_scale_${item.route}"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (isActive) colors.goldAccent else colors.textSecondary,
                        label = "nav_color_${item.route}"
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .scale(scale)
                            .clip(RoundedCornerShape(20.dp))
                            .drawBehind {
                                if (isActive) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            listOf(
                                                colors.goldSoftGlow.copy(alpha = 0.45f),
                                                Color.Transparent
                                            )
                                        ),
                                        radius = size.minDimension * 0.72f
                                    )
                                }
                            }
                            .background(
                                if (isActive) colors.goldAccent.copy(alpha = 0.16f)
                                else Color.Transparent
                            )
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(color = colors.goldAccent),
                                onClick = { onSelectRoute(item.route) }
                            )
                            .testTag("nav_tab_${item.route}")
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            NavIconForRoute(route = item.route, isActive = isActive)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = stringResource(item.labelRes),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                color = labelColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpandedNavRail(
    currentRoute: String,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNavayeColors.current
    NavigationRail(
        modifier = modifier.fillMaxHeight(),
        containerColor = colors.navBarBackground
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        PRIMARY_NAV_TABS.forEach { item ->
            val isActive = currentRoute == item.route
            NavigationRailItem(
                selected = isActive,
                onClick = { onSelectRoute(item.route) },
                icon = { NavIconForRoute(route = item.route, isActive = isActive) },
                label = {
                    Text(
                        text = stringResource(item.labelRes),
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                modifier = Modifier.testTag("rail_tab_${item.route}")
            )
        }
    }
}

@Composable
private fun NavIconForRoute(route: String, isActive: Boolean) {
    val colors = LocalNavayeColors.current
    val tint = if (isActive) colors.goldAccent else colors.textSecondary
    when (route) {
        "home" -> LiveHomeIcon(isActive = isActive, size = 23.dp, tint = tint)
        "calendar" -> LiveCalendarIcon(isActive = isActive, size = 23.dp, tint = tint)
        "dhikr" -> LivePrayerCounterIcon(isActive = isActive, size = 23.dp, tint = tint)
        "myket" -> LiveMyketLogo(size = 24.dp)
        "contact" -> LiveEitaaLogo(size = 24.dp)
        else -> LiveHomeIcon(isActive = isActive, size = 23.dp, tint = tint)
    }
}
