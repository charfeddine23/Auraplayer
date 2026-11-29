package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Aura Pulse", appName)
  }

  @Test
  fun `verify hero media item is present with El Sitt Oumour`() {
    val hero = com.example.data.model.MediaRepository.heroItem
    assertEquals("hero_1", hero.id)
    assertEquals("الست أمور", hero.titleArabic)
    assertEquals("Top 01 in TV Shows", hero.subtitleBadge)
  }

  @Test
  fun `verify streak preferences repository persists state across app restart`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.preferences.StreakPreferencesRepository.getInstance(context)

    // Save custom state
    val customState = com.example.ui.viewmodel.StreakUiState(
        streakDays = 21,
        shieldsCount = 25,
        maxShields = 30,
        dailyWatchSeconds = 240,
        dailyGoalSeconds = 300,
        isGoalCompletedToday = false
    )
    repo.saveStreakState(customState)

    // Reload and assert equality
    val loaded = repo.loadInitialState()
    assertEquals(21, loaded.streakDays)
    assertEquals(25, loaded.shieldsCount)
    assertEquals(240, loaded.dailyWatchSeconds)
  }

  @Test
  fun `verify fresh StreakUiState default values are 0 streak, 3 shields, 0s watch time`() {
    val defaultState = com.example.ui.viewmodel.StreakUiState()
    assertEquals(0, defaultState.streakDays)
    assertEquals(3, defaultState.shieldsCount)
    assertEquals(0, defaultState.dailyWatchSeconds)
    assertEquals(300, defaultState.dailyGoalSeconds)
  }

  @Test
  fun `verify saved watchlist toggle and watch history persistence`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.preferences.StreakPreferencesRepository.getInstance(context)

    repo.clearWatchHistory()
    val savedFirst = repo.toggleSavedMediaId("hero_1")
    org.junit.Assert.assertTrue(savedFirst)
    org.junit.Assert.assertTrue(repo.getSavedMediaIds().contains("hero_1"))

    val savedSecond = repo.toggleSavedMediaId("hero_1")
    org.junit.Assert.assertFalse(savedSecond)
    org.junit.Assert.assertFalse(repo.getSavedMediaIds().contains("hero_1"))

    repo.saveLastWatched(
      id = "test_vid_1",
      title = "Sample Documentary",
      uri = "content://media/external/video/media/42",
      durationMs = 120_000L,
      positionMs = 45_000L
    )
    val history = repo.getWatchHistory()
    assertEquals(1, history.size)
    assertEquals("test_vid_1", history.first().id)
    assertEquals(45_000L, history.first().positionMs)
  }

  @Test
  fun `verify manifest does not declare REQUEST_INSTALL_PACKAGES`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val pkgInfo = context.packageManager.getPackageInfo(
      context.packageName,
      android.content.pm.PackageManager.GET_PERMISSIONS
    )
    val permissions = pkgInfo.requestedPermissions?.toList().orEmpty()
    org.junit.Assert.assertFalse(
      permissions.contains(android.Manifest.permission.REQUEST_INSTALL_PACKAGES)
    )
  }

  @Test
  fun `verify PlayInAppUpdateController initializes safely and computes download progress`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val controller = com.example.data.update.PlayInAppUpdateController(context)
    controller.registerListener()
    val initial = controller.uiState.value
    org.junit.Assert.assertFalse(initial.isDownloading)
    org.junit.Assert.assertFalse(initial.isDownloadedReadyToInstall)
    assertEquals(0, initial.progressPercent)
    controller.unregisterListener()

    val halfDownloaded = com.example.data.update.PlayInAppUpdateUiState(
      isDownloading = true,
      bytesDownloaded = 5_000_000L,
      totalBytesToDownload = 10_000_000L
    )
    assertEquals(50, halfDownloaded.progressPercent)
    assertEquals(0.5f, halfDownloaded.downloadProgress, 0.001f)
  }

  @Test
  fun `verify AppUpdateChecker detects prefixed GitHub tags and extracts APK asset URL`() {
    val json = org.json.JSONObject(
      """
      {
        "tag_name": "Auraplayer-v1.1.95",
        "name": "Auraplayer Release 1.1.95",
        "body": "Bug fixes and music player redesign",
        "html_url": "https://github.com/charfeddine23/Auraplayer/releases/tag/Auraplayer-v1.1.95",
        "assets": [
          {
            "name": "app-debug.apk",
            "content_type": "application/vnd.android.package-archive",
            "size": 12000000,
            "browser_download_url": "https://github.com/charfeddine23/Auraplayer/releases/download/Auraplayer-v1.1.95/app-debug.apk"
          },
          {
            "name": "Auraplayer-v1.1.95.apk",
            "content_type": "application/vnd.android.package-archive",
            "size": 24500000,
            "browser_download_url": "https://github.com/charfeddine23/Auraplayer/releases/download/Auraplayer-v1.1.95/Auraplayer-v1.1.95.apk"
          }
        ]
      }
      """.trimIndent()
    )

    val result = com.example.data.update.AppUpdateChecker.parseReleaseObject(
      json = json,
      currentVersion = "1.1.92",
      currentVersionCode = 103
    )

    org.junit.Assert.assertTrue(result is com.example.data.update.UpdateCheckResult.UpdateAvailable)
    val available = result as com.example.data.update.UpdateCheckResult.UpdateAvailable
    assertEquals("1.1.95", available.updateInfo.versionName)
    assertEquals(
      "https://github.com/charfeddine23/Auraplayer/releases/download/Auraplayer-v1.1.95/Auraplayer-v1.1.95.apk",
      available.updateInfo.apkDownloadUrl
    )
    assertEquals("Auraplayer-v1.1.95.apk", available.updateInfo.apkFileName)
    assertEquals(24500000L, available.updateInfo.releaseSizeBytes)

    val dlState = com.example.data.update.InAppUpdateDownloadState(
      isDownloading = true,
      bytesDownloaded = 6_000_000L,
      totalBytesToDownload = 24_000_000L
    )
    assertEquals(25, dlState.progressPercent)
    assertEquals(0.25f, dlState.downloadProgress, 0.001f)
  }

  @Test
  fun `verify local music sort order persists across repository loads`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.preferences.StreakPreferencesRepository.getInstance(context)
    assertEquals("TITLE", repo.getLocalMusicSortOrder())
    repo.saveLocalMusicSortOrder("RECENT")
    assertEquals("RECENT", repo.getLocalMusicSortOrder())
    repo.saveLocalMusicSortOrder("DURATION")
    assertEquals("DURATION", repo.getLocalMusicSortOrder())
  }

  @Test
  fun `verify short last played key persists across repository reads`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.preferences.StreakPreferencesRepository.getInstance(context)
    val savedKey = repo.setShortLastPlayedKey(
      id = "device_vid_42_5",
      uriString = "content://media/external/video/media/42"
    )
    assertEquals("uri:content://media/external/video/media/42", savedKey)
    assertEquals(savedKey, repo.getShortLastPlayedKey())

    val nextKey = repo.setShortLastPlayedKey(
      id = "device_vid_99_6",
      uriString = "content://media/external/video/media/99"
    )
    assertEquals("uri:content://media/external/video/media/99", repo.getShortLastPlayedKey())
    assertEquals(nextKey, repo.getShortLastPlayedKey())
  }
}
