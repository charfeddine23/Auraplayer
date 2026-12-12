package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AmbientBlackBlurMode
import com.example.data.local.AppDatabase
import com.example.data.local.CyberAvatarConfig
import com.example.data.local.CyberAvatarRepository
import com.example.data.local.MediaPlaybackActivityBus
import com.example.data.model.ForgeKeyTier
import com.example.data.model.ForgeUiState
import com.example.data.model.RoadmapXpState
import com.example.data.model.StoreAvatarItem
import com.example.data.model.VaultProgressionRegistry
import com.example.data.preferences.StreakPreferencesRepository
import com.example.data.preferences.VideoProgressInfo
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LiquidGlassPreset
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WatchXpNotice(
    val id: Long,
    val xpAmount: Long
)

enum class MilestoneStatus {
    UNLOCKED,
    CURRENT_TARGET,
    LOCKED
}

data class MilestoneItem(
    val day: Int,
    val title: String,
    val titleArabic: String,
    val description: String,
    val descriptionArabic: String,
    val iconType: String
)

data class StreakUiState(
    val streakDays: Int = 0,
    val shieldsCount: Int = 3,
    val maxShields: Int = StreakPreferencesRepository.MAX_SHIELDS_CAPACITY,
    val dailyWatchSeconds: Int = 0,
    val dailyGoalSeconds: Int = StreakPreferencesRepository.DAILY_WATCH_GOAL_SECONDS,
    val dailyListenSeconds: Int = 0,
    val dailyListenGoalSeconds: Int = StreakPreferencesRepository.DAILY_LISTEN_GOAL_SECONDS,
    val isGoalCompletedToday: Boolean = false,
    val isGenuinePlaybackActive: Boolean = false,
    val feedbackMessage: String? = null
) {
    val watchProgress: Float
        get() = (dailyWatchSeconds.toFloat() / dailyGoalSeconds.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val listenProgress: Float
        get() = (dailyListenSeconds.toFloat() / dailyListenGoalSeconds.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val isWatchGoalCompleted: Boolean
        get() = dailyWatchSeconds >= dailyGoalSeconds

    val isListenGoalCompleted: Boolean
        get() = dailyListenSeconds >= dailyListenGoalSeconds

    val dailyProgress: Float
        get() = if (isGoalCompletedToday) 1f else maxOf(watchProgress, listenProgress).coerceIn(0f, 1f)

    val remainingMinutes: Int
        get() = ((dailyGoalSeconds - dailyWatchSeconds).coerceAtLeast(0)) / 60

    val remainingSeconds: Int
        get() = ((dailyGoalSeconds - dailyWatchSeconds).coerceAtLeast(0)) % 60
}

class StreakViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = StreakPreferencesRepository.getInstance(application)
    private val appDb = AppDatabase.getInstance(application)
    private val cyberAvatarRepository = CyberAvatarRepository(appDb.cyberAvatarDao())

    val cyberAvatarConfig: StateFlow<CyberAvatarConfig> = cyberAvatarRepository.configFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = CyberAvatarConfig(
                unlockedAvatarIds = repository.getPurchasedCyberAvatarIds()
            )
        )

    val isAnyMediaPlaying: StateFlow<Boolean> = MediaPlaybackActivityBus.isAnyPlayerActive
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = false
        )

    init {
        viewModelScope.launch {
            cyberAvatarRepository.seedIfEmpty(
                initialUnlockedIds = repository.getPurchasedCyberAvatarIds(),
                initialEquippedId = null
            )
        }
    }

    private val _uiState = MutableStateFlow(repository.loadInitialState().copy(feedbackMessage = null))
    val uiState: StateFlow<StreakUiState> = _uiState.asStateFlow()

    private val _watchXpEarnedEvents = MutableSharedFlow<WatchXpNotice>(extraBufferCapacity = 8)
    val watchXpEarnedEvents: SharedFlow<WatchXpNotice> = _watchXpEarnedEvents.asSharedFlow()

    init {
        repository.consumePendingFlameEvent()

        viewModelScope.launch {
            repository.liveListenOutcomes.collect { outcome ->
                _xpState.value = outcome.xpState
                val totalXpEarned = outcome.watchXpEarned + outcome.streakXpEarned
                if (totalXpEarned > 0L) {
                    _watchXpEarnedEvents.tryEmit(
                        WatchXpNotice(
                            id = System.nanoTime(),
                            xpAmount = totalXpEarned
                        )
                    )
                }
                _uiState.update {
                    outcome.streakState.copy(feedbackMessage = null)
                }
            }
        }
    }

    private val _xpState = MutableStateFlow(repository.loadRoadmapXpState())
    val xpState: StateFlow<RoadmapXpState> = _xpState.asStateFlow()

    private val _userName = MutableStateFlow(repository.getUserName())
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userAvatarUri = MutableStateFlow(repository.getUserAvatarUri())
    val userAvatarUri: StateFlow<String?> = _userAvatarUri.asStateFlow()

    private val _userAvatarPreset = MutableStateFlow(repository.getUserAvatarPreset())
    val userAvatarPreset: StateFlow<Int> = _userAvatarPreset.asStateFlow()

    private val _shieldFarmSeconds = MutableStateFlow(repository.getShieldFarmAccumulatedSeconds())
    val shieldFarmSeconds: StateFlow<Int> = _shieldFarmSeconds.asStateFlow()

    private val _forgeState = MutableStateFlow(repository.loadForgeState())
    val forgeState: StateFlow<ForgeUiState> = _forgeState.asStateFlow()

    private val _likedShortKeys = MutableStateFlow(repository.getLikedShortKeys())
    val likedShortKeys: StateFlow<Set<String>> = _likedShortKeys.asStateFlow()

    private val _savedShortKeys = MutableStateFlow(repository.getSavedShortKeys())
    val savedShortKeys: StateFlow<Set<String>> = _savedShortKeys.asStateFlow()

    private val _purchasedAmbientModeIds = MutableStateFlow(repository.getPurchasedAmbientModeIds())
    val purchasedAmbientModeIds: StateFlow<Set<String>> = _purchasedAmbientModeIds.asStateFlow()

    private val _purchasedAvatarIds = MutableStateFlow(repository.getPurchasedCyberAvatarIds())
    val purchasedAvatarIds: StateFlow<Set<String>> = _purchasedAvatarIds.asStateFlow()

    private val _savedMediaIds = MutableStateFlow(repository.getSavedMediaIds())
    val savedMediaIds: StateFlow<Set<String>> = _savedMediaIds.asStateFlow()

    private val _watchHistory = MutableStateFlow(repository.getWatchHistory())
    val watchHistory: StateFlow<List<VideoProgressInfo>> = _watchHistory.asStateFlow()

    private val _vaultMediaIds = MutableStateFlow(repository.getVaultMediaIds())
    val vaultMediaIds: StateFlow<Set<String>> = _vaultMediaIds.asStateFlow()

    private val _hasAcceptedPrivacyPolicy = MutableStateFlow(repository.hasAcceptedPrivacyPolicy())
    val hasAcceptedPrivacyPolicy: StateFlow<Boolean> = _hasAcceptedPrivacyPolicy.asStateFlow()

    private val _privacyPolicyAcceptedAtMs = MutableStateFlow(repository.getPrivacyPolicyAcceptedAtMs())
    val privacyPolicyAcceptedAtMs: StateFlow<Long> = _privacyPolicyAcceptedAtMs.asStateFlow()

    fun acceptPrivacyPolicy() {
        val acceptedAt = repository.acceptPrivacyPolicy()
        _privacyPolicyAcceptedAtMs.value = acceptedAt
        _hasAcceptedPrivacyPolicy.value = true
    }

    fun updateProfile(name: String, avatarUri: String?, presetId: Int) {
        val safeName = name.trim().ifBlank { "Charfeddine Kahlessenane" }
        repository.saveUserName(safeName)
        repository.saveUserAvatarUri(avatarUri)
        repository.saveUserAvatarPreset(presetId)
        _userName.value = safeName
        _userAvatarUri.value = avatarUri
        _userAvatarPreset.value = presetId
    }

    fun getUserTierBadge(roadmapLevel: Int, isArabic: Boolean): String {
        return when {
            roadmapLevel >= 365 -> "🏆 Yearly Aura Legend (Lvl 365)"
            roadmapLevel >= 200 -> "🎖️ Local System Master (Lvl 200+)"
            roadmapLevel >= 100 -> "✨ Aura Pro Title (Lvl 100+)"
            roadmapLevel >= 50 -> "💎 Acoustic Master (Lvl 50+)"
            roadmapLevel >= 20 -> if (isArabic) "🛡️ مستخدم مميز (المستوى $roadmapLevel)" else "🛡️ Special User (Lvl $roadmapLevel)"
            else -> if (isArabic) "المستوى $roadmapLevel • التأسيسي" else "Level $roadmapLevel • Foundation"
        }
    }

    val milestones = listOf(
        MilestoneItem(
            day = 5,
            title = "Glowing Starter Shield",
            titleArabic = "درع البداية المتوهج",
            description = "Bonus streak shield drop & warm gold aura badge.",
            descriptionArabic = "مكافأة دروع إضافية وشارة توهج ذهبية للملف الشخصي.",
            iconType = "shield"
        ),
        MilestoneItem(
            day = 10,
            title = "Silver Flame Guardian",
            titleArabic = "حارس الشعلة الفضي",
            description = "Awarded 3 extra Streak Shields & silver prestige badge.",
            descriptionArabic = "منح 3 دروع حماية إضافية مع وسام الحارس الفضي في مسار الإنجاز.",
            iconType = "trophy"
        ),
        MilestoneItem(
            day = 15,
            title = "Perseverance Shield Pack",
            titleArabic = "حزمة دروع المثابرة",
            description = "Half-month milestone drop with +3 Streak Shields.",
            descriptionArabic = "إنجاز منتصف الشهر مع مكافأة فورية +3 دروع حماية للسلسلة.",
            iconType = "shield"
        ),
        MilestoneItem(
            day = 20,
            title = "Golden Royal Shield",
            titleArabic = "الدرع الذهبي الملكي",
            description = "Rare Golden Royal crest awarded for 20 consecutive days.",
            descriptionArabic = "وسام الدرع الذهبي الملكي النادر لإنجاز 20 يوماً متتالياً.",
            iconType = "gold"
        ),
        MilestoneItem(
            day = 25,
            title = "Radiant Aura Emblem",
            titleArabic = "وسام الهالة المشعّة",
            description = "Exclusive +5 Shields bonus & luminous champagne crest.",
            descriptionArabic = "شعار هالة ذهبي لامع مع مكافأة +5 دروع في الخزينة.",
            iconType = "sparkle"
        ),
        MilestoneItem(
            day = 30,
            title = "Month-1 Grand Drop",
            titleArabic = "مكافأة الشهر الأول الكبرى",
            description = "Complete 30 days to earn +10 Shields & Month-1 Guardian title.",
            descriptionArabic = "اكتمال 30 يوماً متواصلة مع مكافأة كبرى +10 دروع ووسام حارس الشهر.",
            iconType = "crown"
        ),
        MilestoneItem(
            day = 45,
            title = "Elite Streak Champion",
            titleArabic = "وسام بطل السلسلة المتواصلة",
            description = "45-day dedication trophy & +12 Shields inventory boost.",
            descriptionArabic = "إنجاز 45 يوماً من الاستمرارية مع تعزيز +12 درعاً في الخزينة.",
            iconType = "trophy"
        ),
        MilestoneItem(
            day = 60,
            title = "Legendary Diamond Shield",
            titleArabic = "الدرع الماسي الأسطوري",
            description = "Mythic VIP Diamond crest & 60-day mastery achievement.",
            descriptionArabic = "الوسام الماسي الأسطوري وإتمام 60 يوماً متتالياً من الإنجاز.",
            iconType = "diamond"
        )
    )

    fun getMilestoneStatus(day: Int, currentStreak: Int): MilestoneStatus {
        return when {
            currentStreak >= day -> MilestoneStatus.UNLOCKED
            milestones.firstOrNull { it.day > currentStreak }?.day == day -> MilestoneStatus.CURRENT_TARGET
            else -> MilestoneStatus.LOCKED
        }
    }

    fun tickGenuineWatchTime(seconds: Int = 1, isSeeking: Boolean = false) {
        if (isSeeking) return

        val outcome = repository.tickDailyWatchAndXp(seconds)
        _xpState.value = outcome.xpState
        val totalXpEarned = outcome.watchXpEarned + outcome.streakXpEarned
        if (totalXpEarned > 0L) {
            _watchXpEarnedEvents.tryEmit(
                WatchXpNotice(
                    id = System.nanoTime(),
                    xpAmount = totalXpEarned
                )
            )
        }

        _uiState.update {
            outcome.streakState.copy(feedbackMessage = null)
        }
    }

    fun tickActiveForegroundUsage(seconds: Int = 1) {
        val (updatedState, earnedShield) = repository.tickActiveForegroundUsage(seconds)
        _shieldFarmSeconds.value = repository.getShieldFarmAccumulatedSeconds()
        _forgeState.value = repository.loadForgeState()
        if (earnedShield) {
            _uiState.update { current ->
                current.copy(
                    shieldsCount = updatedState.shieldsCount,
                    feedbackMessage = null
                )
            }
        }
    }

    fun simulateMissedDay() {
        val (protected, _) = repository.consumeFlameShieldOnMissedDay()
        _forgeState.value = repository.loadForgeState()
        _uiState.update { current ->
            val newState = if (protected) {
                current.copy(
                    dailyWatchSeconds = 0,
                    dailyListenSeconds = 0,
                    isGoalCompletedToday = false,
                    feedbackMessage = null
                )
            } else {
                current.copy(
                    streakDays = 0,
                    dailyWatchSeconds = 0,
                    dailyListenSeconds = 0,
                    isGoalCompletedToday = false,
                    feedbackMessage = null
                )
            }
            repository.saveStreakState(newState)
            newState
        }
    }

    fun addShield() {
        _uiState.update { current ->
            val newState = if (current.shieldsCount < current.maxShields) {
                current.copy(
                    shieldsCount = current.shieldsCount + 1,
                    feedbackMessage = null
                )
            } else {
                current.copy(feedbackMessage = null)
            }
            repository.saveStreakState(newState)
            newState
        }
    }

    fun setStreak(days: Int) {
        _uiState.update { current ->
            val newState = current.copy(
                streakDays = days.coerceAtLeast(0),
                feedbackMessage = null
            )
            repository.saveStreakState(newState)
            newState
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    fun getShieldFarmAccumulatedSeconds(): Int = repository.getShieldFarmAccumulatedSeconds()
    fun getShieldsEarnedToday(): Int = repository.getShieldsEarnedToday()
    fun getTotalWatchHours(): Float = repository.getTotalWatchHours()
    fun getTotalTracksListened(): Int = repository.getTotalTracksListened()
    fun incrementTrackListened() = repository.incrementTrackListened()

    fun hasCustomVaultPin(): Boolean = repository.hasCustomVaultPin()
    fun verifyVaultPin(pin: String): Boolean = repository.verifyVaultPin(pin)
    fun saveVaultPin(pin: String): Boolean = repository.saveVaultPin(pin)
    fun getVaultMediaIds(): Set<String> = _vaultMediaIds.value
    fun toggleVaultMedia(id: String): Boolean {
        val result = repository.toggleVaultMedia(id)
        _vaultMediaIds.value = repository.getVaultMediaIds()
        return result
    }

    fun setVideosVaulted(keys: Collection<String>, vaulted: Boolean) {
        _vaultMediaIds.value = repository.setVaultMediaHidden(keys, vaulted)
    }

    fun toggleSavedMedia(mediaId: String, title: String? = null, isArabic: Boolean = false): Boolean {
        val savedNow = repository.toggleSavedMediaId(mediaId)
        _savedMediaIds.value = repository.getSavedMediaIds()
        return savedNow
    }

    fun refreshWatchHistory() {
        _watchHistory.value = repository.getWatchHistory()
    }

    fun removeWatchHistoryItem(id: String, uriString: String?) {
        repository.removeWatchHistoryItem(id, uriString)
        _watchHistory.value = repository.getWatchHistory()
    }

    fun clearWatchHistory(isArabic: Boolean = false) {
        repository.clearWatchHistory()
        _watchHistory.value = emptyList()
    }

    fun getAutoResume(): Boolean = repository.getAutoResumePlayback()
    fun saveAutoResume(enabled: Boolean) = repository.saveAutoResumePlayback(enabled)
    fun getDefaultSpeed(): Float = repository.getDefaultPlaybackSpeed()
    fun saveDefaultSpeed(speed: Float) = repository.saveDefaultPlaybackSpeed(speed)
    fun clearThumbnailCache(): Long = repository.clearThumbnailCache()
    fun exportPreferencesToJson(): String = repository.exportPreferencesToJson()
    fun importPreferencesFromJson(json: String): Boolean {
        val ok = repository.importPreferencesFromJson(json)
        if (ok) {
            _uiState.value = repository.loadInitialState()
            _xpState.value = repository.loadRoadmapXpState()
            _userName.value = repository.getUserName()
            _isFullScreenMode.value = repository.isFullScreenModeEnabled()
            _autoUltraBatterySaver.value = repository.isAutoUltraBatterySaverEnabled()
        }
        return ok
    }

    private val _isPremiumActivated = MutableStateFlow(repository.isPremiumActivated())
    val isPremiumActivated: StateFlow<Boolean> = _isPremiumActivated.asStateFlow()

    fun setPremiumActivated(activated: Boolean, isArabic: Boolean = true) {
        repository.setPremiumActivated(activated)
        _isPremiumActivated.value = activated
        if (!activated) {
            val currentAvatar = cyberAvatarConfig.value.equippedAvatar
            if (currentAvatar != null && !repository.isCyberAvatarPurchased(currentAvatar)) {
                viewModelScope.launch {
                    cyberAvatarRepository.unequipAvatar()
                }
            }
        }
    }

    fun isWifiDirectSharingEnabled(): Boolean = repository.isWifiDirectSharingEnabled()
    fun setWifiDirectSharingEnabled(enabled: Boolean) = repository.setWifiDirectSharingEnabled(enabled)
    fun isSmartNotificationsEnabled(): Boolean = repository.isSmartNotificationsEnabled()
    fun setSmartNotificationsEnabled(enabled: Boolean) = repository.setSmartNotificationsEnabled(enabled)
    fun isBackgroundPlayEnabled(): Boolean = repository.isBackgroundPlayEnabled()
    fun setBackgroundPlayEnabled(enabled: Boolean) = repository.setBackgroundPlayEnabled(enabled)
    fun isPipModeEnabled(): Boolean = repository.isPipModeEnabled()
    fun setPipModeEnabled(enabled: Boolean) = repository.setPipModeEnabled(enabled)

    private val _isEyeProtectionEnabled = MutableStateFlow(repository.isEyeProtectionEnabled())
    val isEyeProtectionEnabled: StateFlow<Boolean> = _isEyeProtectionEnabled.asStateFlow()

    fun isEyeProtectionEnabled(): Boolean = repository.isEyeProtectionEnabled()
    fun setEyeProtectionEnabled(enabled: Boolean) {
        repository.setEyeProtectionEnabled(enabled)
        _isEyeProtectionEnabled.value = enabled
    }

    private val _isFullScreenMode = MutableStateFlow(repository.isFullScreenModeEnabled())
    val isFullScreenMode: StateFlow<Boolean> = _isFullScreenMode.asStateFlow()

    fun setFullScreenModeEnabled(enabled: Boolean) {
        repository.setFullScreenModeEnabled(enabled)
        _isFullScreenMode.value = enabled
    }

    private val _autoUltraBatterySaver = MutableStateFlow(repository.isAutoUltraBatterySaverEnabled())
    val autoUltraBatterySaver: StateFlow<Boolean> = _autoUltraBatterySaver.asStateFlow()

    fun setAutoUltraBatterySaverEnabled(enabled: Boolean) {
        repository.setAutoUltraBatterySaverEnabled(enabled)
        _autoUltraBatterySaver.value = enabled
    }

    private val _liquidGlassConfig = MutableStateFlow(repository.loadLiquidGlassConfig())
    val liquidGlassConfig: StateFlow<LiquidGlassConfig> = _liquidGlassConfig.asStateFlow()

    fun updateLiquidGlassConfig(config: LiquidGlassConfig) {
        repository.saveLiquidGlassConfig(config)
        _liquidGlassConfig.value = config
    }

    fun setLiquidGlassEnabled(enabled: Boolean) {
        val updated = _liquidGlassConfig.value.copy(enabled = enabled)
        updateLiquidGlassConfig(updated)
    }

    fun setLiquidGlassPreset(preset: LiquidGlassPreset) {
        val current = _liquidGlassConfig.value
        val updated = LiquidGlassConfig.fromPreset(
            enabled = true,
            preset = preset,
            cornerRadiusDp = current.cornerRadiusDp
        )
        updateLiquidGlassConfig(updated)
    }

    fun getLastStatusBarHeightDp(): Float = repository.getLastStatusBarHeightDp()
    fun saveLastStatusBarHeightDp(heightDp: Float) = repository.saveLastStatusBarHeightDp(heightDp)

    fun toggleShortLike(videoKey: String) {
        _likedShortKeys.value = repository.toggleShortLike(videoKey)
    }

    fun ensureShortLiked(videoKey: String) {
        _likedShortKeys.value = repository.setShortLiked(videoKey, true)
    }

    fun toggleShortSave(videoKey: String) {
        _savedShortKeys.value = repository.toggleShortSave(videoKey)
    }

    fun getClaimedVaultLevels(): Set<Int> = repository.getClaimedVaultLevels()
    fun isVaultLevelClaimed(level: Int): Boolean = repository.getClaimedVaultLevels().contains(level)

    fun claimVaultLevelReward(level: Int, shieldsToAward: Int): Boolean {
        val success = repository.claimVaultLevelReward(level, shieldsToAward)
        if (success) {
            val updated = repository.loadInitialState()
            _uiState.update {
                it.copy(
                    shieldsCount = updated.shieldsCount,
                    feedbackMessage = null
                )
            }
        }
        return success
    }

    fun claimAllUnlockedVaultRewards(levelsWithRewards: List<Pair<Int, Int>>): Int {
        val count = repository.claimAllUnlockedVaultRewards(levelsWithRewards)
        if (count > 0) {
            val updated = repository.loadInitialState()
            _uiState.update {
                it.copy(
                    shieldsCount = updated.shieldsCount,
                    feedbackMessage = null
                )
            }
        }
        return count
    }

    fun startForge(tier: ForgeKeyTier, isArabic: Boolean = true): Boolean {
        val started = repository.startForge(tier)
        if (started) {
            val updatedStreak = repository.loadInitialState()
            _forgeState.value = repository.loadForgeState()
            _uiState.update {
                it.copy(
                    shieldsCount = updatedStreak.shieldsCount,
                    feedbackMessage = null
                )
            }
        }
        return started
    }

    fun claimForgeKey(tier: ForgeKeyTier, isArabic: Boolean = true): Boolean {
        val claimed = repository.claimForgeKey(tier)
        if (claimed) {
            _forgeState.value = repository.loadForgeState()
        }
        return claimed
    }

    fun cancelForge(tier: ForgeKeyTier, isArabic: Boolean = true): Boolean {
        val cancelled = repository.cancelForge(tier)
        if (cancelled) {
            val updatedStreak = repository.loadInitialState()
            _forgeState.value = repository.loadForgeState()
            _uiState.update {
                it.copy(
                    shieldsCount = updatedStreak.shieldsCount,
                    feedbackMessage = null
                )
            }
        }
        return cancelled
    }

    fun craftFlameShield(
        option: com.example.data.model.FlameShieldCraftOption,
        slotIndex: Int = 0,
        isArabic: Boolean = true
    ): Boolean {
        val started = repository.craftFlameShield(option, slotIndex = slotIndex)
        if (started) {
            val updatedStreak = repository.loadInitialState()
            val updatedForge = repository.loadForgeState()
            _forgeState.value = updatedForge
            _uiState.update {
                it.copy(
                    shieldsCount = updatedStreak.shieldsCount,
                    feedbackMessage = null
                )
            }
        }
        return started
    }

    fun claimFlameShieldCraft(
        slotIndex: Int = 0,
        isArabic: Boolean = true
    ): Boolean {
        val claimed = repository.claimFlameShieldCraft(slotIndex = slotIndex)
        if (claimed) {
            _forgeState.value = repository.loadForgeState()
        }
        return claimed
    }

    fun cancelFlameShieldCraft(
        slotIndex: Int = 0,
        isArabic: Boolean = true
    ): Boolean {
        val cancelled = repository.cancelFlameShieldCraft(slotIndex = slotIndex)
        if (cancelled) {
            val updatedStreak = repository.loadInitialState()
            _forgeState.value = repository.loadForgeState()
            _uiState.update {
                it.copy(
                    shieldsCount = updatedStreak.shieldsCount,
                    feedbackMessage = null
                )
            }
        }
        return cancelled
    }

    fun purchaseAmbientMode(mode: AmbientBlackBlurMode, isArabic: Boolean = true): Boolean {
        val purchased = repository.purchaseAmbientMode(mode)
        if (purchased) {
            val updatedStreak = repository.loadInitialState()
            _forgeState.value = repository.loadForgeState()
            _purchasedAmbientModeIds.value = repository.getPurchasedAmbientModeIds()
            _uiState.update {
                it.copy(
                    shieldsCount = updatedStreak.shieldsCount,
                    feedbackMessage = null
                )
            }
        }
        return purchased
    }

    fun purchaseCyberAvatar(avatar: StoreAvatarItem, isArabic: Boolean = true): Boolean {
        val wasPurchased = repository.isCyberAvatarPurchased(avatar)
        val isPremiumFree = _isPremiumActivated.value && !wasPurchased
        val purchased = repository.purchaseCyberAvatar(avatar)
        if (purchased) {
            val updatedStreak = repository.loadInitialState()
            _forgeState.value = repository.loadForgeState()
            _purchasedAvatarIds.value = repository.getPurchasedCyberAvatarIds()
            repository.saveUserAvatarUri(null)
            _userAvatarUri.value = null
            viewModelScope.launch {
                if (!isPremiumFree) {
                    cyberAvatarRepository.unlockAvatar(avatar, autoEquip = true)
                } else {
                    cyberAvatarRepository.equipAvatar(avatar)
                }
            }
            _uiState.update {
                it.copy(
                    shieldsCount = updatedStreak.shieldsCount,
                    feedbackMessage = null
                )
            }
        }
        return purchased
    }

    fun equipCyberAvatar(avatar: StoreAvatarItem, isArabic: Boolean = true): Boolean {
        if (!repository.isCyberAvatarUnlocked(avatar)) {
            return purchaseCyberAvatar(avatar = avatar, isArabic = isArabic)
        }
        repository.saveUserAvatarUri(null)
        _userAvatarUri.value = null
        viewModelScope.launch {
            cyberAvatarRepository.equipAvatar(avatar)
        }
        return true
    }

    fun clearEquippedCyberAvatar(isArabic: Boolean = true, silent: Boolean = false) {
        viewModelScope.launch {
            cyberAvatarRepository.unequipAvatar()
        }
    }

    fun setCyberAvatarFrameEnabled(enabled: Boolean) {
        viewModelScope.launch {
            cyberAvatarRepository.setAuraFrameEnabled(enabled)
        }
    }
}
