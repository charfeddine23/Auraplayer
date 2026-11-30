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

    private val VERSION_REGEX = Regex("""(\d+(?:\.\d+)+)""")
    private val SINGLE_V_REGEX = Regex("""(?i)(?:^|[^a-z0-9])v(\d{1,4})(?:$|[^a-z0-9])""")
    private val APK_LINK_REGEX = Regex("""href="(/$REPO_OWNER/$REPO_NAME/releases/download/[^"]+\.apk)"""", RegexOption.IGNORE_CASE)

    private val apiClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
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
        var sawSuccessfulEmptyEndpoint = false

        // 1. Inspect GitHub Releases list (catches both stable releases and pre-releases)
        try {
            apiClient.newCall(buildGitHubApiRequest(RELEASES_API_URL)).execute().use { response ->
                if (response.isSuccessful) {
                    sawSuccessfulEmptyEndpoint = true
                    val body = response.body?.string().orEmpty()
                    if (body.isNotBlank()) {
                        val array = JSONArray(body)
                        var bestUpdate: AppUpdateInfo? = null
                        for (i in 0 until array.length()) {
                            val releaseObj = array.optJSONObject(i) ?: continue
                            if (releaseObj.optBoolean("draft", false)) continue
                            val parsed = parseReleaseObject(releaseObj, currentVersion, currentVersionCode)
                            if (parsed is UpdateCheckResult.UpdateAvailable) {
                                val candidate = parsed.updateInfo
                                if (bestUpdate == null || isNewerVersion(candidate.versionName, bestUpdate.versionName)) {
                                    bestUpdate = candidate
                                }
                            }
                        }
                        if (bestUpdate != null) {
                            return@withContext UpdateCheckResult.UpdateAvailable(bestUpdate)
                        }
                    }
                } else {
                    lastHttpError = "HTTP ${response.code}"
                }
            }
        } catch (e: Exception) {
            lastHttpError = e.localizedMessage ?: "Network unavailable"
        }

        // 2. Direct /releases/latest API check
        try {
            apiClient.newCall(buildGitHubApiRequest(RELEASES_LATEST_API_URL)).execute().use { response ->
                if (response.isSuccessful) {
                    sawSuccessfulEmptyEndpoint = true
                    val body = response.body?.string().orEmpty()
                    if (body.isNotBlank()) {
                        val json = JSONObject(body)
                        val parsed = parseReleaseObject(json, currentVersion, currentVersionCode)
                        if (parsed is UpdateCheckResult.UpdateAvailable) {
                            return@withContext parsed
                        }
                    }
                } else if (lastHttpError == null) {
                    lastHttpError = "HTTP ${response.code}"
                }
            }
        } catch (e: Exception) {
            if (lastHttpError == null) lastHttpError = e.localizedMessage
        }

        // 3. HTML redirect & expanded_assets fallback (bypasses GitHub API rate-limit 403/429)
        runCatching {
            checkViaGitHubWebRelease(currentVersion, currentVersionCode)
        }.getOrNull()?.let { webResult ->
            if (webResult is UpdateCheckResult.UpdateAvailable) {
                return@withContext webResult
            }
            if (webResult is UpdateCheckResult.UpToDate) {
                sawSuccessfulEmptyEndpoint = true
            }
        }

        // 4. Raw manifest fallback (version.json / update.json / output-metadata.json / repo APK)
        runCatching {
            checkViaRawManifests(currentVersion, currentVersionCode)
        }.getOrNull()?.let { manifestResult ->
            if (manifestResult is UpdateCheckResult.UpdateAvailable) {
                return@withContext manifestResult
            }
            if (manifestResult is UpdateCheckResult.UpToDate) {
                sawSuccessfulEmptyEndpoint = true
            }
        }

        // 5. GitHub Tags fallback (in case version was tagged without a formal Release)
        try {
            apiClient.newCall(buildGitHubApiRequest(TAGS_API_URL)).execute().use { response ->
                if (response.isSuccessful) {
                    sawSuccessfulEmptyEndpoint = true
                    val body = response.body?.string().orEmpty()
                    if (body.isNotBlank()) {
                        val tags = JSONArray(body)
                        var bestTagName: String? = null
                        var bestVersion: String? = null
                        for (i in 0 until tags.length()) {
                            val tagObj = tags.optJSONObject(i) ?: continue
                            val tagName = tagObj.optString("name", "").trim()
                            val clean = extractVersionToken(tagName) ?: continue
                            if (isVersionOrBuildNewer(clean, null, currentVersion, currentVersionCode)) {
                                if (bestVersion == null || isNewerVersion(clean, bestVersion)) {
                                    bestVersion = clean
                                    bestTagName = tagName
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
                                    releasePageUrl = "$REPO_URL/releases/tag/$bestTagName",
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

        if (sawSuccessfulEmptyEndpoint) {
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

        val cleanRemote = extractVersionToken(tagName)
            ?: extractVersionToken(releaseName)
            ?: apkName?.let { extractVersionToken(it) }
            ?: return null

        val remoteBuildCode = extractVersionCodeHint(tagName, releaseName, notes)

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

    private fun checkViaGitHubWebRelease(
        currentVersion: String,
        currentVersionCode: Int
    ): UpdateCheckResult? {
        val request = Request.Builder()
            .url("$REPO_URL/releases/latest")
            .header("User-Agent", "AuraPulse-Android/${BuildConfig.VERSION_NAME}")
            .header("Cache-Control", "no-cache")
            .build()

        apiClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val finalUrl = response.request.url.toString()
            val marker = "/releases/tag/"
            val idx = finalUrl.indexOf(marker)
            if (idx < 0) return UpdateCheckResult.UpToDate

            val rawTag = Uri.decode(finalUrl.substring(idx + marker.length).substringBefore("?").substringBefore("#"))
            val cleanRemote = extractVersionToken(rawTag) ?: return null
            if (!isVersionOrBuildNewer(cleanRemote, null, currentVersion, currentVersionCode)) {
                return UpdateCheckResult.UpToDate
            }

            val apkAsset = fetchExpandedAssetsApk(rawTag)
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
    }

    private fun fetchExpandedAssetsApk(rawTag: String): Pair<String, String>? {
        val encodedTag = Uri.encode(rawTag)
        val url = "$REPO_URL/releases/expanded_assets/$encodedTag"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "AuraPulse-Android/${BuildConfig.VERSION_NAME}")
            .header("Cache-Control", "no-cache")
            .build()

        return runCatching {
            apiClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val html = response.body?.string().orEmpty()
                val matches = APK_LINK_REGEX.findAll(html).map { it.groupValues[1] }.toList()
                val preferredPath = matches.firstOrNull { !it.contains("debug", ignoreCase = true) }
                    ?: matches.firstOrNull()
                    ?: return null
                val fullUrl = "https://github.com$preferredPath"
                val fileName = preferredPath.substringAfterLast("/").ifBlank { "Auraplayer.apk" }
                fullUrl to fileName
            }
        }.getOrNull()
    }

    private fun checkViaRawManifests(
        currentVersion: String,
        currentVersionCode: Int
    ): UpdateCheckResult? {
        val branches = listOf("main", "master")
        val manifestNames = listOf("version.json", "update.json", "app/release/output-metadata.json")

        for (branch in branches) {
            for (manifestPath in manifestNames) {
                val rawUrl = "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/$branch/$manifestPath"
                val req = Request.Builder()
                    .url(rawUrl)
                    .header("User-Agent", "AuraPulse-Android/${BuildConfig.VERSION_NAME}")
                    .header("Cache-Control", "no-cache")
                    .build()

                val hit = runCatching {
                    apiClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use null
                        val body = resp.body?.string().orEmpty()
                        if (body.isBlank()) return@use null
                        val json = JSONObject(body)

                        if (manifestPath.endsWith("output-metadata.json")) {
                            val elements = json.optJSONArray("elements") ?: return@use null
                            val first = elements.optJSONObject(0) ?: return@use null
                            val vName = first.optString("versionName", "").trim()
                            val vCode = first.optInt("versionCode", -1).takeIf { it > 0 }
                            val outputFile = first.optString("outputFile", "").trim()
                            val clean = extractVersionToken(vName) ?: vName
                            if (clean.isBlank()) return@use null
                            if (!isVersionOrBuildNewer(clean, vCode, currentVersion, currentVersionCode)) {
                                return@use UpdateCheckResult.UpToDate
                            }
                            val apkUrl = if (outputFile.endsWith(".apk", true)) {
                                "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/$branch/app/release/$outputFile"
                            } else null
                            return@use UpdateCheckResult.UpdateAvailable(
                                AppUpdateInfo(
                                    versionName = clean,
                                    releaseTitle = "v$clean",
                                    releaseNotes = "",
                                    releasePageUrl = "$REPO_URL/releases/latest",
                                    apkDownloadUrl = apkUrl,
                                    apkFileName = outputFile.ifBlank { "Auraplayer-v$clean.apk" }
                                )
                            )
                        } else {
                            val vNameRaw = json.optString("versionName",
                                json.optString("version", json.optString("latestVersion", ""))
                            ).trim()
                            val vCode = json.optInt("versionCode", -1).takeIf { it > 0 }
                            val clean = extractVersionToken(vNameRaw) ?: vNameRaw
                            if (clean.isBlank() && vCode == null) return@use null
                            val effectiveVer = clean.ifBlank { currentVersion }
                            if (!isVersionOrBuildNewer(effectiveVer, vCode, currentVersion, currentVersionCode)) {
                                return@use UpdateCheckResult.UpToDate
                            }
                            val apkUrl = json.optString("apkUrl",
                                json.optString("downloadUrl", json.optString("url", ""))
                            ).trim().takeIf { it.startsWith("https://", true) }
                            val notes = json.optString("releaseNotes",
                                json.optString("notes", json.optString("changelog", ""))
                            ).trim()
                            return@use UpdateCheckResult.UpdateAvailable(
                                AppUpdateInfo(
                                    versionName = clean.ifBlank { "Build $vCode" },
                                    releaseTitle = "v${clean.ifBlank { vCode.toString() }}",
                                    releaseNotes = notes,
                                    releasePageUrl = "$REPO_URL/releases/latest",
                                    apkDownloadUrl = apkUrl,
                                    apkFileName = apkUrl?.substringAfterLast("/")?.ifBlank { "Auraplayer-v$effectiveVer.apk" }
                                )
                            )
                        }
                    }
                }.getOrNull()

                if (hit != null) return hit
            }
        }

        // Also scan root repository contents for directly uploaded .apk files
        return runCatching {
            apiClient.newCall(buildGitHubApiRequest(CONTENTS_API_URL)).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val arr = JSONArray(resp.body?.string().orEmpty())
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val name = obj.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        val dlUrl = obj.optString("download_url", "").takeIf { it.startsWith("https://", true) }
                        val ver = extractVersionToken(name) ?: continue
                        if (isVersionOrBuildNewer(ver, null, currentVersion, currentVersionCode)) {
                            return@use UpdateCheckResult.UpdateAvailable(
                                AppUpdateInfo(
                                    versionName = ver,
                                    releaseTitle = "v$ver",
                                    releaseNotes = "",
                                    releaseSizeBytes = obj.optLong("size", -1L),
                                    releasePageUrl = obj.optString("html_url", REPO_URL),
                                    apkDownloadUrl = dlUrl,
                                    apkFileName = name
                                )
                            )
                        }
                    }
                }
                null
            }
        }.getOrNull()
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
            .header("Cache-Control", "no-cache")
            .build()
    }

    private fun extractVersionToken(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        VERSION_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
        SINGLE_V_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
        return null
    }

    private fun extractVersionCodeHint(vararg texts: String): Int? {
        val codeRegex = Regex("""(?i)(?:versionCode|build|code)\s*[:=#]?\s*(\d{2,6})""")
        for (text in texts) {
            val match = codeRegex.find(text) ?: continue
            val parsed = match.groupValues.getOrNull(1)?.toIntOrNull()
            if (parsed != null && parsed > 0) return parsed
        }
        return null
    }

    private fun isVersionOrBuildNewer(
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
