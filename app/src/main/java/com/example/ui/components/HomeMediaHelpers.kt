package com.example.ui.components

import com.example.R
import com.example.data.model.LocalDeviceVideo
import com.example.data.model.MediaItem
import com.example.data.model.MediaRepository

fun allPulseCatalogMediaItems(): List<MediaItem> {
    val combined = listOf(MediaRepository.heroItem) +
        MediaRepository.pulseOriginals +
        MediaRepository.trendingNow +
        MediaRepository.continueWatchingList +
        MediaRepository.sportsAndLiveList
    return combined.distinctBy { it.id }
}

fun LocalDeviceVideo.toPulseHomeMediaItem(): MediaItem {
    return MediaItem(
        id = id,
        title = formatCleanTitle(title, true),
        titleArabic = formatCleanTitle(title, true),
        subtitleBadge = "OFFLINE • LOCAL",
        episodesFreeBadge = resolutionText,
        year = dateAddedText,
        seasonsOrDuration = durationText,
        maturityRating = "All",
        qualityTag = resolutionText,
        genresText = "$folderName • $sizeText",
        category = "Offline",
        matchScore = 100,
        description = "Offline media ready for instant hardware-accelerated playback.",
        posterRes = if (thumbnailRes != 0) thumbnailRes else R.drawable.img_hero_poster,
        backdropRes = if (thumbnailRes != 0) thumbnailRes else R.drawable.img_hero_poster,
        uriString = uriString
    )
}
