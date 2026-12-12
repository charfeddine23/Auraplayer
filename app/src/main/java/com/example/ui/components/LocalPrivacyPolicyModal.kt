package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.aura
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private data class PrivacySection(
    val titleAr: String,
    val bodyAr: String,
    val titleEn: String,
    val bodyEn: String
)

private val LOCAL_PRIVACY_SECTIONS = listOf(
    PrivacySection(
        titleAr = "١. معالجة محلية ١٠٠٪ على جهازك",
        bodyAr = "يعمل هذا التطبيق بالكامل دون الحاجة إلى خوادم سحابية أو حسابات خارجية. تبقى جميع ملفاتك الصوتية والمرئية، قوائم التشغيل، نقاط التقدم، وسجلات المشاهدة والاستماع مخزنة محلياً داخل مساحة التطبيق الخاصة على جهازك فقط.",
        titleEn = "1. 100% Local On-Device Storage",
        bodyEn = "This app operates offline without cloud accounts or remote tracking servers. Your media library, playlists, progress streaks, bookmarks, and playback history remain stored exclusively in local storage on your device."
    ),
    PrivacySection(
        titleAr = "٢. عدم جمع أو بيع البيانات الشخصية",
        bodyAr = "لا نقوم بجمع بيانات الهوية، ولا نستخدم معرفات إعلانية، ولا نشارك أو نبيع أي معلومات لأي طرف ثالث أو شبكات تحليلات أو تسويق.",
        titleEn = "2. Zero Data Collection or Third-Party Sharing",
        bodyEn = "We do not collect personal identifiers, device fingerprinting, or advertising IDs, and we never sell, rent, or transmit your listening or watching habits to external analytics or third parties."
    ),
    PrivacySection(
        titleAr = "٣. أذونات الجهاز واستخدامها المحدود",
        bodyAr = "يُطلب إذن الوصول إلى ملفات الوسائط فقط لعرض وتشغيل الفيديوهات والملفات الصوتية المخزنة على جهازك، كما يُستخدم إذن الإشعارات لعرض عناصر التحكم بالمشغل في الخلفية وإشعارات التشغيل.",
        titleEn = "3. Device Permissions Scope",
        bodyEn = "Media access permissions are used solely to discover and play videos and audio files already stored on your device. Notification permission is used only to display playback controls while listening or watching."
    ),
    PrivacySection(
        titleAr = "٤. النسخ الاحتياطي المحلي والتحكم الكامل",
        bodyAr = "عند إنشاء نسخة احتياطية من الإعدادات، يتم حفظ ملف النسخة محلياً في المكان الذي تختاره أنت. يمكنك في أي وقت مسح السجلات أو إعادة تعيين بياناتك بالكامل من داخل التطبيق أو عبر حذف التطبيق من جهازك.",
        titleEn = "4. Local Backups & Full User Control",
        bodyEn = "When exporting a backup from Settings, the backup file is saved strictly to the local location you pick. You stay in complete control and may clear history, reset stats, or uninstall the app at any time to erase local data."
    ),
    PrivacySection(
        titleAr = "٥. التزامات الاستخدام والموافقة",
        bodyAr = "باستخدامك للتطبيق فإنك تقر بقراءة هذه السياسة المحلية وفهم أن التطبيق مسؤول عن التشغيل المحلي للمحتوى الذي تختاره أنت على جهازك دون أي نقل بيانات خارجي.",
        titleEn = "5. Acknowledgment & Agreement",
        bodyEn = "By continuing, you confirm that you have read this local-only privacy notice and understand that all media playback, customization, and storage occur strictly on your device."
    )
)

