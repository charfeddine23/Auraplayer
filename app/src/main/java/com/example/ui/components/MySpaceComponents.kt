package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.aura

@Immutable
data class MemberStreakRank(
    val id: String,
    val minDays: Int,
    val titleEn: String,
    val titleAr: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val tierNumber: Int = 1
)

@Immutable
data class EarnedTitleInfo(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val isUnlocked: Boolean = true
)

fun resolveMemberStreakRank(streakDays: Int): MemberStreakRank {
    val safeDays = streakDays.coerceAtLeast(0)
    return when {
        safeDays >= 365 -> MemberStreakRank(
            id = "sovereign_aura",
            minDays = 365,
            titleEn = "Sovereign Aura",
            titleAr = "السيادة المطلقة",
            primaryColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFFEA580C),
            accentColor = Color(0xFFFDE68A),
            tierNumber = 6
        )
        safeDays >= 180 -> MemberStreakRank(
            id = "prism_legend",
            minDays = 180,
            titleEn = "Prism Legend",
            titleAr = "أسطورة الطيف",
            primaryColor = Color(0xFF10B981),
            secondaryColor = Color(0xFF059669),
            accentColor = Color(0xFF6EE7B7),
            tierNumber = 5
        )
        safeDays >= 90 -> MemberStreakRank(
            id = "emerald_vanguard",
            minDays = 90,
            titleEn = "Emerald Vanguard",
            titleAr = "طليعة الزمرد",
            primaryColor = Color(0xFF22C55E),
            secondaryColor = Color(0xFF15803D),
            accentColor = Color(0xFF86EFAC),
            tierNumber = 4
        )
        safeDays >= 30 -> MemberStreakRank(
            id = "pulse_guardian",
            minDays = 30,
            titleEn = "Pulse Guardian",
            titleAr = "حارس النبض",
            primaryColor = Color(0xFF14B8A6),
            secondaryColor = Color(0xFF0F766E),
            accentColor = Color(0xFF5EEAD4),
            tierNumber = 3
        )
        safeDays >= 7 -> MemberStreakRank(
            id = "flame_keeper",
            minDays = 7,
            titleEn = "Flame Keeper",
            titleAr = "حامل الشعلة",
            primaryColor = Color(0xFF17A34A),
            secondaryColor = Color(0xFF166534),
            accentColor = Color(0xFF4ADE80),
            tierNumber = 2
        )
        else -> MemberStreakRank(
            id = "aura_explorer",
            minDays = 0,
            titleEn = "Aura Explorer",
            titleAr = "مستكشف أورا",
            primaryColor = Color(0xFF22C55E),
            secondaryColor = Color(0xFF14532D),
            accentColor = Color(0xFFA7F3D0),
            tierNumber = 1
        )
    }
}

fun resolveEarnedTitles(
    streakDays: Int,
    unlockedLevel: Int = 1,
    isPremium: Boolean = false
): List<EarnedTitleInfo> {
    val rank = resolveMemberStreakRank(streakDays)
    val titles = mutableListOf(
        EarnedTitleInfo(
            id = rank.id,
            titleEn = rank.titleEn,
            titleAr = rank.titleAr,
            primaryColor = rank.primaryColor,
            secondaryColor = rank.secondaryColor,
            accentColor = rank.accentColor,
            isUnlocked = true
        )
    )
    if (unlockedLevel >= 100) {
        titles += EarnedTitleInfo(
            id = "aura_pro",
            titleEn = "Aura Pro",
            titleAr = "أورا برو",
            primaryColor = Color(0xFF10B981),
            secondaryColor = Color(0xFF047857),
            accentColor = Color(0xFFA7F3D0),
            isUnlocked = true
        )
    }
    if (isPremium) {
        titles += EarnedTitleInfo(
            id = "royal_patron",
            titleEn = "Royal Patron",
            titleAr = "العضوية الملكية",
            primaryColor = Color(0xFFFBBF24),
            secondaryColor = Color(0xFFB45309),
            accentColor = Color(0xFFFEF08A),
            isUnlocked = true
        )
    }
    return titles
}

@Composable
fun AccountRankLuxuryBadge(
    rank: MemberStreakRank,
    isArabic: Boolean,
    modifier: Modifier = Modifier,
    earnedTitle: EarnedTitleInfo? = null,
    onClick: (() -> Unit)? = null
) {
    val aura = MaterialTheme.aura
    val bodyFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val displayTitle = if (isArabic) {
        earnedTitle?.titleAr ?: rank.titleAr
    } else {
        earnedTitle?.titleEn ?: rank.titleEn
    }
    val badgePrimary = earnedTitle?.primaryColor ?: rank.primaryColor
    val badgeSecondary = earnedTitle?.secondaryColor ?: rank.secondaryColor
    val badgeAccent = earnedTitle?.accentColor ?: rank.accentColor

    val interactionModifier = if (onClick != null) {
        modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = interactionModifier.testTag("account_rank_luxury_badge"),
        shape = RoundedCornerShape(16.dp),
        color = aura.surfaceCard,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    badgePrimary.copy(alpha = 0.55f),
                    badgeAccent.copy(alpha = 0.70f),
                    badgeSecondary.copy(alpha = 0.55f)
                )
            )
        )
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            badgePrimary.copy(alpha = 0.16f),
                            badgeSecondary.copy(alpha = 0.08f)
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(badgePrimary, badgeSecondary)
                        )
                    )
                    .border(1.dp, badgeAccent.copy(alpha = 0.75f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (rank.tierNumber >= 4) Icons.Rounded.AutoAwesome else Icons.Rounded.Verified,
                    contentDescription = displayTitle,
                    tint = aura.primaryCtaContent,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = bodyFont,
                        fontWeight = FontWeight.ExtraBold,
                        color = aura.textPrimary,
                        fontSize = 13.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isArabic) {
                        "المرتبة ${rank.tierNumber} · ${rank.minDays}+ يوم"
                    } else {
                        "Tier ${rank.tierNumber} · ${rank.minDays}+ Days"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = bodyFont,
                        fontWeight = FontWeight.Medium,
                        color = aura.textSecondary,
                        fontSize = 11.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(2.dp))
        }
    }
}
