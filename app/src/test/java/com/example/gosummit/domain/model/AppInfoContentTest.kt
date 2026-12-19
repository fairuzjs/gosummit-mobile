package com.example.gosummit.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppInfoContentTest {

    @Test
    fun rolesCoverPendakiBasecampAndAdmin() {
        val codes = AppInfoContent.ROLES.map { it.code }.toSet()
        assertEquals(setOf("user", "basecamp_manager", "admin"), codes)
    }

    @Test
    fun importantApisIncludeCoreExternalAndOnDeviceServices() {
        val names = AppInfoContent.IMPORTANT_APIS.map { it.name }
        assertTrue(AppInfoContent.IMPORTANT_APIS.size >= 8)
        assertTrue(names.any { it.contains("Math.js", ignoreCase = true) })
        assertTrue(names.any { it.contains("Open-Meteo", ignoreCase = true) })
        assertTrue(names.any { it.contains("BMKG", ignoreCase = true) })
        assertTrue(names.any { it.contains("Firebase", ignoreCase = true) })
        assertTrue(names.any { it.contains("Cloudinary", ignoreCase = true) })
        assertTrue(names.any { it.contains("ML Kit", ignoreCase = true) })
        assertTrue(names.any { it.contains("ZXing", ignoreCase = true) })
    }

    @Test
    fun mathFeaturesContainAtLeastEightScientificAndTwelveTotal() {
        val allFeatures = AppInfoContent.MATH_FEATURES
        val scientific = allFeatures.filter { it.group == AppMathGroup.SCIENTIFIC_AND_CALCULATOR }
        val operational = allFeatures.filter { it.group == AppMathGroup.OPERATIONAL_AND_ANALYTICS }

        assertEquals(8, scientific.size)
        assertEquals(4, operational.size)
        assertEquals(12, allFeatures.size)
        assertEquals((1..12).toList(), allFeatures.map { it.number })
        assertTrue(allFeatures.all { it.title.isNotBlank() && it.formulaSummary.isNotBlank() })
    }

    @Test
    fun developerTeamMatchesFourConfirmedMembersAndInitials() {
        val team = AppInfoContent.DEVELOPER_TEAM
        assertEquals(4, team.size)
        assertEquals(
            listOf("Danendra Fairuz", "Tubagus Daffa", "Maulana Ramadhan", "Gaza Syahid"),
            team.map { it.name }
        )
        assertEquals(listOf("DF", "TD", "MR", "GS"), team.map { it.initials })
        assertTrue(team.all { it.role.isNotBlank() })
    }
}
