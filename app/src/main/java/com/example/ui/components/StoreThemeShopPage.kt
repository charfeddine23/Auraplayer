package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AmbientBlackBlurMode
import com.example.data.local.CyberAvatarConfig
import com.example.data.model.ForgeKeyTier
import com.example.data.model.ForgeUiState
import com.example.data.model.StoreAvatarItem
import com.example.data.model.StoreItemRarity
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalAuraPowerSave
import com.example.ui.theme.aura
import com.example.ui.theme.glassContainer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class ShopCategoryDestination {
    HUB,
    AVATARS,
    AMBIENT_VIDEO_FILL
}

@Composable
fun StoreThemeShopPage(
    shieldsCount: Int,
    forgeState: ForgeUiState,
    isArabic: Boolean,
    onBack: () -> Unit = {},
    showHubBackButton: Boolean = true,
    purchasedAmbientModeIds: Set<String> = emptySet(),
    activeAmbientMode: AmbientBlackBlurMode = AmbientBlackBlurMode.DEEP_OBSIDIAN_BLUR,
    isAmbientGlowEnabled: Boolean = true,
    onPurchaseAmbientMode: (AmbientBlackBlurMode) -> Unit = {},
    onSelectAmbientMode: (AmbientBlackBlurMode) -> Unit = {},
    onToggleAmbientGlow: (Boolean) -> Unit = {},
    cyberAvatarConfig: CyberAvatarConfig = CyberAvatarConfig(),
    purchasedAvatarIds: Set<String> = emptySet(),
    onPurchaseAvatar: (StoreAvatarItem) -> Unit = {},
    onEquipAvatar: (StoreAvatarItem) -> Unit = {},
    onUnequipAvatar: () -> Unit = {},
    onToggleAvatarAuraFrame: (Boolean) -> Unit = {},
    isPremiumActivated: Boolean = false,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val haptic = LocalHapticFeedback.current
    val totalKeys = forgeState.bronzeKeys + forgeState.silverKeys + forgeState.goldenKeys + forgeState.diamondKeys
    val unlockedAmbientCount = AmbientBlackBlurMode.entries.count {
        it.isUnlockedByDefault || purchasedAmbientModeIds.contains(it.name) || isPremiumActivated
    }
    val unlockedAvatarSet = remember(purchasedAvatarIds, cyberAvatarConfig.unlockedAvatarIds) {
        purchasedAvatarIds + cyberAvatarConfig.unlockedAvatarIds
    }
    val unlockedAvatarsCount = StoreAvatarItem.entries.count {
        unlockedAvatarSet.contains(it.id) || isPremiumActivated
    }

    var shopDestination by remember { mutableStateOf(ShopCategoryDestination.HUB) }

    BackHandler(enabled = shopDestination != ShopCategoryDestination.HUB) {
        shopDestination = ShopCategoryDestination.HUB
    }

    val powerSave = LocalAuraPowerSave.current
    val animateShopFx = powerSave.isAppInForeground &&
        !powerSave.isUltraBatterySaverActive &&
        !powerSave.suppressAmbientAnimations
    val (animPhase, pulsePhase) = if (animateShopFx) {
        val fxTransition = rememberInfiniteTransition(label = "shop_category_live_fx")
        val anim by fxTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(3200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shop_fx_phase"
        )
        val pulse by fxTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "shop_pulse_phase"
        )
        anim to pulse
    } else {
        0.25f to 0.5f
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("store_themes_shop_screen")
    ) {
        // Top Navigation Bar (Hub, Avatars, Ambient Video Fill)
        GlassSurface(
            defaultRadiusDp = 16f,
            useAgslBackdrop = true,
            fallbackColor = aura.surfaceElevated,
            fallbackBorder = BorderStroke(
                1.dp,
                Brush.horizontalGradient(
                    listOf(aura.accentGold.copy(alpha = 0.55f), aura.accentGold.copy(alpha = 0.25f))
                )
            ),
            accentColor = aura.accentGold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (shopDestination == ShopCategoryDestination.HUB && !showHubBackButton) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(aura.accentGoldBg)
                                .border(
                                    1.dp,
                                    Brush.linearGradient(listOf(aura.accentGold, aura.accentGold.copy(alpha = 0.45f))),
                                    RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = if (isArabic) "المتجر" else "The Shop",
                                tint = aura.accentGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (shopDestination == ShopCategoryDestination.HUB) {
                                    onBack()
                                } else {
                                    shopDestination = ShopCategoryDestination.HUB
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(aura.iconButtonBg)
                                .testTag("shop_exit_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isArabic) "رجوع" else "Back",
                                tint = aura.textPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = when (shopDestination) {
                                ShopCategoryDestination.HUB -> if (isArabic) "المتجر" else "Shop"
                                ShopCategoryDestination.AVATARS -> if (isArabic) "الأفاتار" else "Avatars"
                                ShopCategoryDestination.AMBIENT_VIDEO_FILL -> if (isArabic) "تمويه الفيديو" else "Ambient Video Fill"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = aura.accentGold,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.2.sp,
                                fontSize = 16.sp
                            )
                        )
                        Text(
                            text = when (shopDestination) {
                                ShopCategoryDestination.HUB -> if (isArabic) "أقسام المتجر والتخصيص" else "Store Categories & Upgrades"
                                ShopCategoryDestination.AVATARS -> if (isArabic) "10 أفاتار وإطارات هالة (60 FPS)" else "10 Avatars & Aura Frames (60 FPS)"
                                ShopCategoryDestination.AMBIENT_VIDEO_FILL -> if (isArabic) "10 مؤثرات تمويه سينمائي" else "10 Cinema Black Blur Modes"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = aura.textSecondary,
                                fontSize = 10.5.sp
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier.glassContainer(
                        defaultRadiusDp = 10f,
                        fallbackBg = aura.accentGoldBg,
                        fallbackBorder = BorderStroke(1.dp, aura.accentGold.copy(alpha = 0.45f)),
                        tintColor = aura.accentGold,
                        accentColor = aura.accentGold
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (shopDestination) {
                                ShopCategoryDestination.HUB -> Icons.Default.AutoAwesome
                                ShopCategoryDestination.AVATARS -> Icons.Default.Person
                                ShopCategoryDestination.AMBIENT_VIDEO_FILL -> Icons.Default.BlurOn
                            },
                            contentDescription = null,
                            tint = aura.accentGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when (shopDestination) {
                                ShopCategoryDestination.HUB -> if (isArabic) "قسمان" else "2 Sections"
                                ShopCategoryDestination.AVATARS -> when {
                                    cyberAvatarConfig.equippedAvatar != null -> if (isArabic) "مُجهّز ✓" else "Equipped ✓"
                                    isPremiumActivated -> if (isArabic) "مجاني 👑" else "FREE 👑"
                                    else -> "$unlockedAvatarsCount/10"
                                }
                                ShopCategoryDestination.AMBIENT_VIDEO_FILL -> when {
                                    isPremiumActivated -> if (isArabic) "مجاني 👑" else "FREE 👑"
                                    else -> "$unlockedAmbientCount/10"
                                }
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = aura.accentGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.5.sp
                            )
                        )
                    }
                }
            }
        }

        val shopDir = if (androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl) -1 else 1
        val shopEnterEasing = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
        val shopExitEasing = remember { CubicBezierEasing(0.4f, 0f, 1f, 1f) }

        AnimatedContent(
            targetState = shopDestination,
            transitionSpec = {
                val enteringCategory = initialState == ShopCategoryDestination.HUB && targetState != ShopCategoryDestination.HUB
                if (enteringCategory) {
                    ContentTransform(
                        targetContentEnter = slideInHorizontally(
                            animationSpec = tween(290, easing = shopEnterEasing),
                            initialOffsetX = { it * shopDir }
                        ),
                        initialContentExit = slideOutHorizontally(
                            animationSpec = tween(290, easing = shopEnterEasing),
                            targetOffsetX = { -(it * 0.22f * shopDir).toInt() }
                        ),
                        targetContentZIndex = 1f,
                        sizeTransform = SizeTransform(clip = true)
                    )
                } else {
                    ContentTransform(
                        targetContentEnter = slideInHorizontally(
                            animationSpec = tween(260, easing = shopEnterEasing),
                            initialOffsetX = { -(it * 0.22f * shopDir).toInt() }
                        ),
                        initialContentExit = slideOutHorizontally(
                            animationSpec = tween(250, easing = shopExitEasing),
                            targetOffsetX = { it * shopDir }
                        ),
                        targetContentZIndex = -1f,
                        sizeTransform = SizeTransform(clip = true)
                    )
                }
            },
            label = "shop_section_transition",
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) { dest ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(aura.background)
            ) {
                when (dest) {
                    ShopCategoryDestination.HUB -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("shop_categories_hub"),
                            contentPadding = PaddingValues(bottom = 24.dp + LocalFloatingBottomBarPadding.current),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item(key = "hub_keys_balance") {
                                ShopBalanceSummaryCard(
                                    totalKeys = totalKeys,
                                    shieldsCount = shieldsCount,
                                    forgeState = forgeState,
                                    isArabic = isArabic
                                )
                            }

                            item(key = "shop_cat_avatars") {
                                ShopCategoryEffectTile(
                                    title = "Avatars",
                                    subtitle = if (isArabic) "10 أفاتار وإطارات هالة متوهجة" else "10 Avatars & Aura Frames",
                                    badgeText = when {
                                        cyberAvatarConfig.equippedAvatar != null -> if (isArabic) "مُجهّز ✓" else "Equipped ✓"
                                        isPremiumActivated -> if (isArabic) "مجاني 👑 • 10" else "FREE 👑 • 10"
                                        else -> "$unlockedAvatarsCount/10"
                                    },
                                    badgeColor = when {
                                        cyberAvatarConfig.equippedAvatar != null -> aura.accentEmerald
                                        isPremiumActivated -> aura.accentGold
                                        else -> aura.accentGold
                                    },
                                    accentPrimary = aura.accentGold,
                                    accentSecondary = aura.accentFlame,
                                    effectType = ShopTileEffectType.AVATAR,
                                    animPhase = animPhase,
                                    pulsePhase = pulsePhase,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        shopDestination = ShopCategoryDestination.AVATARS
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("shop_category_avatar")
                                )
                            }

                            item(key = "shop_cat_ambient_fill") {
                                ShopCategoryEffectTile(
                                    title = "Ambient Video Fill",
                                    subtitle = if (isArabic) "10 تأثيرات تمويه سينمائي للمشغل" else "10 Cinema Blurs for Video Player",
                                    badgeText = when {
                                        isPremiumActivated -> if (isArabic) "مجاني 👑 • 10" else "FREE 👑 • 10"
                                        else -> "$unlockedAmbientCount/10"
                                    },
                                    badgeColor = if (isPremiumActivated) aura.accentGold else aura.accentGold,
                                    accentPrimary = aura.accentGold,
                                    accentSecondary = aura.accentEmerald,
                                    effectType = ShopTileEffectType.AMBIENT_FILL,
                                    animPhase = animPhase,
                                    pulsePhase = pulsePhase,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        shopDestination = ShopCategoryDestination.AMBIENT_VIDEO_FILL
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("shop_category_ambient_fill")
                                )
                            }
                        }
                    }

                    ShopCategoryDestination.AVATARS -> {
                        AvatarStoreSection(
                            totalKeys = totalKeys,
                            shieldsCount = shieldsCount,
                            forgeState = forgeState,
                            cyberAvatarConfig = cyberAvatarConfig,
                            purchasedAvatarIds = unlockedAvatarSet,
                            isPremiumActivated = isPremiumActivated,
                            isArabic = isArabic,
                            onPurchaseAvatar = { avatar ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onPurchaseAvatar(avatar)
                            },
                            onEquipAvatar = { avatar ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onEquipAvatar(avatar)
                            },
                            onUnequipAvatar = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUnequipAvatar()
                            },
                            onToggleAuraFrame = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleAvatarAuraFrame(enabled)
                            }
                        )
                    }

                    ShopCategoryDestination.AMBIENT_VIDEO_FILL -> {
                        AmbientVideoFillStoreSection(
                            totalKeys = totalKeys,
                            shieldsCount = shieldsCount,
                            forgeState = forgeState,
                            purchasedModeIds = purchasedAmbientModeIds,
                            activeMode = activeAmbientMode,
                            isGlowEnabled = isAmbientGlowEnabled,
                            isPremiumActivated = isPremiumActivated,
                            animPhase = animPhase,
                            pulsePhase = pulsePhase,
                            isArabic = isArabic,
                            onToggleGlow = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleAmbientGlow(enabled)
                            },
                            onPurchaseMode = { mode ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onPurchaseAmbientMode(mode)
                            },
                            onSelectMode = { mode ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSelectAmbientMode(mode)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RarityBadgePill(
    rarity: StoreItemRarity,
    isArabic: Boolean
) {
    val aura = MaterialTheme.aura
    val color = rarityBadgeColor(rarity, aura.isDark)
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(0.8.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = if (isArabic) rarity.labelAr else rarity.labelEn,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                color = color,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 8.5.sp
            ),
            maxLines = 1
        )
    }
}

