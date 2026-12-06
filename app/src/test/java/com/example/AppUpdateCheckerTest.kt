package com.example

import com.example.data.update.AppUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateCheckerTest {

    @Test
    fun `extractVersionCodeHint parses GitHub Actions markdown release notes`() {
        val body = """
            ## Aura Pulse — v1.1.114 (Build 125)
            ### Build & Release Details
            - **APK File:** `Aura.Pulse.v1.1.114.apk`
            - **Version Name:** `1.1.114`
            - **Version Code:** `125`
        """.trimIndent()

        assertEquals(125, AppUpdateChecker.extractVersionCodeHint("", "", body))
        assertEquals(126, AppUpdateChecker.extractVersionCodeHint("- **Version Code:** `126`"))
        assertEquals(127, AppUpdateChecker.extractVersionCodeHint("Aura Pulse v1.1.115 (Build 127)"))
    }

    @Test
    fun `pickBestVersionToken chooses highest version across tag, title, and apk name`() {
        assertEquals(
            "1.1.115",
            AppUpdateChecker.pickBestVersionToken("v1", "Aura Pulse v1.1.115", "Aura.Pulse.v1.1.115.apk")
        )
        assertEquals(
            "1.1.114",
            AppUpdateChecker.pickBestVersionToken("2026.12-v1.1.114")
        )
    }

    @Test
    fun `isVersionOrBuildNewer detects both versionName and versionCode bumps`() {
        assertTrue(AppUpdateChecker.isVersionOrBuildNewer("1.1.114", 124, "1.1.113", 124))
        assertTrue(AppUpdateChecker.isVersionOrBuildNewer("1.1.113", 125, "1.1.113", 124))
        assertFalse(AppUpdateChecker.isVersionOrBuildNewer("1.1.113", 124, "1.1.113", 124))
        assertFalse(AppUpdateChecker.isVersionOrBuildNewer("1.1.112", 123, "1.1.113", 124))
    }

    @Test
    fun `isNewerVersion compares semantic and prefixed tags accurately`() {
        assertTrue(AppUpdateChecker.isNewerVersion("v1.1.114", "1.1.113"))
        assertTrue(AppUpdateChecker.isNewerVersion("2026.12-v1.1.114", "1.1.113"))
        assertTrue(AppUpdateChecker.isNewerVersion("2.0", "1.1.113"))
        assertFalse(AppUpdateChecker.isNewerVersion("v1.1.113", "1.1.113"))
        assertFalse(AppUpdateChecker.isNewerVersion("v1.1.112", "1.1.113"))
    }
}
