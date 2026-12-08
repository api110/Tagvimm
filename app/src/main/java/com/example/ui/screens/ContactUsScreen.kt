package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Copyright
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.animations.GlassmorphicCard
import com.example.ui.animations.LiveEitaaLogo
import com.example.ui.animations.LiveHeartIcon
import com.example.ui.animations.LocalReducedMotion
import com.example.ui.animations.StaggeredEntrance
import com.example.ui.theme.EitaaAmber
import com.example.ui.theme.LocalNavayeColors
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.SerenityTeal
import com.example.util.ExternalLinkHelper

@Composable
fun ContactUsScreen(
    onActionProgress: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNavayeColors.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var showCopyrightDialog by remember { mutableStateOf(false) }

    val personalEitaaId = "@api1100"
    val officialChannelId = "@app_api110"
    val emailAddress = "Mohammad12@vatanmail.ir"
    val developerName = stringResource(R.string.developer_name)
    val devGroupName = stringResource(R.string.dev_group_name)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    LiveEitaaLogo(size = 42.dp)
                    Column {
                        Text(
                            text = stringResource(R.string.contact_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = stringResource(R.string.contact_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }

        // 1. Personal Eitaa Contact (@api1100)
        item {
            StaggeredEntrance(index = 1) {
                ContactAnimatedCard(
                    title = stringResource(R.string.contact_eitaa_personal_title),
                    subtitle = "ارتباط مستقیم در پیام‌رسان ایتا",
                    valueLtr = personalEitaaId,
                    accentColor = EitaaAmber,
                    floatPhaseOffset = 0,
                    testTag = "contact_eitaa_personal_card",
                    copyTestTag = "copy_eitaa_personal_btn",
                    onCardClick = {
                        onActionProgress()
                        ExternalLinkHelper.openWebUrl(
                            context = context,
                            url = "https://eitaa.com/api1100",
                            clipboard = clipboard,
                            onFeedback = onShowMessage
                        )
                    },
                    onCopyClick = {
                        clipboard.setText(AnnotatedString(personalEitaaId))
                        onShowMessage("شناسه ایتا ($personalEitaaId) در حافظه کپی شد")
                    },
                    icon = { LiveEitaaLogo(size = 46.dp) }
                )
            }
        }

        // 2. Official Eitaa Channel (@app_api110)
        item {
            StaggeredEntrance(index = 2) {
                ContactAnimatedCard(
                    title = stringResource(R.string.contact_eitaa_channel_title),
                    subtitle = "اطلاعیه‌ها، به‌روزرسانی‌ها و نواهای تازه",
                    valueLtr = officialChannelId,
                    accentColor = EitaaAmber,
                    floatPhaseOffset = 400,
                    testTag = "contact_eitaa_channel_card",
                    copyTestTag = "copy_eitaa_channel_btn",
                    onCardClick = {
                        onActionProgress()
                        ExternalLinkHelper.openWebUrl(
                            context = context,
                            url = "https://eitaa.com/app_api110",
                            clipboard = clipboard,
                            onFeedback = onShowMessage
                        )
                    },
                    onCopyClick = {
                        clipboard.setText(AnnotatedString(officialChannelId))
                        onShowMessage("نشانی کانال ایتا ($officialChannelId) در حافظه کپی شد")
                    },
                    icon = { LiveEitaaLogo(size = 46.dp) }
                )
            }
        }

        // 3. Email (Mohammad12@vatanmail.ir)
        item {
            StaggeredEntrance(index = 3) {
                ContactAnimatedCard(
                    title = stringResource(R.string.contact_email_title),
                    subtitle = "پیشنهادها، پشتیبانی و مکاتبات رسمی",
                    valueLtr = emailAddress,
                    accentColor = SerenityTeal,
                    floatPhaseOffset = 800,
                    testTag = "contact_email_card",
                    copyTestTag = "copy_email_btn",
                    onCardClick = {
                        onActionProgress()
                        ExternalLinkHelper.openEmail(
                            context = context,
                            email = emailAddress,
                            subject = "پشتیبانی و ارتباط - اپلیکیشن نوای آرامش",
                            clipboard = clipboard,
                            onFeedback = onShowMessage
                        )
                    },
                    onCopyClick = {
                        clipboard.setText(AnnotatedString(emailAddress))
                        onShowMessage("ایمیل در حافظه کپی شد")
                    },
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SerenityTeal.copy(alpha = 0.16f))
                                .border(1.dp, SerenityTeal.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = null,
                                tint = SerenityTeal,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                )
            }
        }

        // 4. Development & Developer Card
        item {
            StaggeredEntrance(index = 4) {
                ContactAnimatedCard(
                    title = stringResource(R.string.contact_dev_title),
                    subtitle = "توسعه‌دهنده: $developerName • گروه توسعه: $devGroupName",
                    valueLtr = "$devGroupName | $personalEitaaId",
                    accentColor = LuminousGold,
                    floatPhaseOffset = 1200,
                    testTag = "contact_developer_card",
                    copyTestTag = "copy_developer_btn",
                    onCardClick = {
                        onActionProgress()
                        ExternalLinkHelper.openWebUrl(
                            context = context,
                            url = "https://eitaa.com/api1100",
                            clipboard = clipboard,
                            onFeedback = onShowMessage
                        )
                    },
                    onCopyClick = {
                        clipboard.setText(
                            AnnotatedString("توسعه‌دهنده: $developerName\nگروه توسعه: $devGroupName\nایتا: $personalEitaaId")
                        )
                        onShowMessage("مشخصات توسعه‌دهنده در حافظه کپی شد")
                    },
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(LuminousGold.copy(alpha = 0.16f))
                                .border(1.dp, LuminousGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Code,
                                contentDescription = null,
                                tint = LuminousGold,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                )
            }
        }

        // 5. App Copyright Card
        item {
            StaggeredEntrance(index = 5) {
                ContactAnimatedCard(
                    title = stringResource(R.string.contact_copyright_title),
                    subtitle = "© ۱۴۰۵ نوای آرامش — تمامی حقوق برای گروه توسعه $devGroupName و $developerName محفوظ است.",
                    valueLtr = "Navaye Aramesh • API110",
                    accentColor = LuminousGold,
                    floatPhaseOffset = 1600,
                    testTag = "contact_copyright_card",
                    copyTestTag = "copy_copyright_btn",
                    onCardClick = {
                        onActionProgress()
                        showCopyrightDialog = true
                    },
                    onCopyClick = {
                        clipboard.setText(
                            AnnotatedString("نوای آرامش - گروه توسعه $devGroupName - توسعه‌دهنده: $developerName - کانال رسمی: $officialChannelId")
                        )
                        onShowMessage("متن کپی‌رایت در حافظه کپی شد")
                    },
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(LuminousGold.copy(alpha = 0.16f))
                                .border(1.dp, LuminousGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Copyright,
                                contentDescription = null,
                                tint = LuminousGold,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                )
            }
        }
    }

    if (showCopyrightDialog) {
        AlertDialog(
            onDismissRequest = { showCopyrightDialog = false },
            icon = { LiveHeartIcon(size = 32.dp) },
            title = { Text("حقوق مالکیت و کپی‌رایت نوای آرامش") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("اپلیکیشن نوای آرامش با عشق و دقت توسط تیم توسعه زیر طراحی و پیاده‌سازی شده است:")
                    Text("• توسعه‌دهنده: $developerName", fontWeight = FontWeight.SemiBold)
                    Text("• گروه توسعه: $devGroupName", fontWeight = FontWeight.SemiBold)
                    Text("• آیدی ایتا: $personalEitaaId")
                    Text("• کانال رسمی ایتا: $officialChannelId")
                    Text("• ایمیل: $emailAddress")
                }
            },
            confirmButton = {
                TextButton(onClick = { showCopyrightDialog = false }) {
                    Text("بستن")
                }
            }
        )
    }
}

@Composable
private fun ContactAnimatedCard(
    title: String,
    subtitle: String,
    valueLtr: String,
    accentColor: Color,
    floatPhaseOffset: Int,
    testTag: String,
    copyTestTag: String,
    onCardClick: () -> Unit,
    onCopyClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    val colors = LocalNavayeColors.current
    val reducedMotion = LocalReducedMotion.current
    val floatOffset = if (reducedMotion) {
        0f
    } else {
        val inf = rememberInfiniteTransition(label = "contact_float_$floatPhaseOffset")
        val v by inf.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, delayMillis = floatPhaseOffset % 600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "float_y"
        )
        v
    }

    GlassmorphicCard(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .offset(y = floatOffset.dp)
            .testTag(testTag),
        glowIntensity = 0.55f,
        borderAccent = accentColor,
        onClick = onCardClick,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            icon()

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = valueLtr,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onCopyClick,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.glassSurfaceElevated.copy(alpha = 0.5f))
                        .testTag(copyTestTag)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.action_copy),
                        tint = colors.goldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.size(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = stringResource(R.string.action_open),
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