private fun rarityBadgeColor(rarity: StoreItemRarity, isDark: Boolean): Color = when (rarity) {
    StoreItemRarity.FREE -> if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    StoreItemRarity.COMMON -> if (isDark) Color(0xFFE59A54) else Color(0xFFB45309)
    StoreItemRarity.RARE -> if (isDark) Color(0xFFE7CA98) else Color(0xFFB57722)
    StoreItemRarity.EPIC -> if (isDark) Color(0xFFC084FC) else Color(0xFF7E22CE)
    StoreItemRarity.MYTHIC -> if (isDark) Color(0xFFFF4FD8) else Color(0xFFBE185D)
}

private fun keyTierColor(tier: ForgeKeyTier?, isDark: Boolean): Color = when (tier) {
    ForgeKeyTier.BRONZE -> if (isDark) Color(0xFFE59A54) else Color(0xFFB45309)
    ForgeKeyTier.SILVER -> if (isDark) Color(0xFFE2E8F0) else Color(0xFF475569)
    ForgeKeyTier.GOLD -> if (isDark) Color(0xFFD99F4B) else Color(0xFFA16207)
    ForgeKeyTier.DIAMOND -> if (isDark) Color(0xFFE7CA98) else Color(0xFFB57722)
    null -> if (isDark) Color(0xFF34D399) else Color(0xFF059669)
}

