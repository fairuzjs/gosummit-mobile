package com.example.gosummit

import com.example.gosummit.feature.profile.ui.PROFILE_COMPASS_HALO_PERIOD_SEC
import com.example.gosummit.feature.profile.ui.advanceProfileCompassHaloDegrees
import com.example.gosummit.feature.profile.ui.formatHikerPassportId
import com.example.gosummit.feature.profile.ui.normalizeProfileHaloDegrees
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileAtelierLogicTest {

    @Test
    fun compassHaloPeriod_matchesLuxury48Seconds() {
        assertEquals(48f, PROFILE_COMPASS_HALO_PERIOD_SEC, 0.0001f)
    }

    @Test
    fun advanceProfileCompassHaloDegrees_advancesSmoothlyAndClampsLongFramePauses() {
        // 0.05s at 360 deg / 48s = 0.375 deg
        val step = advanceProfileCompassHaloDegrees(currentDegrees = 0f, dtSeconds = 0.05f)
        assertEquals(0.375f, step, 0.001f)

        // Large background pause (e.g. 10 seconds) must be clamped to 0.05s to prevent jumps
        val clamped = advanceProfileCompassHaloDegrees(currentDegrees = 10f, dtSeconds = 10f)
        assertEquals(10.375f, clamped, 0.001f)

        // Wraps cleanly past 360 degrees
        val wrapped = advanceProfileCompassHaloDegrees(currentDegrees = 359.8f, dtSeconds = 0.05f)
        assertEquals(0.175f, wrapped, 0.001f)
    }

    @Test
    fun normalizeProfileHaloDegrees_keepsResultWithin0To360() {
        assertEquals(0f, normalizeProfileHaloDegrees(360f), 0.001f)
        assertEquals(350f, normalizeProfileHaloDegrees(-10f), 0.001f)
        assertEquals(45f, normalizeProfileHaloDegrees(405f), 0.001f)
    }

    @Test
    fun formatHikerPassportId_formatsUidSuffixAndFallbackCleanly() {
        assertEquals("GS-152022", formatHikerPassportId("usr_abc_152022"))
        assertEquals("GS-AB12CD", formatHikerPassportId("ab12cd"))
        assertEquals("GS-000001", formatHikerPassportId("   "))
    }
}
