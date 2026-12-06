package com.example.data.update

import android.app.DownloadManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.zip.ZipFile

data class AppUpdateInfo(
    val versionName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val releaseSizeBytes: Long = -1L,
    val releasePageUrl: String,
    val apkDownloadUrl: String? = null,
    val apkFileName: String? = null,
    val publishedAt: String? = null
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(val updateInfo: AppUpdateInfo) : UpdateCheckResult()
    object UpToDate : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

data class InAppUpdateDownloadState(
    val isDownloading: Boolean = false,
    val bytesDownloaded: Long = 0L,
    val totalBytesToDownload: Long = -1L,
    val speedBytesPerSec: Long = 0L,
    val isDownloadedReady: Boolean = false,
    val downloadedFilePath: String? = null,
    val downloadedDownloadsUri: String? = null,
    val downloadedFileName: String? = null,
    val savedToPublicDownloads: Boolean = false,
    val errorMessage: String? = null
) {
    val downloadProgress: Float
        get() = if (totalBytesToDownload > 0L) {
            (bytesDownloaded.toFloat() / totalBytesToDownload.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

    val progressPercent: Int
        get() = (downloadProgress * 100f).toInt().coerceIn(0, 100)
}

object AppUpdateChecker {
    const val REPO_OWNER = "charfeddine23"
    const val REPO_NAME = "Auraplayer"
    const val REPO_URL = "https://github.com/$REPO_OWNER/$REPO_NAME"
    private const val RELEASES_API_URL =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases?per_page=15"
    private const val RELEASES_LATEST_API_URL =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"
    private const val TAGS_API_URL =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/tags?per_page=15"
    private const val CONTENTS_API_URL =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/contents"
    private const val RELEASES_ATOM_URL =
        "$REPO_URL/releases.atom"
    private const val TAGS_ATOM_URL =
        "$REPO_URL/tags.atom"

    private val V_DOTTED_VERSION_REGEX = Regex("""(?i)(?:^|[^a-z0-9])v(\d+(?:\.\d+)+)""")
    private val VERSION_REGEX = Regex("""(\d+(?:\.\d+)+)""")
    private val SINGLE_V_REGEX = Regex("""(?i)(?:^|[^a-z0-9])v(\d{1,5})(?:$|[^a-z0-9])""")
    private val APK_LINK_REGEX = Regex(
        """href="(?:https://github\.com)?(/$REPO_OWNER/$REPO_NAME/releases/download/[^"]+\.apk)"""",
        RegexOption.IGNORE_CASE
    )
    private val RELEASE_TAG_LINK_REGEX = Regex(
        """href="(?:https://github\.com)?/$REPO_OWNER/$REPO_NAME/releases/tag/([^"#?]+)"""",
        RegexOption.IGNORE_CASE
    )
    private val ATOM_ENTRY_REGEX = Regex("""<entry\b[^>]*>(.*?)</entry>""", RegexOption.DOT_MATCHES_ALL)

    private const val MAX_METADATA_BYTES = 1024 * 1024

    private data class UpdateCandidate(
        val info: AppUpdateInfo,
        val versionCode: Int? = null
    )

    private val apiClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    private val downloadClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    private val downloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var activeDownloadJob: Job? = null

    private val _downloadState = MutableStateFlow(InAppUpdateDownloadState())
    val downloadState: StateFlow<InAppUpdateDownloadState> = _downloadState.asStateFlow()

    suspend fun checkForUpdates(
        currentVersion: String = BuildConfig.VERSION_NAME,
        currentVersionCode: Int = BuildConfig.VERSION_CODE
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        var lastHttpError: String? = null
        var sawSuccessfulEndpoint = false
        var apiRateLimited = false

        // 1. Inspect GitHub Releases REST API (catches stable releases and pre-releases)
        try {
            apiClient.newCall(buildGitHubApiRequest(RELEASES_API_URL)).execute().use { response ->
                if (response.isSuccessful) {
                    sawSuccessfulEndpoint = true
                    val body = readBoundedBody(response)
                    if (body.isNotBlank()) {
                        val array = JSONArray(body)
                        var bestCandidate: UpdateCandidate? = null
                        for (i in 0 until array.length()) {
                            val releaseObj = array.optJSONObject(i) ?: continue
                            if (releaseObj.optBoolean("draft", false)) continue
                            val candidate = parseReleaseCandidate(releaseObj, currentVersion, currentVersionCode)
                                ?: continue
                            if (bestCandidate == null || isCandidateNewer(candidate, bestCandidate)) {
                                bestCandidate = candidate
                            }
                        }
                        if (bestCandidate != null) {
                            return@withContext UpdateCheckResult.UpdateAvailable(bestCandidate.info)
                        }
                    }
                } else {
                    if (response.code == 403 || response.code == 429) {
                        apiRateLimited = true
                    }
                    lastHttpError = "HTTP ${response.code}"
                }
            }
        } catch (e: Exception) {
            lastHttpError = e.localizedMessage ?: "Network unavailable"
        }

        // 2. Direct /releases/latest API check (skipped if GitHub REST API is already rate-limited)
        if (!apiRateLimited) {
            try {
                apiClient.newCall(buildGitHubApiRequest(RELEASES_LATEST_API_URL)).execute().use { response ->
                    if (response.isSuccessful) {
                        sawSuccessfulEndpoint = true
                        val body = readBoundedBody(response)
                        if (body.isNotBlank()) {
                            val json = JSONObject(body)
                            val parsed = parseReleaseObject(json, currentVersion, currentVersionCode)
                            if (parsed is UpdateCheckResult.UpdateAvailable) {
                                return@withContext parsed
                            }
                        }
                    } else {
                        if (response.code == 403 || response.code == 429) {
                            apiRateLimited = true
                        }
                        if (lastHttpError == null) lastHttpError = "HTTP ${response.code}"
                    }
                }
            } catch (e: Exception) {
                if (lastHttpError == null) lastHttpError = e.localizedMessage
            }
        }

        // 3. GitHub Atom feeds (releases.atom & tags.atom — bypass REST API rate limits & include pre-releases)
        runCatching {
            checkViaAtomFeeds(currentVersion, currentVersionCode)
        }.getOrNull()?.let { atomResult ->
            if (atomResult is UpdateCheckResult.UpdateAvailable) {
                return@withContext atomResult
            }
            if (atomResult is UpdateCheckResult.UpToDate) {
                sawSuccessfulEndpoint = true
            }
        }

        // 4. HTML redirect & releases page fallback (bypasses GitHub API rate-limit 403/429)
        runCatching {
            checkViaGitHubWebRelease(currentVersion, currentVersionCode)
        }.getOrNull()?.let { webResult ->
            if (webResult is UpdateCheckResult.UpdateAvailable) {
                return@withContext webResult
            }
            if (webResult is UpdateCheckResult.UpToDate) {
                sawSuccessfulEndpoint = true
            }
        }

        // 5. Raw branch manifests, app/build.gradle(.kts), and root APK scan
        runCatching {
            checkViaRawManifests(currentVersion, currentVersionCode, skipGitHubApi = apiRateLimited)
        }.getOrNull()?.let { manifestResult ->
            if (manifestResult is UpdateCheckResult.UpdateAvailable) {
                return@withContext manifestResult
            }
            if (manifestResult is UpdateCheckResult.UpToDate) {
                sawSuccessfulEndpoint = true
            }
        }

        // 6. GitHub Tags REST API fallback (skipped if REST API is rate-limited)
        if (!apiRateLimited) {
            try {
                apiClient.newCall(buildGitHubApiRequest(TAGS_API_URL)).execute().use { response ->
                    if (response.isSuccessful) {
                        sawSuccessfulEndpoint = true
                        val body = readBoundedBody(response)
                        if (body.isNotBlank()) {
                            val tags = JSONArray(body)
                            var bestTagName: String? = null
                            var bestVersion: String? = null
                            var bestCode: Int? = null
                            for (i in 0 until tags.length()) {
                                val tagObj = tags.optJSONObject(i) ?: continue
                                val tagName = tagObj.optString("name", "").trim()
                                val tagCode = extractVersionCodeHint(tagName)
                                val clean = extractVersionToken(tagName)
                                    ?: tagCode?.toString()
                                    ?: continue
                                if (isVersionOrBuildNewer(clean, tagCode, currentVersion, currentVersionCode)) {
                                    if (bestVersion == null ||
                                        isCandidateNewerParts(clean, tagCode, bestVersion, bestCode)
                                    ) {
                                        bestVersion = clean
                                        bestTagName = tagName
                                        bestCode = tagCode
                                    }
                                }
                            }
                            if (bestVersion != null && bestTagName != null) {
                                val apkAsset = fetchExpandedAssetsApk(bestTagName)
                                return@withContext UpdateCheckResult.UpdateAvailable(
                                    AppUpdateInfo(
                                        versionName = bestVersion,
                                        releaseTitle = "v$bestVersion",
                                        releaseNotes = "",
                                        releaseSizeBytes = -1L,
                                        releasePageUrl = "$REPO_URL/releases/tag/${Uri.encode(bestTagName)}",
                                        apkDownloadUrl = apkAsset?.first,
                                        apkFileName = apkAsset?.second
                                    )
                                )
                            }
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }

        if (sawSuccessfulEndpoint) {
            UpdateCheckResult.UpToDate
        } else {
            UpdateCheckResult.Error(lastHttpError ?: "Network unavailable")
        }
    }

    internal fun parseReleaseObject(
        json: JSONObject,
        currentVersion: String = BuildConfig.VERSION_NAME,
        currentVersionCode: Int = BuildConfig.VERSION_CODE
    ): UpdateCheckResult? {
        val tagName = json.optString("tag_name", "").trim()
        val releaseName = json.optString("name", "").trim()
        val notes = json.optString("body", "").trim()
        val htmlUrl = json.optString("html_url", "").ifBlank { "$REPO_URL/releases/latest" }
        val publishedAt = json.optString("published_at", "").takeIf { it.isNotBlank() }

        var apkUrl: String? = null
        var apkName: String? = null
        var assetSize = -1L

        val assets = json.optJSONArray("assets")
        if (assets != null) {
            var fallbackApkUrl: String? = null
            var fallbackApkName: String? = null
            var fallbackSize = -1L

            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name", "").trim()
                val contentType = asset.optString("content_type", "").trim()
                val dlUrl = asset.optString("browser_download_url", "").trim()
                val size = asset.optLong("size", -1L)
                val isApk = name.endsWith(".apk", ignoreCase = true) ||
                    contentType.equals("application/vnd.android.package-archive", ignoreCase = true)

                if (isApk && dlUrl.startsWith("https://", ignoreCase = true)) {
                    val isDebugAsset = name.contains("debug", ignoreCase = true)
                    if (!isDebugAsset) {
                        apkUrl = dlUrl
                        apkName = name.ifBlank { "Auraplayer.apk" }
                        assetSize = size
                        break
                    } else if (fallbackApkUrl == null) {
                        fallbackApkUrl = dlUrl
                        fallbackApkName = name.ifBlank { "Auraplayer.apk" }
                        fallbackSize = size
                    }
                } else if (assetSize <= 0L && size > 0L) {
                    assetSize = size
                }
            }

            if (apkUrl == null && fallbackApkUrl != null) {
                apkUrl = fallbackApkUrl
                apkName = fallbackApkName
                assetSize = fallbackSize
            }
        }

        val remoteBuildCode = extractVersionCodeHint(tagName, releaseName, notes, apkName.orEmpty())
        val cleanRemote = pickBestVersionToken(tagName, releaseName, apkName)
            ?: remoteBuildCode?.toString()
            ?: return null

        if (!isVersionOrBuildNewer(cleanRemote, remoteBuildCode, currentVersion, currentVersionCode)) {
            return UpdateCheckResult.UpToDate
        }

        return UpdateCheckResult.UpdateAvailable(
            AppUpdateInfo(
                versionName = cleanRemote,
                releaseTitle = releaseName.ifBlank { "v$cleanRemote" },
                releaseNotes = notes,
                releaseSizeBytes = assetSize,
                releasePageUrl = htmlUrl,
                apkDownloadUrl = apkUrl,
                apkFileName = apkName,
                publishedAt = publishedAt
            )
        )
    }

    private fun parseReleaseCandidate(
        json: JSONObject,
        currentVersion: String,
        currentVersionCode: Int
    ): UpdateCandidate? {
        val result = parseReleaseObject(json, currentVersion, currentVersionCode)
        if (result !is UpdateCheckResult.UpdateAvailable) return null
        val remoteBuildCode = extractVersionCodeHint(
            json.optString("tag_name", ""),
            json.optString("name", ""),
            json.optString("body", ""),
            result.updateInfo.apkFileName.orEmpty()
        )
        return UpdateCandidate(info = result.updateInfo, versionCode = remoteBuildCode)
    }

    private fun checkViaAtomFeeds(
        currentVersion: String,
        currentVersionCode: Int
    ): UpdateCheckResult? {
        var sawSuccessfulFeed = false
        var bestCandidate: UpdateCandidate? = null

        for (feedUrl in listOf(RELEASES_ATOM_URL, TAGS_ATOM_URL)) {
            val req = buildWebRequest(feedUrl)
            runCatching {
                apiClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use
                    sawSuccessfulFeed = true
                    val xml = readBoundedBody(resp)
                    if (xml.isBlank()) return@use

                    val entries = ATOM_ENTRY_REGEX.findAll(xml).map { it.groupValues[1] }.toList()
                    for (entry in entries.take(15)) {
                        val title = extractXmlTagText(entry, "title").trim()
                        val contentRaw = extractXmlTagText(entry, "content")
                        val contentText = stripHtmlToPlainText(contentRaw)
                        val updated = extractXmlTagText(entry, "updated").trim().takeIf { it.isNotBlank() }
                        val hrefMatch = Regex("""<link\b[^>]*href="([^"]+)"""", RegexOption.IGNORE_CASE)
                            .find(entry)?.groupValues?.getOrNull(1)
                            ?.let(::unescapeXmlEntities)
                        val idText = extractXmlTagText(entry, "id").trim()

                        val rawTag = when {
                            hrefMatch != null && hrefMatch.contains("/releases/tag/") ->
                                Uri.decode(hrefMatch.substringAfter("/releases/tag/").substringBefore("?").substringBefore("#"))
                            idText.contains("/") -> idText.substringAfterLast("/")
                            else -> title
                        }.trim()

                        val remoteBuildCode = extractVersionCodeHint(rawTag, title, contentText)
                        val cleanRemote = pickBestVersionToken(rawTag, title)
                            ?: remoteBuildCode?.toString()
                            ?: continue

                        if (!isVersionOrBuildNewer(cleanRemote, remoteBuildCode, currentVersion, currentVersionCode)) {
                            continue
                        }

                        val pageUrl = when {
                            hrefMatch != null && hrefMatch.startsWith("https://", ignoreCase = true) -> hrefMatch
                            hrefMatch != null && hrefMatch.startsWith("/") -> "https://github.com$hrefMatch"
                            rawTag.isNotBlank() -> "$REPO_URL/releases/tag/${Uri.encode(rawTag)}"
                            else -> "$REPO_URL/releases/latest"
                        }

                        val candidate = UpdateCandidate(
                            info = AppUpdateInfo(
                                versionName = cleanRemote,
                                releaseTitle = title.ifBlank { "v$cleanRemote" },
                                releaseNotes = contentText.take(1200),
                                releaseSizeBytes = -1L,
                                releasePageUrl = pageUrl,
                                apkDownloadUrl = null,
                                apkFileName = null,
                                publishedAt = updated
                            ),
                            versionCode = remoteBuildCode
                        )
                        val prevBest = bestCandidate
                        if (prevBest == null || isCandidateNewer(candidate, prevBest)) {
                            bestCandidate = candidate
                        }
                    }
                }
            }
            val resolvedBest = bestCandidate
            if (resolvedBest != null) {
                val chosen = resolvedBest.info
                val tagFromUrl = chosen.releasePageUrl.substringAfter("/releases/tag/", "")
                    .substringBefore("?").substringBefore("#")
                    .let { Uri.decode(it) }
                val apkAsset = tagFromUrl.takeIf { it.isNotBlank() }?.let(::fetchExpandedAssetsApk)
                return UpdateCheckResult.UpdateAvailable(
                    chosen.copy(
                        apkDownloadUrl = apkAsset?.first,
                        apkFileName = apkAsset?.second
                    )
                )
            }
        }

        return if (sawSuccessfulFeed) UpdateCheckResult.UpToDate else null
    }

    private fun checkViaGitHubWebRelease(
        currentVersion: String,
        currentVersionCode: Int
    ): UpdateCheckResult? {
        apiClient.newCall(buildWebRequest("$REPO_URL/releases/latest")).execute().use { response ->
            if (!response.isSuccessful) return null
            val finalUrl = response.request.url.toString()
            val html = readBoundedBody(response)
            val marker = "/releases/tag/"
            val idx = finalUrl.indexOf(marker)

            if (idx >= 0) {
                val rawTag = Uri.decode(
                    finalUrl.substring(idx + marker.length).substringBefore("?").substringBefore("#")
                )
                val pageTitle = Regex("""<title>(.*?)</title>""", RegexOption.IGNORE_CASE)
                    .find(html)?.groupValues?.getOrNull(1).orEmpty()
                val htmlText = stripHtmlToPlainText(html)
                val remoteCode = extractVersionCodeHint(rawTag, pageTitle, htmlText)
                val apkAsset = fetchExpandedAssetsApk(rawTag) ?: extractApkFromHtml(html)
                val cleanRemote = pickBestVersionToken(rawTag, pageTitle, apkAsset?.second)
                    ?: remoteCode?.toString()
                    ?: return null

                if (!isVersionOrBuildNewer(cleanRemote, remoteCode, currentVersion, currentVersionCode)) {
                    return UpdateCheckResult.UpToDate
                }

                return UpdateCheckResult.UpdateAvailable(
                    AppUpdateInfo(
                        versionName = cleanRemote,
                        releaseTitle = "v$cleanRemote",
                        releaseNotes = "",
                        releaseSizeBytes = -1L,
                        releasePageUrl = finalUrl,
                        apkDownloadUrl = apkAsset?.first,
                        apkFileName = apkAsset?.second
                    )
                )
            }

            // If /releases/latest landed on /releases (e.g. only pre-releases or tags exist), scan HTML links
            var bestTag: String? = null
            var bestVer: String? = null
            var bestCode: Int? = null
            val tagMatches = RELEASE_TAG_LINK_REGEX.findAll(html).map { Uri.decode(it.groupValues[1]) }.distinct()
            for (rawTag in tagMatches) {
                val code = extractVersionCodeHint(rawTag)
                val ver = extractVersionToken(rawTag) ?: code?.toString() ?: continue
                if (isVersionOrBuildNewer(ver, code, currentVersion, currentVersionCode)) {
                    if (bestVer == null || isCandidateNewerParts(ver, code, bestVer, bestCode)) {
                        bestVer = ver
                        bestTag = rawTag
                        bestCode = code
                    }
                }
            }

            if (bestVer != null && bestTag != null) {
                val apkAsset = fetchExpandedAssetsApk(bestTag) ?: extractApkFromHtml(html)
                return UpdateCheckResult.UpdateAvailable(
                    AppUpdateInfo(
                        versionName = bestVer,
                        releaseTitle = "v$bestVer",
                        releaseNotes = "",
                        releaseSizeBytes = -1L,
                        releasePageUrl = "$REPO_URL/releases/tag/${Uri.encode(bestTag)}",
                        apkDownloadUrl = apkAsset?.first,
                        apkFileName = apkAsset?.second
                    )
                )
            }

            return UpdateCheckResult.UpToDate
        }
    }

    private fun extractApkFromHtml(html: String): Pair<String, String>? {
        val matches = APK_LINK_REGEX.findAll(html).map { it.groupValues[1] }.toList()
        val preferredPath = matches.firstOrNull { !it.contains("debug", ignoreCase = true) }
            ?: matches.firstOrNull()
            ?: return null
        val fullUrl = "https://github.com$preferredPath"
        val fileName = preferredPath.substringAfterLast("/").ifBlank { "Auraplayer.apk" }
        return fullUrl to fileName
    }

    private fun fetchExpandedAssetsApk(rawTag: String): Pair<String, String>? {
        val encodedTag = Uri.encode(rawTag)
        val url = "$REPO_URL/releases/expanded_assets/$encodedTag"
        return runCatching {
            apiClient.newCall(buildWebRequest(url)).execute().use { response ->
                if (!response.isSuccessful) return null
                val html = readBoundedBody(response)
                extractApkFromHtml(html)
            }
        }.getOrNull()
    }

    private fun checkViaRawManifests(
        currentVersion: String,
        currentVersionCode: Int,
        skipGitHubApi: Boolean = false
    ): UpdateCheckResult? {
        val branches = listOf("main", "master")
        val manifestNames = listOf(
            "version.json",
            "update.json",
            "app/release/output-metadata.json",
            "app/build.gradle.kts",
            "app/build.gradle"
        )
        val cacheBuster = System.currentTimeMillis() / 30_000L
        var bestCandidate: UpdateCandidate? = null
        var sawSuccessfulFile = false

        for (branch in branches) {
            for (manifestPath in manifestNames) {
                val rawUrl = "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/$branch/$manifestPath?t=$cacheBuster"
                val req = buildWebRequest(rawUrl)

                val candidateOrUpToDate = runCatching {
                    apiClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use null
                        sawSuccessfulFile = true
                        val body = readBoundedBody(resp)
                        if (body.isBlank()) return@use null

                        when {
                            manifestPath.endsWith("output-metadata.json") -> {
                                val json = JSONObject(body)
                                val elements = json.optJSONArray("elements") ?: return@use null
                                val first = elements.optJSONObject(0) ?: return@use null
                                val vName = first.optString("versionName", "").trim()
                                val vCode = first.optInt("versionCode", -1).takeIf { it > 0 }
                                val outputFile = first.optString("outputFile", "").trim()
                                val clean = extractVersionToken(vName) ?: vName
                                if (clean.isBlank()) return@use null
                                if (!isVersionOrBuildNewer(clean, vCode, currentVersion, currentVersionCode)) {
                                    return@use null
                                }
                                val apkUrl = if (outputFile.endsWith(".apk", true)) {
                                    "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/$branch/app/release/$outputFile"
                                } else null
                                UpdateCandidate(
                                    info = AppUpdateInfo(
                                        versionName = clean,
                                        releaseTitle = "v$clean",
                                        releaseNotes = "",
                                        releasePageUrl = "$REPO_URL/releases/latest",
                                        apkDownloadUrl = apkUrl,
                                        apkFileName = outputFile.ifBlank { "Auraplayer-v$clean.apk" }
                                    ),
                                    versionCode = vCode
                                )
                            }

                            manifestPath.endsWith(".gradle.kts") || manifestPath.endsWith(".gradle") -> {
                                val gradleVerName = Regex("""versionName\s*=?\s*["']([^"']+)["']""")
                                    .find(body)?.groupValues?.getOrNull(1)?.trim().orEmpty()
                                val gradleVerCode = Regex("""versionCode\s*=?\s*(\d+)""")
                                    .find(body)?.groupValues?.getOrNull(1)?.toIntOrNull()
                                val clean = extractVersionToken(gradleVerName) ?: gradleVerName
                                if (clean.isBlank() && gradleVerCode == null) return@use null
                                val effectiveVer = clean.ifBlank { currentVersion }
                                if (!isVersionOrBuildNewer(effectiveVer, gradleVerCode, currentVersion, currentVersionCode)) {
                                    return@use null
                                }
                                val releaseTag = "v$effectiveVer"
                                val apkAsset = fetchExpandedAssetsApk(releaseTag)
                                UpdateCandidate(
                                    info = AppUpdateInfo(
                                        versionName = clean.ifBlank { "Build $gradleVerCode" },
                                        releaseTitle = "v${clean.ifBlank { gradleVerCode.toString() }}",
                                        releaseNotes = "",
                                        releasePageUrl = if (apkAsset != null) {
                                            "$REPO_URL/releases/tag/${Uri.encode(releaseTag)}"
                                        } else {
                                            "$REPO_URL/releases/latest"
                                        },
                                        apkDownloadUrl = apkAsset?.first,
                                        apkFileName = apkAsset?.second
                                    ),
                                    versionCode = gradleVerCode
                                )
                            }

                            else -> {
                                val json = JSONObject(body)
                                val vNameRaw = json.optString("versionName",
                                    json.optString("version", json.optString("latestVersion", ""))
                                ).trim()
                                val vCode = json.optInt("versionCode", -1).takeIf { it > 0 }
                                val clean = extractVersionToken(vNameRaw) ?: vNameRaw
                                if (clean.isBlank() && vCode == null) return@use null
                                val effectiveVer = clean.ifBlank { currentVersion }
                                if (!isVersionOrBuildNewer(effectiveVer, vCode, currentVersion, currentVersionCode)) {
                                    return@use null
                                }
                                val apkUrl = json.optString("apkUrl",
                                    json.optString("downloadUrl", json.optString("url", ""))
                                ).trim().takeIf { it.startsWith("https://", true) }
                                val notes = json.optString("releaseNotes",
                                    json.optString("notes", json.optString("changelog", ""))
                                ).trim()
                                UpdateCandidate(
                                    info = AppUpdateInfo(
                                        versionName = clean.ifBlank { "Build $vCode" },
                                        releaseTitle = "v${clean.ifBlank { vCode.toString() }}",
                                        releaseNotes = notes,
                                        releasePageUrl = "$REPO_URL/releases/latest",
                                        apkDownloadUrl = apkUrl,
                                        apkFileName = apkUrl?.substringAfterLast("/")?.ifBlank { "Auraplayer-v$effectiveVer.apk" }
                                    ),
                                    versionCode = vCode
                                )
                            }
                        }
                    }
                }.getOrNull()

                if (candidateOrUpToDate != null &&
                    (bestCandidate == null || isCandidateNewer(candidateOrUpToDate, bestCandidate))
                ) {
                    bestCandidate = candidateOrUpToDate
                }
            }
        }

        // Also scan root repository contents for directly uploaded .apk files (if REST API is not rate-limited)
        if (!skipGitHubApi) {
            runCatching {
                apiClient.newCall(buildGitHubApiRequest(CONTENTS_API_URL)).execute().use { resp ->
                    if (!resp.isSuccessful) return@use
                    sawSuccessfulFile = true
                    val arr = JSONArray(readBoundedBody(resp))
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val name = obj.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            val dlUrl = obj.optString("download_url", "").takeIf { it.startsWith("https://", true) }
                            val verCode = extractVersionCodeHint(name)
                            val ver = extractVersionToken(name) ?: verCode?.toString() ?: continue
                            if (isVersionOrBuildNewer(ver, verCode, currentVersion, currentVersionCode)) {
                                val cand = UpdateCandidate(
                                    info = AppUpdateInfo(
                                        versionName = ver,
                                        releaseTitle = "v$ver",
                                        releaseNotes = "",
                                        releaseSizeBytes = obj.optLong("size", -1L),
                                        releasePageUrl = obj.optString("html_url", REPO_URL),
                                        apkDownloadUrl = dlUrl,
                                        apkFileName = name
                                    ),
                                    versionCode = verCode
                                )
                                val prevBest = bestCandidate
                                if (prevBest == null || isCandidateNewer(cand, prevBest)) {
                                    bestCandidate = cand
                                }
                            }
                        }
                    }
                }
            }
        }

        val resolvedBest = bestCandidate
        return when {
            resolvedBest != null -> UpdateCheckResult.UpdateAvailable(resolvedBest.info)
            sawSuccessfulFile -> UpdateCheckResult.UpToDate
            else -> null
        }
    }

    fun startInAppDownload(context: Context, updateInfo: AppUpdateInfo) {
        val appContext = context.applicationContext
        activeDownloadJob?.cancel()
        activeDownloadJob = downloadScope.launch {
            _downloadState.value = InAppUpdateDownloadState(
                isDownloading = true,
                totalBytesToDownload = updateInfo.releaseSizeBytes
            )

            val resolvedUrl = resolveDirectApkUrl(updateInfo)
            if (resolvedUrl.isNullOrBlank()) {
                _downloadState.value = InAppUpdateDownloadState(
                    isDownloading = false,
                    errorMessage = "NO_DIRECT_APK_ASSET"
                )
                return@launch
            }

            try {
                val fileName = sanitizeApkFileName(
                    updateInfo.apkFileName
                        ?: resolvedUrl.substringAfterLast("/").substringBefore("?")
                        ?: "Auraplayer-v${updateInfo.versionName}.apk",
                    updateInfo.versionName
                )
                val sharedDir = File(appContext.filesDir, "shared").apply { mkdirs() }
                // Clean older update APKs to keep storage lean
                sharedDir.listFiles()?.forEach { old ->
                    if (old.name.endsWith(".apk", ignoreCase = true) && old.name != fileName) {
                        old.delete()
                    }
                }
                val destFile = File(sharedDir, fileName)
                val tempFile = File(sharedDir, "$fileName.part")
                if (tempFile.exists()) tempFile.delete()

                val request = Request.Builder()
                    .url(resolvedUrl)
                    .header("User-Agent", "AuraPulse-Android/${BuildConfig.VERSION_NAME}")
                    .header("Accept", "application/octet-stream, */*")
                    .build()

                downloadClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        _downloadState.value = InAppUpdateDownloadState(
                            isDownloading = false,
                            errorMessage = "HTTP ${response.code}"
                        )
                        return@launch
                    }

                    val body = response.body ?: run {
                        _downloadState.value = InAppUpdateDownloadState(
                            isDownloading = false,
                            errorMessage = "Empty download stream"
                        )
                        return@launch
                    }

                    val contentLength = body.contentLength().takeIf { it > 0L }
                        ?: updateInfo.releaseSizeBytes
                    var totalDownloaded = 0L

                    body.byteStream().use { input ->
                        FileOutputStream(tempFile).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            var lastEmitTime = System.currentTimeMillis()
                            var lastSpeedSampleBytes = 0L
                            var currentSpeed = 0L

                            while (isActive) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                totalDownloaded += read

                                val now = System.currentTimeMillis()
                                val elapsed = now - lastEmitTime
                                if (elapsed >= 120L) {
                                    val deltaBytes = totalDownloaded - lastSpeedSampleBytes
                                    currentSpeed = ((deltaBytes * 1000L) / elapsed.coerceAtLeast(1L))
                                    lastEmitTime = now
                                    lastSpeedSampleBytes = totalDownloaded
                                    _downloadState.update {
                                        it.copy(
                                            isDownloading = true,
                                            bytesDownloaded = totalDownloaded,
                                            totalBytesToDownload = contentLength,
                                            speedBytesPerSec = currentSpeed,
                                            errorMessage = null
                                        )
                                    }
                                }
                            }
                            output.flush()
                        }
                    }

                    if (!isActive) {
                        tempFile.delete()
                        _downloadState.value = InAppUpdateDownloadState()
                        return@launch
                    }

                    if (contentLength > 0L && totalDownloaded < contentLength) {
                        tempFile.delete()
                        _downloadState.value = InAppUpdateDownloadState(
                            isDownloading = false,
                            errorMessage = "INCOMPLETE_DOWNLOAD:$totalDownloaded:$contentLength"
                        )
                        return@launch
                    }

                    val validationError = validateDownloadedApk(appContext, tempFile)
                    if (validationError != null) {
                        tempFile.delete()
                        _downloadState.value = InAppUpdateDownloadState(
                            isDownloading = false,
                            errorMessage = validationError
                        )
                        return@launch
                    }

                    if (destFile.exists()) destFile.delete()
                    if (!tempFile.renameTo(destFile)) {
                        tempFile.copyTo(destFile, overwrite = true)
                        tempFile.delete()
                    }

                    val downloadsUri = saveApkToPublicDownloads(appContext, destFile, fileName)

                    _downloadState.value = InAppUpdateDownloadState(
                        isDownloading = false,
                        bytesDownloaded = destFile.length(),
                        totalBytesToDownload = destFile.length(),
                        isDownloadedReady = true,
                        downloadedFilePath = destFile.absolutePath,
                        downloadedDownloadsUri = downloadsUri?.toString(),
                        downloadedFileName = fileName,
                        savedToPublicDownloads = downloadsUri != null,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _downloadState.value = InAppUpdateDownloadState(
                    isDownloading = false,
                    errorMessage = e.localizedMessage ?: "Download failed"
                )
            }
        }
    }

    fun cancelInAppDownload() {
        activeDownloadJob?.cancel()
        activeDownloadJob = null
        _downloadState.value = InAppUpdateDownloadState()
    }

    fun resetDownloadState() {
        if (!_downloadState.value.isDownloading) {
            _downloadState.value = InAppUpdateDownloadState()
        }
    }

    fun canInstallPackagesDirectly(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true
        return runCatching {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_PERMISSIONS
                )
            }
            info.requestedPermissions?.contains(android.Manifest.permission.REQUEST_INSTALL_PACKAGES) == true
        }.getOrDefault(false)
    }

    /**
     * Opens the downloaded APK directly when permitted (< Android O or install permission granted),
     * or opens the system Files / Downloads folder where the user can tap the verified APK to install
     * without requiring `REQUEST_INSTALL_PACKAGES`, with direct browser download fallback.
     */
    fun openDownloadedApkForInstall(
        context: Context,
        fallbackReleaseUrl: String,
        directApkUrl: String? = null
    ): Boolean {
        val state = _downloadState.value
        val filePath = state.downloadedFilePath
        val file = filePath?.let { File(it) }?.takeIf { it.exists() && it.length() > 0L }

        if (file != null && canInstallPackagesDirectly(context)) {
            val openedDirect = runCatching {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (openedDirect) return true
        }

        if (state.savedToPublicDownloads) {
            // 1. Open internal Download directory directly in the system Files app (shows MediaStore Downloads APK)
            val openedFilesDownloads = runCatching {
                val downloadsDirUri = Uri.parse(
                    "content://com.android.externalstorage.documents/document/primary%3ADownload"
                )
                val dirIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(downloadsDirUri, "vnd.android.document/directory")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(dirIntent)
                true
            }.getOrDefault(false)
            if (openedFilesDownloads) return true

            // 2. Fallback to system Downloads viewer
            val openedDownloadsFolder = runCatching {
                val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (openedDownloadsFolder) return true
        }

        val browserTarget = directApkUrl?.takeIf { it.startsWith("https://", ignoreCase = true) }
            ?: fallbackReleaseUrl
        return openReleasePage(context, browserTarget)
    }

    fun formatDownloadErrorMessage(rawError: String?, isArabic: Boolean): String {
        if (rawError.isNullOrBlank()) {
            return if (isArabic) "تعذر تحميل أو تجهيز ملف التحديث." else "Unable to download or prepare the update."
        }
        return when {
            rawError == "SIGNATURE_MISMATCH" -> {
                if (isArabic) {
                    "توقيع ملف التحديث يختلف عن توقيع النسخة المثبتة حالياً، لذلك يرفض أندرويد تثبيته فوق التطبيق الحالي. يرجى تثبيت نسخة متطابقة التوقيع أو حذف النسخة الحالية أولاً."
                } else {
                    "The downloaded APK has a different signing certificate than the installed app, so Android cannot install it as an update."
                }
            }
            rawError.startsWith("PACKAGE_MISMATCH:") -> {
                val pkg = rawError.substringAfter("PACKAGE_MISMATCH:")
                if (isArabic) {
                    "معرّف الحزمة داخل التحديث ($pkg) يختلف عن معرّف التطبيق المثبت، لذا لا يمكن التحديث فوقه."
                } else {
                    "The update APK package ID ($pkg) does not match this app."
                }
            }
            rawError.startsWith("DOWNGRADE_NOT_ALLOWED:") -> {
                if (isArabic) {
                    "رقم إصدار ملف التحديث أقدم من الإصدار المثبت حالياً، ولا يسمح أندرويد بالرجوع لإصدار أقدم."
                } else {
                    "The downloaded APK has an older version code than the currently installed app."
                }
            }
            rawError == "CORRUPT_APK" -> {
                if (isArabic) {
                    "ملف التحديث المحمّل غير مكتمل أو تالف. يرجى إعادة المحاولة أو التحميل عبر المتصفح."
                } else {
                    "The downloaded APK file is corrupted or invalid. Please retry or download via browser."
                }
            }
            rawError.startsWith("INCOMPLETE_DOWNLOAD:") -> {
                if (isArabic) {
                    "انقطع الاتصال قبل اكتمال تحميل ملف التحديث. يرجى إعادة المحاولة."
                } else {
                    "Download ended before receiving the complete APK file. Please retry."
                }
            }
            else -> rawError
        }
    }

    private fun resolveDirectApkUrl(updateInfo: AppUpdateInfo): String? {
        val existing = updateInfo.apkDownloadUrl?.trim()
        if (!existing.isNullOrBlank() && existing.startsWith("https://", ignoreCase = true)) {
            return existing
        }
        val tagMarker = "/releases/tag/"
        val idx = updateInfo.releasePageUrl.indexOf(tagMarker)
        if (idx >= 0) {
            val tag = Uri.decode(
                updateInfo.releasePageUrl.substring(idx + tagMarker.length)
                    .substringBefore("?")
                    .substringBefore("#")
            )
            return fetchExpandedAssetsApk(tag)?.first
        }
        return null
    }

    private fun saveApkToPublicDownloads(
        context: Context,
        sourceFile: File,
        fileName: String
    ): Uri? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return runCatching {
            val resolver = context.contentResolver
            runCatching {
                resolver.delete(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    "${MediaStore.Downloads.DISPLAY_NAME} = ?",
                    arrayOf(fileName)
                )
            }

            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val itemUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: return@runCatching null

            try {
                resolver.openOutputStream(itemUri)?.use { out ->
                    sourceFile.inputStream().use { input ->
                        input.copyTo(out, bufferSize = 16 * 1024)
                    }
                } ?: throw IllegalStateException("Failed to open MediaStore Downloads stream")

                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(itemUri, values, null, null)
                itemUri
            } catch (e: Throwable) {
                runCatching { resolver.delete(itemUri, null, null) }
                throw e
            }
        }.getOrNull()
    }

    private fun validateDownloadedApk(context: Context, file: File): String? {
        if (!isValidApkFile(file)) return "CORRUPT_APK"

        val hasManifestEntry = runCatching {
            ZipFile(file).use { zip ->
                zip.getEntry("AndroidManifest.xml") != null
            }
        }.getOrDefault(false)
        if (!hasManifestEntry) return "CORRUPT_APK"

        val pm = context.packageManager
        val archiveFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }

        val archiveInfo = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(
                    file.absolutePath,
                    PackageManager.PackageInfoFlags.of(archiveFlags.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(file.absolutePath, archiveFlags)
            }
        }.getOrNull() ?: return "CORRUPT_APK"

        if (archiveInfo.packageName != context.packageName) {
            return "PACKAGE_MISMATCH:${archiveInfo.packageName}"
        }

        val archiveVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            archiveInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            archiveInfo.versionCode.toLong()
        }
        if (archiveVersionCode > 0L && archiveVersionCode < BuildConfig.VERSION_CODE.toLong()) {
            return "DOWNGRADE_NOT_ALLOWED:$archiveVersionCode:${BuildConfig.VERSION_CODE}"
        }

        val installedInfo = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(archiveFlags.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, archiveFlags)
            }
        }.getOrNull()

        if (installedInfo != null) {
            val installedSigners = extractSignerByteArrays(installedInfo)
            val archiveSigners = extractSignerByteArrays(archiveInfo)
            if (installedSigners.isNotEmpty() && archiveSigners.isNotEmpty()) {
                val anyMatch = archiveSigners.any { cand ->
                    installedSigners.any { inst -> cand.contentEquals(inst) }
                }
                if (!anyMatch) {
                    return "SIGNATURE_MISMATCH"
                }
            }
        }

        return null
    }

    private fun extractSignerByteArrays(pkgInfo: android.content.pm.PackageInfo): List<ByteArray> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = pkgInfo.signingInfo ?: return emptyList()
            val signers = signingInfo.apkContentsSigners ?: signingInfo.signingCertificateHistory
            signers?.map { it.toByteArray() }.orEmpty()
        } else {
            @Suppress("DEPRECATION")
            pkgInfo.signatures?.map { it.toByteArray() }.orEmpty()
        }
    }

    private fun isValidApkFile(file: File): Boolean {
        if (!file.exists() || file.length() < 100_000L) return false
        return runCatching {
            file.inputStream().use { stream ->
                val b0 = stream.read()
                val b1 = stream.read()
                b0 == 0x50 && b1 == 0x4B // 'P', 'K' ZIP/APK magic bytes
            }
        }.getOrDefault(false)
    }

    private fun sanitizeApkFileName(rawName: String, version: String): String {
        val base = rawName.replace(Regex("""[^a-zA-Z0-9._-]"""), "_")
            .trim('_')
            .ifBlank { "Auraplayer-v$version.apk" }
        return if (base.endsWith(".apk", ignoreCase = true)) base else "$base.apk"
    }

    private fun buildGitHubApiRequest(url: String): Request {
        return Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("User-Agent", "AuraPulse-Android/${BuildConfig.VERSION_NAME}")
            .header("Cache-Control", "no-cache, no-store")
            .header("Pragma", "no-cache")
            .build()
    }

    private fun buildWebRequest(url: String): Request {
        return Request.Builder()
            .url(url)
            .header("User-Agent", "AuraPulse-Android/${BuildConfig.VERSION_NAME}")
            .header("Cache-Control", "no-cache, no-store")
            .header("Pragma", "no-cache")
            .build()
    }

    private fun readBoundedBody(response: okhttp3.Response, maxBytes: Int = MAX_METADATA_BYTES): String {
        val body = response.body ?: return ""
        return body.byteStream().use { stream ->
            val buf = ByteArray(8192)
            val out = java.io.ByteArrayOutputStream()
            var total = 0
            while (total < maxBytes) {
                val toRead = minOf(buf.size, maxBytes - total)
                val read = stream.read(buf, 0, toRead)
                if (read == -1) break
                out.write(buf, 0, read)
                total += read
            }
            out.toString("UTF-8")
        }
    }

    private fun extractXmlTagText(xml: String, tagName: String): String {
        val match = Regex(
            """<$tagName\b[^>]*>(.*?)</$tagName>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        ).find(xml) ?: return ""
        return unescapeXmlEntities(match.groupValues[1])
    }

    private fun unescapeXmlEntities(raw: String): String {
        return raw
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&amp;", "&")
    }

    private fun stripHtmlToPlainText(raw: String): String {
        if (raw.isBlank()) return ""
        return unescapeXmlEntities(raw)
            .replace(Regex("""<br\s*/?>|</p>|</li>|</h\d>""", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("""<[^>]+>"""), " ")
            .replace(Regex("""[ \t]+"""), " ")
            .replace(Regex("""\n{3,}"""), "\n\n")
            .trim()
    }

    internal fun extractVersionToken(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        V_DOTTED_VERSION_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
        VERSION_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
        SINGLE_V_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
        return null
    }

    internal fun pickBestVersionToken(vararg candidates: String?): String? {
        var best: String? = null
        for (raw in candidates) {
            if (raw.isNullOrBlank()) continue
            val token = extractVersionToken(raw) ?: continue
            if (best == null || isNewerVersion(token, best)) {
                best = token
            }
        }
        return best
    }

    internal fun extractVersionCodeHint(vararg texts: String): Int? {
        val codeRegex = Regex("""(?i)(?:version[\s_-]*code|build|code)[\s*_`:=#\(\[]*(\d{1,7})""")
        for (text in texts) {
            if (text.isBlank()) continue
            val match = codeRegex.find(text) ?: continue
            val parsed = match.groupValues.getOrNull(1)?.toIntOrNull()
            if (parsed != null && parsed > 0) return parsed
        }
        return null
    }

    private fun isCandidateNewer(candidate: UpdateCandidate, currentBest: UpdateCandidate): Boolean {
        return isCandidateNewerParts(
            candidate.info.versionName,
            candidate.versionCode,
            currentBest.info.versionName,
            currentBest.versionCode
        )
    }

    private fun isCandidateNewerParts(
        candVer: String,
        candCode: Int?,
        bestVer: String,
        bestCode: Int?
    ): Boolean {
        if (isNewerVersion(candVer, bestVer)) return true
        if (!isNewerVersion(bestVer, candVer) && candCode != null && (bestCode == null || candCode > bestCode)) {
            return true
        }
        return false
    }

    internal fun isVersionOrBuildNewer(
        remoteVersion: String,
        remoteVersionCode: Int?,
        localVersion: String,
        localVersionCode: Int
    ): Boolean {
        if (isNewerVersion(remoteVersion, localVersion)) return true
        if (remoteVersionCode != null && remoteVersionCode > localVersionCode) return true
        return false
    }

    /**
     * Opens the official HTTPS release page in the user's browser via ACTION_VIEW.
     */
    fun openReleasePage(context: Context, releasePageUrl: String): Boolean {
        val trimmed = releasePageUrl.trim()
        val safeUrl = if (trimmed.startsWith("https://", ignoreCase = true)) {
            trimmed
        } else {
            "$REPO_URL/releases/latest"
        }

        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun cleanupLegacyUpdateCache(context: Context) {
        runCatching {
            val legacyDir = File(context.cacheDir, "updates")
            if (legacyDir.exists()) {
                legacyDir.deleteRecursively()
            }
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return ""
        val mb = bytes.toDouble() / (1024.0 * 1024.0)
        return if (mb >= 1.0) {
            String.format(Locale.US, "%.1f MB", mb)
        } else {
            val kb = bytes.toDouble() / 1024.0
            String.format(Locale.US, "%.0f KB", kb)
        }
    }

    fun normalizeVersion(raw: String): String {
        return extractVersionToken(raw)
            ?: raw.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore("-")
                .trim()
    }

    fun isNewerVersion(remoteVersion: String, localVersion: String): Boolean {
        val remoteParts = normalizeVersion(remoteVersion)
            .split(".")
            .map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val localParts = normalizeVersion(localVersion)
            .split(".")
            .map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }

        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }
}
