package com.example.data.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

data class SubtitleCue(
    val startMs: Long,
    val endMs: Long,
    val text: String
)

object SubtitleParser {

    suspend fun loadFromUri(context: Context, uri: Uri): Pair<String, List<SubtitleCue>> =
        withContext(Dispatchers.IO) {
            val fileName = resolveFileName(context, uri)
            val cues = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    parseStream(stream, fileName)
                } ?: emptyList()
            }.getOrDefault(emptyList())
            fileName to cues
        }

    fun parseStream(inputStream: InputStream, fileNameHint: String = ""): List<SubtitleCue> {
        val rawText = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { it.readText() }
        val cleanText = rawText.removePrefix("\uFEFF")
        val lowerName = fileNameHint.lowercase()
        return when {
            lowerName.endsWith(".ass") || lowerName.endsWith(".ssa") || cleanText.contains("[Events]") ->
                parseAss(cleanText)
            lowerName.endsWith(".vtt") || cleanText.trimStart().startsWith("WEBVTT", ignoreCase = true) ->
                parseSrtOrVtt(cleanText)
            else ->
                parseSrtOrVtt(cleanText)
        }
    }

    fun findActiveCue(cues: List<SubtitleCue>, positionMs: Long): SubtitleCue? {
        if (cues.isEmpty()) return null
        var low = 0
        var high = cues.lastIndex
        while (low <= high) {
            val mid = (low + high) ushr 1
            val cue = cues[mid]
            when {
                positionMs < cue.startMs -> high = mid - 1
                positionMs > cue.endMs -> low = mid + 1
                else -> return cue
            }
        }
        return null
    }

    private fun parseSrtOrVtt(raw: String): List<SubtitleCue> {
        val normalized = raw.replace("\r\n", "\n").replace("\r", "\n")
        val blocks = normalized.split(Regex("\n{2,}"))
        val cues = ArrayList<SubtitleCue>(blocks.size)
        for (block in blocks) {
            val lines = block.lines().map { it.trimEnd() }.filter { it.isNotBlank() }
            if (lines.isEmpty()) continue
            val timingLineIndex = lines.indexOfFirst { it.contains("-->") }
            if (timingLineIndex == -1) continue

            val timingLine = lines[timingLineIndex]
            val arrowParts = timingLine.split("-->")
            if (arrowParts.size < 2) continue
            val startMs = parseTimestampMs(arrowParts[0].trim()) ?: continue
            val endToken = arrowParts[1].trim().split(Regex("\\s+")).firstOrNull().orEmpty()
            val endMs = parseTimestampMs(endToken) ?: continue
            if (endMs <= startMs) continue

            val payload = lines.drop(timingLineIndex + 1)
                .joinToString("\n")
                .let(::stripFormattingTags)
                .trim()
            if (payload.isNotBlank()) {
                cues.add(SubtitleCue(startMs = startMs, endMs = endMs, text = payload))
            }
        }
        return cues.sortedBy { it.startMs }
    }

    private fun parseAss(raw: String): List<SubtitleCue> {
        val cues = ArrayList<SubtitleCue>()
        var inEvents = false
        var startCol = 1
        var endCol = 2
        var textCol = 9

        for (rawLine in raw.replace("\r\n", "\n").replace("\r", "\n").lines()) {
            val line = rawLine.trim()
            if (line.startsWith("[")) {
                inEvents = line.equals("[Events]", ignoreCase = true)
                continue
            }
            if (!inEvents) continue
            if (line.startsWith("Format:", ignoreCase = true)) {
                val cols = line.substringAfter(":").split(",").map { it.trim().lowercase() }
                cols.indexOf("start").takeIf { it >= 0 }?.let { startCol = it }
                cols.indexOf("end").takeIf { it >= 0 }?.let { endCol = it }
                cols.indexOf("text").takeIf { it >= 0 }?.let { textCol = it }
                continue
            }
            if (!line.startsWith("Dialogue:", ignoreCase = true)) continue
            val body = line.substringAfter(":")
            val parts = body.split(",", limit = textCol + 1)
            if (parts.size <= textCol) continue
            val startMs = parseTimestampMs(parts[startCol].trim()) ?: continue
            val endMs = parseTimestampMs(parts[endCol].trim()) ?: continue
            if (endMs <= startMs) continue
            val payload = parts[textCol]
                .replace("\\N", "\n")
                .replace("\\n", "\n")
                .let(::stripFormattingTags)
                .trim()
            if (payload.isNotBlank()) {
                cues.add(SubtitleCue(startMs = startMs, endMs = endMs, text = payload))
            }
        }
        return cues.sortedBy { it.startMs }
    }

    private fun parseTimestampMs(token: String): Long? {
        val clean = token.trim().replace(',', '.')
        val segments = clean.split(':')
        if (segments.size !in 2..3) return null
        return runCatching {
            val hours = if (segments.size == 3) segments[0].toLong() else 0L
            val minutes = segments[if (segments.size == 3) 1 else 0].toLong()
            val secParts = segments.last().split('.')
            val seconds = secParts[0].toLong()
            val msRaw = secParts.getOrNull(1)?.take(3)?.padEnd(3, '0') ?: "000"
            val millis = msRaw.toLong()
            hours * 3_600_000L + minutes * 60_000L + seconds * 1_000L + millis
        }.getOrNull()
    }

    private fun stripFormattingTags(text: String): String {
        return text
            .replace(Regex("\\{[^}]*\\}"), "")
            .replace(Regex("<[^>]*>"), "")
    }

    private fun resolveFileName(context: Context, uri: Uri): String {
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "External Subtitle" } ?: "External Subtitle"
    }
}
