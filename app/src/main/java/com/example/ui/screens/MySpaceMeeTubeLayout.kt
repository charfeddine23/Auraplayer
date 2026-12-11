package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.CyberAvatarConfig
import com.example.ui.components.CyberAvatarPortraitCanvas
import com.example.ui.components.WatchEditorialMicroBadge
import com.example.ui.components.rememberAuraUnifiedHeaderPalette
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.GlassModalBottomSheet
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.aura

internal val ProfileEmeraldAccent = Color(0xFFD99F4B)
internal val ProfileDangerCrimson = Color(0xFFDC2626)

@Composable
internal fun MySpaceProfileTopBar(
    isArabic: Boolean,
    bodyFont: FontFamily,
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val haptic = LocalHapticFeedback.current
    val pillBg = if (glassConfig.enabled) aura.surfaceSubtle.copy(alpha = 0.65f) else aura.iconButtonBg

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onBackClick()
            },
            modifier = Modifier
                .size(48.dp)
                .testTag("myspace_back_button")
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(pillBg)
                    .border(1.dp, aura.borderSubtle, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = if (isArabic) "رجوع" else "Back",
                    tint = aura.textPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Text(
            text = if (isArabic) "ملفي الشخصي" else "My Profile",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = bodyFont,
                color = aura.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        IconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSettingsClick()
            },
            modifier = Modifier
                .size(48.dp)
                .testTag("myspace_settings_button")
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(pillBg)
                    .border(1.dp, aura.borderSubtle, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = if (isArabic) "الإعدادات" else "Settings",
                    tint = aura.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
internal fun MySpaceProfileHeroHeader(
    displayName: String,
    subtitle: String,
    userAvatarUri: String?,
    presetId: Int,
    cyberAvatarConfig: CyberAvatarConfig,
    isArabic: Boolean,
    bodyFont: FontFamily,
    onPickPhotoClick: () -> Unit,
    onEditProfileClick: () -> Unit
) {
    val aura = MaterialTheme.aura
    val haptic = LocalHapticFeedback.current
    val equippedAvatar = cyberAvatarConfig.equippedAvatar
    val preset = defaultAvatarPresets.find { it.id == presetId } ?: defaultAvatarPresets[0]

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(106.dp)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPickPhotoClick()
                }
                .testTag("profile_avatar_hero"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(102.dp)
                    .clip(CircleShape)
                    .background(aura.surfaceSubtle)
                    .border(1.dp, aura.borderMuted, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                when {
                    !userAvatarUri.isNullOrBlank() -> {
                        AsyncImage(
                            model = Uri.parse(userAvatarUri),
                            contentDescription = displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    equippedAvatar != null -> {
                        CyberAvatarPortraitCanvas(
                            avatar = equippedAvatar,
                            modifier = Modifier.fillMaxSize(),
                            isCompact = true,
                            showAuraFrame = cyberAvatarConfig.isAuraFrameEnabled
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(preset.gradient)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = preset.icon,
                                contentDescription = displayName,
                                tint = Color.White,
                                modifier = Modifier.size(46.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = aura.surfaceElevated,
                border = BorderStroke(1.dp, aura.borderSubtle),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoCamera,
                        contentDescription = if (isArabic) "تغيير الصورة" else "Change photo",
                        tint = aura.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(20.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = displayName,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = bodyFont,
                    color = aura.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = bodyFont,
                    color = aura.textSecondary,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onEditProfileClick()
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = aura.primaryCtaBg,
                    contentColor = aura.primaryCtaContent
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                modifier = Modifier
                    .defaultMinSize(minWidth = 148.dp, minHeight = 44.dp)
                    .testTag("myspace_accounts_button")
            ) {
                Text(
                    text = if (isArabic) "تعديل الحساب" else "Edit Profile",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = bodyFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun MySpaceMenuRow(
    icon: ImageVector,
    title: String,
    bodyFont: FontFamily,
    trailingBadge: String? = null,
    isDanger: Boolean = false,
    testTag: String? = null,
    onClick: () -> Unit
) {
    val aura = MaterialTheme.aura
    val headerPalette = rememberAuraUnifiedHeaderPalette()
    val haptic = LocalHapticFeedback.current
    val contentTint = if (isDanger) ProfileDangerCrimson else aura.textPrimary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 13.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isDanger) ProfileDangerCrimson else aura.textPrimary.copy(alpha = 0.88f),
            modifier = Modifier.size(21.dp)
        )

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = bodyFont,
                color = contentTint,
                fontWeight = if (isDanger) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 15.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (!trailingBadge.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            WatchEditorialMicroBadge(
                text = trailingBadge,
                isArabic = trailingBadge.any { it in '\u0600'..'\u06FF' },
                accent = trailingBadge == "PRO"
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = if (isDanger) ProfileDangerCrimson.copy(alpha = 0.78f) else aura.textSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MySpaceLanguageSheet(
    currentLanguage: AppLanguage,
    isArabic: Boolean,
    bodyFont: FontFamily,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val aura = MaterialTheme.aura

    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        accentColor = ProfileEmeraldAccent,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) "لغة التطبيق" else "App Language",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = bodyFont,
                        color = aura.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isArabic) "إغلاق" else "Close",
                        tint = aura.textSecondary
                    )
                }
            }

            AppLanguage.entries.forEach { lang ->
                val isSelected = lang == currentLanguage
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) ProfileEmeraldAccent.copy(alpha = 0.12f) else aura.surfaceSubtle,
                    border = BorderStroke(
                        0.8.dp,
                        if (isSelected) ProfileEmeraldAccent else aura.borderSubtle
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onSelectLanguage(lang)
                            onDismiss()
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) lang.labelAr else lang.labelEn,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = bodyFont,
                                color = aura.textPrimary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = ProfileEmeraldAccent
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MySpaceDisplaySheet(
    currentThemeMode: ThemeMode,
    isArabic: Boolean,
    bodyFont: FontFamily,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onOpenFullSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val aura = MaterialTheme.aura

    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        accentColor = ProfileEmeraldAccent,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) "المظهر والعرض" else "Display & Theme",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = bodyFont,
                        color = aura.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isArabic) "إغلاق" else "Close",
                        tint = aura.textSecondary
                    )
                }
            }

            ThemeMode.entries.forEach { mode ->
                val isSelected = mode == currentThemeMode
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) ProfileEmeraldAccent.copy(alpha = 0.12f) else aura.surfaceSubtle,
                    border = BorderStroke(
                        0.8.dp,
                        if (isSelected) ProfileEmeraldAccent else aura.borderSubtle
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onSelectThemeMode(mode)
                            onDismiss()
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) mode.labelAr else mode.labelEn,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = bodyFont,
                                color = aura.textPrimary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = ProfileEmeraldAccent
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            TextButton(
                onClick = {
                    onDismiss()
                    onOpenFullSettings()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = if (isArabic) "فتح إعدادات الزجاج والألوان المتقدمة" else "Open advanced Liquid Glass & settings",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = bodyFont,
                        color = ProfileEmeraldAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
internal fun MySpaceResetProfileDialog(
    isArabic: Boolean,
    bodyFont: FontFamily,
    onConfirmReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val aura = MaterialTheme.aura

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        title = {
            Text(
                text = if (isArabic) "إعادة تعيين الملف الشخصي؟" else "Reset profile identity?",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = bodyFont,
                    color = aura.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
        },
        text = {
            Text(
                text = if (isArabic) {
                    "سيتم مسح اسم الحساب والصورة المخصصة فقط مع الاحتفاظ بسلسلتك ونقاطك ومكتبتك."
                } else {
                    "This clears your display name and custom avatar photo while keeping your streak, XP, and media library."
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = bodyFont,
                    color = aura.textSecondary
                )
            )
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirmReset()
                onDismiss()
            }) {
                Text(
                    text = if (isArabic) "إعادة تعيين" else "Reset",
                    color = ProfileDangerCrimson,
                    fontFamily = bodyFont,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (isArabic) "إلغاء" else "Cancel",
                    color = aura.textSecondary,
                    fontFamily = bodyFont
                )
            }
        }
    )
}
