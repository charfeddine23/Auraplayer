package com.example.data.util

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class VideoFrameScrubberCache(
    private val context: Context,
    private val maxFrames: Int = 24
) {
    private val cache = object : LruCache<Long, Bitmap>(maxFrames) {
        override fun sizeOf(key: Long, value: Bitmap): Int = 1
    }
    private val retrieverLock = Mutex()
    private var retriever: MediaMetadataRetriever? = null
    private var activeUri: String? = null

    suspend fun getFrameForTimestamp(uriString: String?, positionMs: Long): Bitmap? {
        if (uriString.isNullOrBlank() || positionMs < 0L) return null
        val bucketMs = (positionMs / 2000L) * 2000L

        if (activeUri == uriString) {
            cache.get(bucketMs)?.takeIf { !it.isRecycled }?.let { return it }
        }

        return withContext(Dispatchers.IO) {
            retrieverLock.withLock {
                if (activeUri != uriString) {
                    releaseRetrieverLocked()
                    cache.evictAll()
                    activeUri = uriString
                }
                cache.get(bucketMs)?.takeIf { !it.isRecycled }?.let { return@withLock it }

                val mr = ensureRetrieverLocked(uriString) ?: return@withLock null
                val raw = runCatching {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
                        mr.getScaledFrameAtTime(
                            bucketMs * 1000L,
                            MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                            320,
                            180
                        )
                    } else {
                        mr.getFrameAtTime(
                            bucketMs * 1000L,
                            MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                        )?.let { full ->
                            val scaled = Bitmap.createScaledBitmap(full, 320, 180, true)
                            if (scaled !== full) full.recycle()
                            scaled
                        }
                    }
                }.getOrNull()

                if (raw != null && !raw.isRecycled) {
                    cache.put(bucketMs, raw)
                }
                raw
            }
        }
    }

    private fun ensureRetrieverLocked(uriString: String): MediaMetadataRetriever? {
        retriever?.let { return it }
        return runCatching {
            val instance = MediaMetadataRetriever()
            instance.setDataSource(context, Uri.parse(uriString))
            retriever = instance
            instance
        }.getOrNull()
    }

    private fun releaseRetrieverLocked() {
        runCatching { retriever?.release() }
        retriever = null
    }

    fun release() {
        runCatching { retriever?.release() }
        retriever = null
        cache.evictAll()
    }
}
