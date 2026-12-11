package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class SeriesWatchStatus(val labelEn: String, val labelAr: String) {
    WATCHING("Watching", "أشاهدها"),
    WATCHLIST("Watchlist", "قائمة الانتظار"),
    COMPLETED("Completed", "مكتمل"),
    ON_HOLD("On Hold", "متوقف مؤقتاً");

    companion object {
        fun fromName(raw: String?): SeriesWatchStatus {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: WATCHING
        }
    }
}

@Entity(tableName = "tracked_series")
data class TrackedSeriesEntity(
    @PrimaryKey val seriesId: String,
    val sourceProvider: String,
    val externalId: Int = 0,
    val malId: Int = 0,
    val title: String,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val overview: String = "",
    val genresText: String = "",
    val statusText: String = "",
    val networkName: String = "",
    val rating: Float = 0f,
    val userRating: Float = 0f,
    val averageRuntimeMinutes: Int = 40,
    val yearText: String = "",
    val watchStatus: String = SeriesWatchStatus.WATCHING.name,
    val linkedFolderName: String? = null,
    val totalEpisodesCount: Int = 0,
    val totalSeasonsCount: Int = 1,
    val isFavorite: Boolean = false,
    val addedAtMs: Long = System.currentTimeMillis(),
    val lastUpdatedAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "tracked_episodes",
    primaryKeys = ["seriesId", "seasonNumber", "episodeNumber"],
    indices = [Index(value = ["seriesId"])]
)
data class TrackedEpisodeEntity(
    val seriesId: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val title: String,
    val overview: String = "",
    val airDate: String = "",
    val runtimeMinutes: Int = 40,
    val stillUrl: String? = null,
    val isWatched: Boolean = false,
    val watchedAtMs: Long = 0L
)
