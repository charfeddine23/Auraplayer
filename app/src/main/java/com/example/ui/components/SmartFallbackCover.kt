package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.WatchGold
import com.example.ui.theme.WatchGoldBright

@Composable
fun SmartFallbackCover(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector = Icons.Default.VideoFile,
    aspectRatio: Float = 1.77f,
    badgeText: String? = null,
    gradientVariant: Int = 0,
    showText: Boolean = true
) {
    val gradientBrushes = listOf(
        // Variant 0: Obsidian & Champagne Gold
        listOf(Color(0xFF1F1A15), Color(0xFF171411), Color(0xFF0E0C0B)),
        // Variant 1: Espresso & Bronze
        listOf(Color(0xFF281E14), Color(0xFF1A1612), Color(0xFF0E0C0B)),
        // Variant 2: Warm Amber Glow & Charcoal
        listOf(Color(0xFF342210), Color(0xFF1C1917), Color(0xFF0E0C0B)),
        // Variant 3: Deep Smoked Umber & Onyx
        listOf(Color(0xFF231D1A), Color(0xFF161311), Color(0xFF0D0B0A))
    )

    val safeVariantIndex = ((gradientVariant.toLong() and 0x7FFFFFFFL) % gradientBrushes.size).toInt()
    val currentGradient = gradientBrushes[safeVariantIndex]

    Box(
        modifier = modifier
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(currentGradient))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color(0x45D99F4B),
                        Color(0x18FFFFFF),
                        Color(0x30B57722)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawLine(
                brush = Brush.linearGradient(
                    listOf(Color.Transparent, Color(0x33D99F4B), Color.Transparent)
                ),
                start = Offset(0f, h * 0.7f),
                end = Offset(w * 0.8f, 0f),
                strokeWidth = 2.dp.toPx()
            )

            val path = Path().apply {
                moveTo(0f, h)
                cubicTo(w * 0.3f, h * 0.6f, w * 0.7f, h * 0.4f, w, h * 0.2f)
                lineTo(w, h)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    listOf(Color(0x14D99F4B), Color(0x280E0C0B))
                )
            )
        }

        if (badgeText != null) {
            Surface(
                shape = RoundedCornerShape(bottomStart = 10.dp, topEnd = 16.dp),
                color = Color(0xCC14110E),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x44D99F4B)),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    text = badgeText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = WatchGoldBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 0.5.sp
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0x4D1E1A16))
                    .border(1.dp, Color(0x55D99F4B), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = WatchGold,
                    modifier = Modifier.size(24.dp)
                )
            }

            if (showText) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF4F0EA),
                        fontSize = 12.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFA79C8F),
                            fontSize = 10.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