@Composable
fun LocalPrivacyPolicyModal(
    isMandatoryGate: Boolean,
    acceptedAtMs: Long = 0L,
    onAccept: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    val aura = MaterialTheme.aura
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var isArabic by remember { mutableStateOf(true) }
    var isChecked by remember { mutableStateOf(!isMandatoryGate) }

    val hasReachedBottom by remember {
        derivedStateOf {
            scrollState.maxValue == 0 || scrollState.value >= (scrollState.maxValue - 48)
        }
    }

    val formattedAcceptedDate = remember(acceptedAtMs, isArabic) {
        if (acceptedAtMs <= 0L) null
        else DateFormat.getDateTimeInstance(
            DateFormat.MEDIUM,
            DateFormat.SHORT,
            if (isArabic) Locale("ar") else Locale.US
        ).format(Date(acceptedAtMs))
    }

    val content: @Composable () -> Unit = {
        if (isMandatoryGate) {
            BackHandler(enabled = true) { }
        }
        CompositionLocalProvider(
            LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = aura.background
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 620.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = aura.dialogBg,
                        border = BorderStroke(1.dp, aura.borderSubtle),
                        tonalElevation = 4.dp
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(aura.surfaceSubtle)
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(aura.accentGoldBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isMandatoryGate) Icons.Rounded.Policy else Icons.Rounded.VerifiedUser,
                                        contentDescription = stringResource(R.string.privacy_policy_title),
                                        tint = aura.accentGold,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) "سياسة الخصوصية المحلية" else "Local Privacy Policy",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = aura.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isArabic) "بدون إنترنت · بياناتك تبقى على جهازك" else "Offline-only · Stays on your device",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = aura.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { isArabic = !isArabic }
                                        .testTag("privacy_policy_lang_toggle"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = aura.surfaceCard,
                                    border = BorderStroke(1.dp, aura.borderSubtle)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Language,
                                            contentDescription = null,
                                            tint = aura.accentGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isArabic) "EN" else "عربي",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = aura.textPrimary
                                        )
                                    }
                                }
                                if (!isMandatoryGate) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconButton(
                                        onClick = onDismiss,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("privacy_policy_close_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.privacy_policy_close),
                                            tint = aura.textSecondary
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = aura.borderSubtle)

                            // Scrollable Body
                            Box(modifier = Modifier.weight(1f)) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(scrollState)
                                        .padding(horizontal = 20.dp, vertical = 18.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    if (!isMandatoryGate && formattedAcceptedDate != null) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = aura.accentGoldBg,
                                            border = BorderStroke(1.dp, aura.accentGold.copy(alpha = 0.35f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = aura.accentGold,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = if (isArabic) {
                                                        "تمت الموافقة محلياً بتاريخ: $formattedAcceptedDate"
                                                    } else {
                                                        "Accepted locally on: $formattedAcceptedDate"
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = aura.textPrimary
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = aura.surfaceCard,
                                        border = BorderStroke(1.dp, aura.borderSubtle),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = aura.accentGold,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = if (isArabic) {
                                                    "إشعار مهم: يرجى قراءة بنود سياسة الخصوصية المحلية حتى النهاية قبل المتابعة."
                                                } else {
                                                    "Important: Please read the local privacy policy through to the bottom before continuing."
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = aura.textSecondary,
                                                lineHeight = 19.sp
                                            )
                                        }
                                    }

                                    LOCAL_PRIVACY_SECTIONS.forEach { section ->
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = aura.surfaceSubtle,
                                            border = BorderStroke(1.dp, aura.borderSubtle),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = if (isArabic) section.titleAr else section.titleEn,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = aura.accentGold
                                                )
                                                Text(
                                                    text = if (isArabic) section.bodyAr else section.bodyEn,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = aura.textPrimary,
                                                    lineHeight = 22.sp
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                androidx.compose.animation.AnimatedVisibility(
                                    visible = isMandatoryGate && !hasReachedBottom,
                                    enter = fadeIn(),
                                    exit = fadeOut(),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 12.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable {
                                                scope.launch {
                                                    scrollState.animateScrollTo(scrollState.maxValue)
                                                }
                                            },
                                        shape = RoundedCornerShape(20.dp),
                                        color = aura.primaryCtaBg,
                                        shadowElevation = 6.dp
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowDownward,
                                                contentDescription = null,
                                                tint = aura.primaryCtaContent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isArabic) "مرّر للأسفل للقراءة الكاملة" else "Scroll to bottom to read",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = aura.primaryCtaContent
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = aura.borderSubtle)

                            // Footer
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(aura.surfaceSubtle)
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (isMandatoryGate) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable(enabled = hasReachedBottom) {
                                                isChecked = !isChecked
                                            }
                                            .padding(vertical = 4.dp)
                                            .testTag("privacy_policy_agree_checkbox"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = isChecked,
                                            enabled = hasReachedBottom,
                                            onCheckedChange = { checked ->
                                                if (hasReachedBottom) isChecked = checked
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = aura.accentGold,
                                                checkmarkColor = aura.primaryCtaContent,
                                                uncheckedColor = aura.textSecondary,
                                                disabledUncheckedColor = aura.textTertiary
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isArabic) {
                                                if (hasReachedBottom) {
                                                    "لقد قرأت سياسة الخصوصية المحلية بالكامل وأوافق عليها"
                                                } else {
                                                    "يرجى التمرير إلى نهاية السياسة لتفعيل خيار الموافقة"
                                                }
                                            } else {
                                                if (hasReachedBottom) {
                                                    "I have read the entire local privacy policy and agree to it"
                                                } else {
                                                    "Scroll to the bottom of the policy to enable agreement"
                                                }
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            color = if (hasReachedBottom) aura.textPrimary else aura.textTertiary
                                        )
                                    }

                                    Button(
                                        onClick = onAccept,
                                        enabled = hasReachedBottom && isChecked,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("privacy_policy_agree_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = aura.primaryCtaBg,
                                            contentColor = aura.primaryCtaContent,
                                            disabledContainerColor = aura.surfaceCard,
                                            disabledContentColor = aura.textTertiary
                                        )
                                    ) {
                                        Text(
                                            text = if (isArabic) "موافق ومتابعة" else "Agree & Continue",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Button(
                                        onClick = onDismiss,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("privacy_policy_done_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = aura.primaryCtaBg,
                                            contentColor = aura.primaryCtaContent
                                        )
                                    ) {
                                        Text(
                                            text = if (isArabic) "إغلاق" else "Close",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (isMandatoryGate) {
        content()
    } else {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            content()
        }
    }
}
