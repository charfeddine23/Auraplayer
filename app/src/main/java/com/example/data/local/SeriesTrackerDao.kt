package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SeriesTrackerDao {

    @Query("SELECT * FROM tracked_series ORDER BY isFavorite DESC, lastUpdatedAtMs DESC")
    fun observeAllSeries(): Flow<List<TrackedSeriesEntity>>

    @Query("SELECT * FROM tracked_series ORDER BY lastUpdatedAtMs DESC")
    suspend fun getAllSeriesOnce(): List<TrackedSeriesEntity>

    @Query("SELECT * FROM tracked_series WHERE seriesId = :seriesId LIMIT 1")
    suspend fun getSeriesById(seriesId: String): TrackedSeriesEntity?

    @Query("SELECT * FROM tracked_episodes ORDER BY seriesId ASC, seasonNumber ASC, episodeNumber ASC")
    fun observeAllEpisodes(): Flow<List<TrackedEpisodeEntity>>

    @Query("SELECT * FROM tracked_episodes WHERE seriesId = :seriesId ORDER BY seasonNumber ASC, episodeNumber ASC")
    suspend fun getEpisodesForSeriesOnce(seriesId: String): List<TrackedEpisodeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSeries(series: TrackedSeriesEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEpisodes(episodes: List<TrackedEpisodeEntity>)

    @Query(
        """
        UPDATE tracked_episodes
        SET isWatched = :watched, watchedAtMs = :watchedAtMs
        WHERE seriesId = :seriesId AND seasonNumber = :seasonNumber AND episodeNumber = :episodeNumber
        """
    )
    suspend fun setEpisodeWatched(
        seriesId: String,
        seasonNumber: Int,
        episodeNumber: Int,
        watched: Boolean,
        watchedAtMs: Long
    )

    @Query(
        """
        UPDATE tracked_episodes
        SET isWatched = :watched, watchedAtMs = :watchedAtMs
        WHERE seriesId = :seriesId AND seasonNumber = :seasonNumber
        """
    )
    suspend fun setSeasonWatched(
        seriesId: String,
        seasonNumber: Int,
        watched: Boolean,
        watchedAtMs: Long
    )

    @Query(
        """
        UPDATE tracked_episodes
        SET isWatched = 1, watchedAtMs = :watchedAtMs
        WHERE seriesId = :seriesId
          AND (seasonNumber < :seasonNumber OR (seasonNumber = :seasonNumber AND episodeNumber <= :episodeNumber))
        """
    )
    suspend fun markUpToEpisodeWatched(
        seriesId: String,
        seasonNumber: Int,
        episodeNumber: Int,
        watchedAtMs: Long
    )

    @Query("UPDATE tracked_series SET watchStatus = :watchStatus, lastUpdatedAtMs = :updatedAtMs WHERE seriesId = :seriesId")
    suspend fun updateWatchStatus(seriesId: String, watchStatus: String, updatedAtMs: Long)

    @Query("UPDATE tracked_series SET userRating = :rating, lastUpdatedAtMs = :updatedAtMs WHERE seriesId = :seriesId")
    suspend fun updateUserRating(seriesId: String, rating: Float, updatedAtMs: Long)

    @Query("UPDATE tracked_series SET isFavorite = :isFavorite, lastUpdatedAtMs = :updatedAtMs WHERE seriesId = :seriesId")
    suspend fun updateFavorite(seriesId: String, isFavorite: Boolean, updatedAtMs: Long)

    @Query("UPDATE tracked_series SET linkedFolderName = :folderName, lastUpdatedAtMs = :updatedAtMs WHERE seriesId = :seriesId")
    suspend fun updateLinkedFolder(seriesId: String, folderName: String?, updatedAtMs: Long)

    @Query("UPDATE tracked_series SET lastUpdatedAtMs = :updatedAtMs WHERE seriesId = :seriesId")
    suspend fun touchSeries(seriesId: String, updatedAtMs: Long)

    @Query("DELETE FROM tracked_episodes WHERE seriesId = :seriesId")
    suspend fun deleteEpisodesForSeries(seriesId: String)

    @Query("DELETE FROM tracked_series WHERE seriesId = :seriesId")
    suspend fun deleteSeriesById(seriesId: String)

    @Transaction
    suspend fun upsertSeriesAndPreserveProgress(
        series: TrackedSeriesEntity,
        freshEpisodes: List<TrackedEpisodeEntity>
    ) {
        val existingSeries = getSeriesById(series.seriesId)
        val existingEpisodes = getEpisodesForSeriesOnce(series.seriesId)
        val watchedMap = existingEpisodes.associateBy { it.seasonNumber to it.episodeNumber }

        val mergedEpisodes = freshEpisodes.map { ep ->
            val old = watchedMap[ep.seasonNumber to ep.episodeNumber]
            if (old != null && old.isWatched) {
                ep.copy(isWatched = true, watchedAtMs = old.watchedAtMs)
            } else {
                ep
            }
        }

        val finalSeries = if (existingSeries != null) {
            series.copy(
                userRating = existingSeries.userRating,
                watchStatus = existingSeries.watchStatus,
                linkedFolderName = existingSeries.linkedFolderName ?: series.linkedFolderName,
                isFavorite = existingSeries.isFavorite,
                addedAtMs = existingSeries.addedAtMs,
                lastUpdatedAtMs = System.currentTimeMillis()
            )
        } else {
            series
        }

        upsertSeries(finalSeries)
        deleteEpisodesForSeries(series.seriesId)
        if (mergedEpisodes.isNotEmpty()) {
            upsertEpisodes(mergedEpisodes)
        }
    }

    @Transaction
    suspend fun deleteSeriesCompletely(seriesId: String) {
        deleteEpisodesForSeries(seriesId)
        deleteSeriesById(seriesId)
    }
}