@Composable
private fun StoreKeyBalanceChip(
    label: String,
    count: Int,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    Box(
        modifier = modifier.glassContainer(
            defaultRadiusDp = 12f,
            fallbackBg = aura.surfaceElevated,
            fallbackBorder = BorderStroke(0.9.dp, accent.copy(alpha = 0.45f)),
            accentColor = accent
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 3.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = aura.textPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp
                ),
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = accent.copy(alpha = 0.9f),
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private enum class ShopTileEffectType {
    AVATAR,
    AMBIENT_FILL
}

@Composable
private fun ShopBalanceSummaryCard(
    totalKeys: Int,
    shieldsCount: Int,
    forgeState: ForgeUiState,
    isArabic: Boolean
) {
    val aura = MaterialTheme.aura
    GlassSurface(
        defaultRadiusDp = 20f,
        fallbackColor = aura.surfaceCard,
        fallbackBorder = BorderStroke(
            1.2.dp,
            Brush.linearGradient(
                listOf(aura.accentGold.copy(alpha = 0.55f), aura.accentGold.copy(alpha = 0.25f))
            )
        ),
        accentColor = aura.accentGold,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_keys_balance_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.VpnKey,
                        contentDescription = null,
                        tint = aura.accentGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "رصيدي من الدروع والمفاتيح" else "My Shields & Keys",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = aura.textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = aura.accentGoldBg,
                    border = BorderStroke(1.dp, aura.accentGold.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = if (isArabic) "المفاتيح: $totalKeys" else "Keys: $totalKeys",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = aura.accentGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StoreKeyBalanceChip(
                    label = if (isArabic) "دروع" else "Shields",
                    count = shieldsCount,
                    accent = aura.accentEmerald,
                    icon = Icons.Default.Shield,
                    modifier = Modifier.weight(1f)
                )
                StoreKeyBalanceChip(
                    label = if (isArabic) "برونزي" else "Bronze",
                    count = forgeState.bronzeKeys,
                    accent = if (aura.isDark) Color(0xFFE59A54) else Color(0xFFB45309),
                    icon = Icons.Default.VpnKey,
                    modifier = Modifier.weight(1f)
                )
                StoreKeyBalanceChip(
                    label = if (isArabic) "فضي" else "Silver",
                    count = forgeState.silverKeys,
                    accent = if (aura.isDark) Color(0xFFE2E8F0) else Color(0xFF475569),
                    icon = Icons.Default.VpnKey,
                    modifier = Modifier.weight(1f)
                )
                StoreKeyBalanceChip(
                    label = if (isArabic) "ذهبي" else "Gold",
                    count = forgeState.goldenKeys,
                    accent = aura.accentGold,
                    icon = Icons.Default.VpnKey,
                    modifier = Modifier.weight(1f)
                )
                StoreKeyBalanceChip(
                    label = if (isArabic) "ماسي" else "Diamond",
                    count = forgeState.diamondKeys,
                    accent = if (aura.isDark) Color(0xFFE7CA98) else Color(0xFFB57722),
                    icon = Icons.Default.Diamond,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ShopCategoryEffectTile(
    title: String,
    subtitle: String,
    badgeText: String,
    badgeColor: Color,
    accentPrimary: Color,
    accentSecondary: Color,
    effectType: ShopTileEffectType,
    animPhase: Float,
    pulsePhase: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    GlassSurface(
        defaultRadiusDp = 22f,
        useAgslBackdrop = true,
        fallbackColor = aura.surfaceCard,
        fallbackBorder = BorderStroke(
            1.3.dp,
            Brush.linearGradient(
                listOf(accentPrimary.copy(alpha = 0.72f), accentSecondary.copy(alpha = 0.55f))
            )
        ),
        accentColor = accentPrimary,
        modifier = modifier
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (aura.isDark) Color(0xFF14110E) else aura.surfaceSubtle)
                    .border(0.9.dp, accentPrimary.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            ) {
                ShopCategoryEffectCanvas(
                    effectType = effectType,
                    accentPrimary = accentPrimary,
                    accentSecondary = accentSecondary,
                    accentGold = aura.accentGold,
                    animPhase = animPhase,
                    pulsePhase = pulsePhase,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.22f),
                    border = BorderStroke(0.8.dp, badgeColor.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = badgeColor,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.5.sp
                        )
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = aura.textPrimary,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = aura.textSecondary,
                        fontSize = 10.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ShopCategoryEffectCanvas(
    effectType: ShopTileEffectType,
    accentPrimary: Color,
    accentSecondary: Color,
    accentGold: Color,
    animPhase: Float,
    pulsePhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val rad = animPhase * 2f * PI.toFloat()

        when (effectType) {
            ShopTileEffectType.AVATAR -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(accentPrimary.copy(alpha = 0.34f + 0.16f * pulsePhase), Color.Transparent),
                        radius = h * 0.56f
                    ),
                    center = Offset(cx, cy)
                )
                val ringRadius = minOf(w, h) * 0.33f
                rotate(degrees = animPhase * 360f, pivot = Offset(cx, cy)) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(accentPrimary, accentGold, Color.Transparent, accentSecondary, accentPrimary),
                            center = Offset(cx, cy)
                        ),
                        radius = ringRadius,
                        center = Offset(cx, cy),
                        style = Stroke(
                            width = 2.6.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), 0f)
                        )
                    )
                }
                drawCircle(
                    color = accentPrimary.copy(alpha = 0.24f),
                    radius = ringRadius * 0.76f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.92f),
                    radius = ringRadius * 0.24f,
                    center = Offset(cx, cy - ringRadius * 0.16f)
                )
                drawArc(
                    color = accentGold.copy(alpha = 0.95f),
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = true,
                    topLeft = Offset(cx - ringRadius * 0.44f, cy + ringRadius * 0.10f),
                    size = Size(ringRadius * 0.88f, ringRadius * 0.75f)
                )
                for (i in 0 until 3) {
                    val angle = rad + i * (2f * PI.toFloat() / 3f)
                    val px = cx + cos(angle) * (ringRadius + 7.dp.toPx())
                    val py = cy + sin(angle) * (ringRadius + 7.dp.toPx())
                    drawCircle(color = accentGold, radius = 2.6.dp.toPx(), center = Offset(px, py))
                }
            }

            ShopTileEffectType.AMBIENT_FILL -> {
                val glowRadius = h * (0.46f + 0.10f * pulsePhase)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentPrimary.copy(alpha = 0.28f),
                            accentSecondary.copy(alpha = 0.16f),
                            Color(0xFF0E0C0B),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = glowRadius * 1.45f
                    ),
                    center = Offset(cx, cy),
                    radius = glowRadius * 1.45f
                )
                val driftX = cos(rad) * 8.dp.toPx()
                val driftY = sin(rad) * 4.dp.toPx()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentGold.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(cx + driftX, cy + driftY),
                        radius = glowRadius
                    ),
                    center = Offset(cx + driftX, cy + driftY),
                    radius = glowRadius
                )
                val frameW = w * 0.44f
                val frameH = h * 0.50f
                drawRoundRect(
                    color = Color(0xFF080706),
                    topLeft = Offset(cx - frameW / 2f, cy - frameH / 2f),
                    size = Size(frameW, frameH),
                    cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
                )
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(accentPrimary.copy(alpha = 0.72f), accentSecondary.copy(alpha = 0.55f))),
                    topLeft = Offset(cx - frameW / 2f, cy - frameH / 2f),
                    size = Size(frameW, frameH),
                    cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
        }
    }
}

@Composable
private fun AvatarStoreSection(
    totalKeys: Int,
    shieldsCount: Int,
    forgeState: ForgeUiState,
    cyberAvatarConfig: CyberAvatarConfig,
    purchasedAvatarIds: Set<String>,
    isPremiumActivated: Boolean,
    isArabic: Boolean,
    onPurchaseAvatar: (StoreAvatarItem) -> Unit,
    onEquipAvatar: (StoreAvatarItem) -> Unit,
    onUnequipAvatar: () -> Unit,
    onToggleAuraFrame: (Boolean) -> Unit
) {
    val aura = MaterialTheme.aura
    val equippedAvatar = cyberAvatarConfig.equippedAvatar
    var previewAvatar by remember(equippedAvatar) {
        mutableStateOf(equippedAvatar ?: StoreAvatarItem.CYBER_SAMURAI)
    }
    val unlockedCount = StoreAvatarItem.entries.count {
        purchasedAvatarIds.contains(it.id) || isPremiumActivated
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("avatar_store_list"),
        contentPadding = PaddingValues(bottom = 24.dp + LocalFloatingBottomBarPadding.current),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "avatar_store_balance") {
            ShopBalanceSummaryCard(
                totalKeys = totalKeys,
                shieldsCount = shieldsCount,
                forgeState = forgeState,
                isArabic = isArabic
            )
        }

        // Interactive Spotlight Preview Stage + Holographic Frame Toggle
        item(key = "avatar_spotlight_preview_card") {
            val primary = Color(previewAvatar.primaryAccentHex)
            val secondary = Color(previewAvatar.secondaryAccentHex)
            val isPreviewPurchased = purchasedAvatarIds.contains(previewAvatar.id)
            val isPreviewUnlocked = isPreviewPurchased || isPremiumActivated
            val isPreviewEquipped = equippedAvatar == previewAvatar
            val tierColor = keyTierColor(previewAvatar.costTier, aura.isDark)
            val availableKeys = forgeState.getKeyCount(previewAvatar.costTier)
            val canAfford = isPreviewUnlocked || (shieldsCount >= previewAvatar.shieldsCost && availableKeys >= previewAvatar.costAmount)
            val tierWord = when (previewAvatar.costTier) {
                ForgeKeyTier.BRONZE -> if (isArabic) "برونزي" else "Bronze"
                ForgeKeyTier.SILVER -> if (isArabic) "فضي" else "Silver"
                ForgeKeyTier.GOLD -> if (isArabic) "ذهبي" else "Gold"
                ForgeKeyTier.DIAMOND -> if (isArabic) "ماسي" else "Diamond"
            }

            GlassSurface(
                defaultRadiusDp = 26f,
                useAgslBackdrop = true,
                fallbackColor = aura.surfaceCard,
                fallbackBorder = BorderStroke(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(listOf(primary, secondary))
                ),
                accentColor = primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("avatar_spotlight_preview_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "معاينة حية 60 FPS" else "Live 60 FPS Preview",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = primary,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp
                                    )
                                )
                                Text(
                                    text = "• $unlockedCount/10",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = aura.textSecondary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                            Text(
                                text = if (isArabic) previewAvatar.displayNameAr else previewAvatar.displayNameEn,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = aura.textPrimary,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isArabic) previewAvatar.frameNameAr else previewAvatar.frameNameEn,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = secondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        RarityBadgePill(
                            rarity = previewAvatar.rarity,
                            isArabic = isArabic
                        )
                    }

                    // OLED #000000 Holographic Portrait Showcase Stage
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(186.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF000000))
                            .border(
                                1.2.dp,
                                Brush.linearGradient(listOf(primary.copy(alpha = 0.65f), secondary.copy(alpha = 0.55f))),
                                RoundedCornerShape(20.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        CyberAvatarPortraitCanvas(
                            avatar = previewAvatar,
                            isCompact = false,
                            showAuraFrame = cyberAvatarConfig.isAuraFrameEnabled,
                            modifier = Modifier.size(164.dp)
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xCC14110E),
                            border = BorderStroke(0.8.dp, primary.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = if (isPreviewEquipped) {
                                    if (isArabic) "مُجهّز بالملف الشخصي ✓" else "Active on Profile ✓"
                                } else {
                                    if (isArabic) "معاينة تفاعلية" else "Interactive Stage"
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isPreviewEquipped) aura.accentEmerald else primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                )
                            )
                        }
                    }

                    // Holographic Aura Frame Switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassContainer(
                                defaultRadiusDp = 14f,
                                fallbackBg = aura.surfaceSubtle,
                                fallbackBorder = BorderStroke(0.9.dp, aura.borderSubtle),
                                accentColor = primary
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "إطار الهالة الهولوغرافي" else "Holographic Aura Frame",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = aura.textPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            )
                            Text(
                                text = if (isArabic) "حلقات وجسيمات دوّارة 60 FPS حول الأفاتار" else "Rotating 60 FPS neon rings & particles",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = aura.textSecondary,
                                    fontSize = 10.sp
                                )
                            )
                        }
                        Switch(
                            checked = cyberAvatarConfig.isAuraFrameEnabled,
                            onCheckedChange = onToggleAuraFrame,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = primary,
                                checkedThumbColor = Color(0xFF14110E),
                                uncheckedTrackColor = aura.progressTrack,
                                uncheckedThumbColor = aura.textSecondary
                            ),
                            modifier = Modifier.testTag("avatar_aura_frame_switch")
                        )
                    }

                    // Quick Action inside Spotlight Stage
                    if (!isPreviewUnlocked) {
                        Button(
                            onClick = { onPurchaseAvatar(previewAvatar) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (canAfford) aura.accentGold else aura.surfaceSubtle,
                                contentColor = if (canAfford) Color(0xFF14110E) else aura.textSecondary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("spotlight_buy_avatar_button")
                        ) {
                            Icon(
                                imageVector = if (canAfford) Icons.Default.VpnKey else Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isArabic) {
                                    "شراء وتجهيز (${previewAvatar.shieldsCost} 🛡️ + ${previewAvatar.costAmount} $tierWord)"
                                } else {
                                    "Buy & Equip (${previewAvatar.shieldsCost} 🛡️ + ${previewAvatar.costAmount} $tierWord)"
                                },
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                if (isPreviewEquipped) onUnequipAvatar() else onEquipAvatar(previewAvatar)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPreviewEquipped) aura.surfaceSubtle else primary,
                                contentColor = if (isPreviewEquipped) primary else Color(0xFF14110E)
                            ),
                            border = if (isPreviewEquipped) BorderStroke(1.dp, primary.copy(alpha = 0.6f)) else null,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("spotlight_equip_avatar_button")
                        ) {
                            Icon(
                                imageVector = if (isPreviewEquipped) Icons.Default.VisibilityOff else Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPreviewEquipped) {
                                    if (isArabic) "إزالة من الملف الشخصي" else "Unequip from Profile"
                                } else {
                                    if (isArabic) "تجهيز كأفاتار الملف الشخصي" else "Equip on Profile"
                                },
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // All 10 Futuristic Cyberpunk Avatars
        items(StoreAvatarItem.entries, key = { "shop_avatar_${it.id}" }) { avatar ->
            val primary = Color(avatar.primaryAccentHex)
            val secondary = Color(avatar.secondaryAccentHex)
            val isPurchased = purchasedAvatarIds.contains(avatar.id)
            val isUnlocked = isPurchased || isPremiumActivated
            val isEquipped = equippedAvatar == avatar
            val isSelectedPreview = previewAvatar == avatar
            val tierColor = keyTierColor(avatar.costTier, aura.isDark)
            val availableKeys = forgeState.getKeyCount(avatar.costTier)
            val canAffordShields = shieldsCount >= avatar.shieldsCost
            val canAffordKeys = availableKeys >= avatar.costAmount
            val canAfford = isUnlocked || (canAffordShields && canAffordKeys)
            val tierWord = when (avatar.costTier) {
                ForgeKeyTier.BRONZE -> if (isArabic) "برونزي" else "Bronze"
                ForgeKeyTier.SILVER -> if (isArabic) "فضي" else "Silver"
                ForgeKeyTier.GOLD -> if (isArabic) "ذهبي" else "Gold"
                ForgeKeyTier.DIAMOND -> if (isArabic) "ماسي" else "Diamond"
            }

            GlassSurface(
                defaultRadiusDp = 24f,
                fallbackColor = aura.surfaceCard,
                fallbackBorder = BorderStroke(
                    width = when {
                        isEquipped -> 1.8.dp
                        isSelectedPreview -> 1.5.dp
                        else -> 1.15.dp
                    },
                    brush = Brush.linearGradient(
                        if (isEquipped) listOf(aura.accentEmerald, primary)
                        else listOf(primary.copy(alpha = 0.65f), secondary.copy(alpha = 0.45f))
                    )
                ),
                accentColor = if (isEquipped) aura.accentEmerald else primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { previewAvatar = avatar }
                    .testTag("shop_avatar_card_${avatar.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Live OLED Medallion Preview
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF000000))
                                .border(
                                    1.2.dp,
                                    Brush.linearGradient(listOf(primary.copy(alpha = 0.7f), secondary.copy(alpha = 0.6f))),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            CyberAvatarPortraitCanvas(
                                avatar = avatar,
                                isCompact = true,
                                showAuraFrame = cyberAvatarConfig.isAuraFrameEnabled,
                                modifier = Modifier.size(88.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isArabic) avatar.displayNameAr else avatar.displayNameEn,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp
                                    ),
                                    modifier = Modifier.weight(1f, fill = false),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                RarityBadgePill(
                                    rarity = avatar.rarity,
                                    isArabic = isArabic
                                )
                            }

                            Text(
                                text = if (isArabic) avatar.subtitleAr else avatar.subtitleEn,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = aura.textSecondary,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ShopItemStatusPill(
                                    isActive = isEquipped,
                                    isPurchased = isPurchased,
                                    isPremiumActivated = isPremiumActivated,
                                    costLabel = "${avatar.shieldsCost}🛡️ + ${avatar.costAmount} $tierWord",
                                    tierColor = tierColor,
                                    isArabic = isArabic
                                )
                            }
                        }
                    }

                    ShopItemPriceOrFreeRow(
                        isPurchased = isPurchased,
                        isPremiumActivated = isPremiumActivated,
                        shieldsCost = avatar.shieldsCost,
                        availableShields = shieldsCount,
                        canAffordShields = canAffordShields,
                        keyCostText = if (isArabic) "🗝️ ${avatar.costAmount} مفتاح $tierWord" else "🗝️ ${avatar.costAmount} $tierWord Keys",
                        availableKeys = availableKeys,
                        canAffordKeys = canAffordKeys,
                        tierColor = tierColor,
                        isArabic = isArabic
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { previewAvatar = avatar },
                            border = BorderStroke(
                                1.1.dp,
                                if (isSelectedPreview) primary else aura.borderSubtle
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("preview_avatar_${avatar.id}_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = if (isArabic) "معاينة" else "Preview",
                                tint = if (isSelectedPreview) primary else aura.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "معاينة" else "Preview",
                                color = if (isSelectedPreview) primary else aura.textSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        if (!isUnlocked) {
                            Button(
                                onClick = {
                                    previewAvatar = avatar
                                    onPurchaseAvatar(avatar)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (canAfford) aura.accentGold else aura.surfaceSubtle,
                                    contentColor = if (canAfford) Color(0xFF14110E) else aura.textSecondary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("buy_avatar_${avatar.id}_button")
                            ) {
                                Icon(
                                    imageVector = if (canAfford) Icons.Default.VpnKey else Icons.Default.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isArabic) "شراء وتجهيز" else "Buy & Equip",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.5.sp
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    previewAvatar = avatar
                                    if (isEquipped) onUnequipAvatar() else onEquipAvatar(avatar)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isEquipped) aura.surfaceSubtle else if (isPremiumActivated && !isPurchased) aura.accentGold else primary,
                                    contentColor = if (isEquipped) primary else Color(0xFF14110E)
                                ),
                                border = if (isEquipped) BorderStroke(1.dp, primary.copy(alpha = 0.6f)) else null,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("equip_avatar_${avatar.id}_button")
                            ) {
                                Icon(
                                    imageVector = if (isEquipped) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        isEquipped -> if (isArabic) "مُجهّز ✓" else "Equipped ✓"
                                        isPremiumActivated && !isPurchased -> if (isArabic) "تجهيز مجاناً 👑" else "Equip Free 👑"
                                        else -> if (isArabic) "تجهيز بالملف الشخصي" else "Equip"
                                    },
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun ShopItemStatusPill(
    isActive: Boolean,
    isPurchased: Boolean,
    isPremiumActivated: Boolean,
    costLabel: String,
    tierColor: Color,
    isArabic: Boolean
) {
    val aura = MaterialTheme.aura
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = when {
            isActive -> aura.accentEmeraldSoft
            isPurchased -> aura.accentGoldBg
            isPremiumActivated -> aura.accentGoldBg
            else -> tierColor.copy(alpha = 0.16f)
        },
        border = BorderStroke(
            1.dp,
            when {
                isActive -> aura.accentEmerald
                isPurchased -> aura.accentGold
                isPremiumActivated -> aura.accentGold
                else -> tierColor.copy(alpha = 0.65f)
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when {
                    isPurchased || isActive -> Icons.Default.CheckCircle
                    isPremiumActivated -> Icons.Default.AutoAwesome
                    else -> Icons.Default.VpnKey
                },
                contentDescription = null,
                tint = when {
                    isActive -> aura.accentEmerald
                    isPurchased -> aura.accentGold
                    isPremiumActivated -> aura.accentGold
                    else -> tierColor
                },
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = when {
                    isActive -> if (isArabic) "مُفعّل ✓" else "Active ✓"
                    isPurchased -> if (isArabic) "مملوك ✓" else "Owned ✓"
                    isPremiumActivated -> if (isArabic) "مجاني 👑" else "FREE 👑"
                    else -> costLabel
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    color = when {
                        isActive -> aura.accentEmerald
                        isPurchased -> aura.accentGold
                        isPremiumActivated -> aura.accentGold
                        else -> tierColor
                    },
                    fontWeight = FontWeight.Black,
                    fontSize = 10.5.sp
                )
            )
        }
    }
}

@Composable
private fun ShopItemPriceOrFreeRow(
    isPurchased: Boolean,
    isPremiumActivated: Boolean,
    shieldsCost: Int,
    availableShields: Int,
    canAffordShields: Boolean,
    keyCostText: String,
    availableKeys: Int,
    canAffordKeys: Boolean,
    tierColor: Color,
    isArabic: Boolean
) {
    val aura = MaterialTheme.aura
    if (!isPurchased && !isPremiumActivated) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassContainer(
                    defaultRadiusDp = 12f,
                    fallbackBg = tierColor.copy(alpha = 0.10f),
                    fallbackBorder = BorderStroke(0.9.dp, tierColor.copy(alpha = 0.45f)),
                    tintColor = tierColor.copy(alpha = 0.12f),
                    accentColor = tierColor
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isArabic) "🛡️ الدروع: $shieldsCost درع" else "🛡️ Shields: $shieldsCost",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = aura.accentEmerald,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = if (isArabic) "رصيدك: $availableShields" else "Balance: $availableShields",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (canAffordShields) aura.accentEmerald else aura.accentFlame,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = keyCostText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = tierColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = if (isArabic) "رصيدك: $availableKeys" else "Balance: $availableKeys",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (canAffordKeys) aura.accentEmerald else aura.accentFlame,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    } else if (isPremiumActivated && !isPurchased) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassContainer(
                    defaultRadiusDp = 12f,
                    fallbackBg = aura.accentGoldBg,
                    fallbackBorder = BorderStroke(0.9.dp, aura.accentGold.copy(alpha = 0.55f)),
                    tintColor = aura.accentGoldBg,
                    accentColor = aura.accentGold
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isArabic) "مفتوح مجاناً عبر Premium 👑" else "Unlocked FREE via Premium 👑",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = aura.accentGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Text(
                    text = if (isArabic) "0 درع • 0 مفاتيح" else "0 Shields • 0 Keys",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = aura.accentEmerald,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
private fun ShopItemActionButton(
    isUnlocked: Boolean,
    isPurchased: Boolean,
    isActive: Boolean,
    isPremiumActivated: Boolean,
    canAfford: Boolean,
    buyLabel: String,
    activateLabel: String,
    buyTestTag: String,
    toggleTestTag: String,
    onPurchase: () -> Unit,
    onToggle: () -> Unit,
    isArabic: Boolean
) {
    val aura = MaterialTheme.aura
    if (!isUnlocked) {
        Button(
            onClick = onPurchase,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (canAfford) aura.accentGold else aura.surfaceSubtle,
                contentColor = if (canAfford) Color(0xFF14110E) else aura.textSecondary
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag(buyTestTag)
        ) {
            Icon(
                imageVector = if (canAfford) Icons.Default.VpnKey else Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = buyLabel,
                fontWeight = FontWeight.Black,
                fontSize = 13.5.sp
            )
        }
    } else {
        Button(
            onClick = onToggle,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isActive) aura.accentEmerald else aura.accentGold,
                contentColor = Color(0xFF14110E)
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag(toggleTestTag)
        ) {
            Icon(
                imageVector = if (isActive) Icons.Default.CheckCircle else Icons.Default.Tune,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isActive) {
                    if (isArabic) "مُفعّل في المشغّل ✓ — إيقاف مؤقت" else "Active in Player ✓ — Turn Off"
                } else if (isPremiumActivated && !isPurchased) {
                    if (isArabic) "تفعيل مجاناً الآن 👑" else "Activate Free (Premium 👑)"
                } else {
                    activateLabel
                },
                fontWeight = FontWeight.Black,
                fontSize = 13.5.sp
            )
        }
    }
}


@Composable
private fun AmbientVideoFillStoreSection(
    totalKeys: Int,
    shieldsCount: Int,
    forgeState: ForgeUiState,
    purchasedModeIds: Set<String>,
    activeMode: AmbientBlackBlurMode,
    isGlowEnabled: Boolean,
    isPremiumActivated: Boolean,
    animPhase: Float,
    pulsePhase: Float,
    isArabic: Boolean,
    onToggleGlow: (Boolean) -> Unit,
    onPurchaseMode: (AmbientBlackBlurMode) -> Unit,
    onSelectMode: (AmbientBlackBlurMode) -> Unit
) {
    val aura = MaterialTheme.aura
    val unlockedCount = AmbientBlackBlurMode.entries.count {
        it.isUnlockedByDefault || purchasedModeIds.contains(it.name) || isPremiumActivated
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ambient_video_fill_store_list"),
        contentPadding = PaddingValues(bottom = 24.dp + LocalFloatingBottomBarPadding.current),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "ambient_store_balance") {
            ShopBalanceSummaryCard(
                totalKeys = totalKeys,
                shieldsCount = shieldsCount,
                forgeState = forgeState,
                isArabic = isArabic
            )
        }

        // Master Status Banner
        item(key = "ambient_store_master_card") {
            GlassSurface(
                defaultRadiusDp = 20f,
                fallbackColor = aura.surfaceCard,
                fallbackBorder = BorderStroke(
                    1.2.dp,
                    if (isGlowEnabled) aura.accentGold.copy(alpha = 0.65f) else aura.borderSubtle
                ),
                accentColor = if (isGlowEnabled) aura.accentGold else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(aura.accentGoldBg)
                                .border(1.dp, aura.accentGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.BlurOn,
                                contentDescription = null,
                                tint = aura.accentGold,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Ambient Video Fill ($unlockedCount/10)",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = aura.textPrimary,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                            )
                            Text(
                                text = if (isGlowEnabled) {
                                    if (isArabic) "المفعّل: ${activeMode.titleAr}" else "Active: ${activeMode.titleEn}"
                                } else {
                                    if (isArabic) "معطل • خلفية OLED سوداء نقية" else "Disabled • Pure #000000 OLED"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (isGlowEnabled) aura.accentGold else aura.textSecondary,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Switch(
                        checked = isGlowEnabled,
                        onCheckedChange = onToggleGlow,
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = aura.accentGold,
                            checkedThumbColor = Color(0xFF14110E),
                            uncheckedTrackColor = aura.progressTrack,
                            uncheckedThumbColor = aura.textSecondary
                        ),
                        modifier = Modifier.testTag("store_ambient_master_switch")
                    )
                }
            }
        }

        items(
            items = AmbientBlackBlurMode.entries,
            key = { it.name }
        ) { mode ->
            val isOwned = mode.isUnlockedByDefault || purchasedModeIds.contains(mode.name)
            val isUnlocked = isOwned || isPremiumActivated
            val isActiveMode = isGlowEnabled && activeMode == mode
            val tier = mode.costTier
            val tierColor = keyTierColor(tier, aura.isDark)
            val availableKeys = tier?.let { forgeState.getKeyCount(it) } ?: Int.MAX_VALUE
            val canAffordShields = shieldsCount >= mode.shieldsCost
            val canAffordKeys = availableKeys >= mode.costAmount
            val canAfford = isUnlocked || (canAffordShields && canAffordKeys)

            val tierNameAr = when (tier) {
                ForgeKeyTier.BRONZE -> "برونزي"
                ForgeKeyTier.SILVER -> "فضي"
                ForgeKeyTier.GOLD -> "ذهبي"
                ForgeKeyTier.DIAMOND -> "ماسي"
                null -> ""
            }
            val tierNameEn = when (tier) {
                ForgeKeyTier.BRONZE -> "Bronze"
                ForgeKeyTier.SILVER -> "Silver"
                ForgeKeyTier.GOLD -> "Gold"
                ForgeKeyTier.DIAMOND -> "Diamond"
                null -> ""
            }
            val keyCostText = if (tier == null || mode.costAmount <= 0) {
                if (isArabic) "🗝️ مجاني افتراضياً" else "🗝️ Free Default"
            } else {
                if (isArabic) "🗝️ ${mode.costAmount} مفتاح $tierNameAr" else "🗝️ ${mode.costAmount} $tierNameEn Keys"
            }
            val pillCostLabel = if (mode.isUnlockedByDefault) {
                if (isArabic) "مجاني" else "FREE"
            } else {
                if (isArabic) "${mode.shieldsCost}🛡️ + ${mode.costAmount} $tierNameAr"
                else "${mode.shieldsCost}🛡️ + ${mode.costAmount} $tierNameEn"
            }
            val buyLabel = if (isArabic) {
                "شراء وتفعيل (${mode.shieldsCost} 🛡️ + ${mode.costAmount} $tierNameAr)"
            } else {
                "Buy & Activate (${mode.shieldsCost} 🛡️ + ${mode.costAmount} $tierNameEn)"
            }

            GlassSurface(
                defaultRadiusDp = 24f,
                fallbackColor = aura.surfaceCard,
                fallbackBorder = BorderStroke(
                    width = if (isActiveMode) 1.6.dp else 1.1.dp,
                    brush = Brush.linearGradient(
                        if (isActiveMode) listOf(aura.accentEmerald, aura.accentGold)
                        else listOf(tierColor.copy(alpha = 0.55f), aura.borderSubtle)
                    )
                ),
                accentColor = if (isActiveMode) aura.accentEmerald else tierColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_ambient_mode_card_${mode.name}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = tierColor.copy(alpha = 0.18f),
                                    border = BorderStroke(0.8.dp, tierColor.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = mode.shortBadge,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = tierColor,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                                Text(
                                    text = if (isArabic) mode.titleAr else mode.titleEn,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.5.sp
                                    ),
                                    modifier = Modifier.weight(1f, fill = false),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                RarityBadgePill(
                                    rarity = mode.rarity,
                                    isArabic = isArabic
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (isArabic) mode.subtitleAr else mode.subtitleEn,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = aura.textSecondary,
                                    fontSize = 11.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        ShopItemStatusPill(
                            isActive = isActiveMode,
                            isPurchased = isOwned,
                            isPremiumActivated = isPremiumActivated,
                            costLabel = pillCostLabel,
                            tierColor = tierColor,
                            isArabic = isArabic
                        )
                    }

                    // Live Cinema Black Blur & Fade Stage Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(82.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF000000))
                            .border(
                                1.dp,
                                if (isActiveMode) aura.accentGold.copy(alpha = 0.55f) else Color(0x24FFFFFF),
                                RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AmbientModeStorePreviewCanvas(
                            mode = mode,
                            animPhase = animPhase,
                            pulsePhase = pulsePhase,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    ShopItemPriceOrFreeRow(
                        isPurchased = isOwned,
                        isPremiumActivated = isPremiumActivated,
                        shieldsCost = mode.shieldsCost,
                        availableShields = shieldsCount,
                        canAffordShields = canAffordShields,
                        keyCostText = keyCostText,
                        availableKeys = availableKeys,
                        canAffordKeys = canAffordKeys,
                        tierColor = tierColor,
                        isArabic = isArabic
                    )

                    ShopItemActionButton(
                        isUnlocked = isUnlocked,
                        isPurchased = isOwned,
                        isActive = isActiveMode,
                        isPremiumActivated = isPremiumActivated,
                        canAfford = canAfford,
                        buyLabel = buyLabel,
                        activateLabel = if (isArabic) "تفعيل في مشغّل الفيديو" else "Activate in Player",
                        buyTestTag = "buy_ambient_mode_${mode.name}",
                        toggleTestTag = "toggle_ambient_mode_${mode.name}",
                        onPurchase = { onPurchaseMode(mode) },
                        onToggle = {
                            if (isActiveMode) {
                                onToggleGlow(false)
                            } else {
                                onSelectMode(mode)
                            }
                        },
                        isArabic = isArabic
                    )
                }
            }
        }
    }
}

@Composable
private fun AmbientModeStorePreviewCanvas(
    mode: AmbientBlackBlurMode,
    animPhase: Float,
    pulsePhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val rad = animPhase * 2f * PI.toFloat()
        val pulseAlpha = 0.65f + 0.35f * pulsePhase

        val tintPrimary = when (mode) {
            AmbientBlackBlurMode.DEEP_OBSIDIAN_BLUR -> Color(0xFF252B38)       // 01 Silent Obsidian Eclipse
            AmbientBlackBlurMode.CINEMA_MATTE_VIGNETTE -> Color(0xFF2B313D)    // 02 Smoked Crystal Diffusion
            AmbientBlackBlurMode.SMOKED_LIQUID_GLASS -> Color(0xFF282233)      // 03 Matte Theater Curtain Fade
            AmbientBlackBlurMode.OLED_MIDNIGHT_DIFFUSION -> Color(0xFF323438)  // 04 Still Arctic Mist (Mono)
            AmbientBlackBlurMode.VELVET_SHADOW_MIST -> Color(0xFF2B2438)       // 05 Deep Velvet Melt
            AmbientBlackBlurMode.EDGE_FADE_GAUSSIAN_BLUR -> Color(0xFF273245)  // 06 Midnight Horizon Gradient
            AmbientBlackBlurMode.RADIAL_VIGNETTE_DISSOLVE -> Color(0xFF2A3444) // 07 Dark Ink Ripple Blur
            AmbientBlackBlurMode.CINEMATIC_SMOKED_BLUR -> Color(0xFF2C323E)    // 08 Frosted Noir Marble
            AmbientBlackBlurMode.VELVET_SHADOW_MELT -> Color(0xFF353E52)       // 09 Anamorphic Bokeh Fade
            AmbientBlackBlurMode.MULTI_LAYER_LAYERED_FADE -> Color(0xFF3A2D26) // 10 Dimmed Charcoal Halo
        }
        val tintSecondary = when (mode) {
            AmbientBlackBlurMode.OLED_MIDNIGHT_DIFFUSION -> Color(0xFF1A1B1D)
            AmbientBlackBlurMode.MULTI_LAYER_LAYERED_FADE -> Color(0xFF221A16)
            AmbientBlackBlurMode.SMOKED_LIQUID_GLASS,
            AmbientBlackBlurMode.VELVET_SHADOW_MIST -> Color(0xFF16131D)
            else -> Color(0xFF13161E)
        }

        when (mode) {
            AmbientBlackBlurMode.SMOKED_LIQUID_GLASS -> {
                // 03 Matte Theater Curtain Fade (left/right horizontal curtains)
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(tintPrimary.copy(alpha = 0.62f * pulseAlpha), Color.Black, Color.Black, tintPrimary.copy(alpha = 0.62f * pulseAlpha))
                    )
                )
            }
            AmbientBlackBlurMode.EDGE_FADE_GAUSSIAN_BLUR -> {
                // 06 Midnight Horizon Gradient (vertical top/bottom blur)
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(tintPrimary.copy(alpha = 0.65f * pulseAlpha), Color.Black, tintPrimary.copy(alpha = 0.65f * pulseAlpha))
                    )
                )
            }
            AmbientBlackBlurMode.RADIAL_VIGNETTE_DISSOLVE,
            AmbientBlackBlurMode.CINEMA_MATTE_VIGNETTE -> {
                // Smooth fluid/frosted drift
                val dx = cos(rad) * w * 0.12f
                val dy = sin(rad) * h * 0.10f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(tintPrimary.copy(alpha = 0.62f * pulseAlpha), tintSecondary.copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(cx + dx, cy + dy),
                        radius = w * 0.44f
                    ),
                    center = Offset(cx + dx, cy + dy),
                    radius = w * 0.44f
                )
            }
            AmbientBlackBlurMode.VELVET_SHADOW_MELT -> {
                // 09 Anamorphic Bokeh Fade (faint blurred orbs)
                val sway = sin(rad) * w * 0.05f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(tintPrimary.copy(alpha = 0.50f * pulseAlpha), Color.Transparent),
                        center = Offset(w * 0.22f + sway, h * 0.34f),
                        radius = w * 0.22f
                    ),
                    center = Offset(w * 0.22f + sway, h * 0.34f),
                    radius = w * 0.22f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(tintPrimary.copy(alpha = 0.46f * pulseAlpha), Color.Transparent),
                        center = Offset(w * 0.78f - sway, h * 0.66f),
                        radius = w * 0.24f
                    ),
                    center = Offset(w * 0.78f - sway, h * 0.66f),
                    radius = w * 0.24f
                )
            }
            else -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(tintPrimary.copy(alpha = 0.62f * pulseAlpha), tintSecondary.copy(alpha = 0.28f), Color.Black),
                        center = Offset(cx, cy),
                        radius = w * 0.46f
                    ),
                    center = Offset(cx, cy),
                    radius = w * 0.46f
                )
            }
        }

        // Cinema 16:9 Mini Frame in Center
        val frameW = w * 0.40f
        val frameH = h * 0.62f
        drawRoundRect(
            color = Color(0xFF040406),
            topLeft = Offset(cx - frameW / 2f, cy - frameH / 2f),
            size = Size(frameW, frameH),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.18f),
            topLeft = Offset(cx - frameW / 2f, cy - frameH / 2f),
            size = Size(frameW, frameH),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}



