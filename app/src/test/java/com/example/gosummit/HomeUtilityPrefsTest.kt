package com.example.gosummit

import com.example.gosummit.core.common.DEFAULT_PINNED_UTILITIES
import com.example.gosummit.core.common.MAX_HOME_PINNED_UTILITIES
import com.example.gosummit.core.common.UtilityFeatureId
import com.example.gosummit.core.common.addPinnedUtility
import com.example.gosummit.core.common.movePinnedUtility
import com.example.gosummit.core.common.parsePinnedUtilities
import com.example.gosummit.core.common.removePinnedUtility
import com.example.gosummit.core.common.sanitizePinnedUtilities
import com.example.gosummit.core.common.serializePinnedUtilities
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeUtilityPrefsTest {

    @Test
    fun parsePinnedUtilities_fallsBackToDefaultOnNullEmptyOrInvalidTokens() {
        assertEquals(DEFAULT_PINNED_UTILITIES, parsePinnedUtilities(null))
        assertEquals(DEFAULT_PINNED_UTILITIES, parsePinnedUtilities(""))
        assertEquals(DEFAULT_PINNED_UTILITIES, parsePinnedUtilities("UNKNOWN_A,UNKNOWN_B"))
    }

    @Test
    fun serializeAndParse_preservesCustomOrderAndDeduplicatesUpToMax() {
        val custom = listOf(
            UtilityFeatureId.EARTHQUAKE,
            UtilityFeatureId.WEATHER,
            UtilityFeatureId.EARTHQUAKE,
            UtilityFeatureId.BASECAMP_CONTACT,
            UtilityFeatureId.CALCULATOR,
            UtilityFeatureId.NEWS
        )
        val serialized = serializePinnedUtilities(custom)
        val parsed = parsePinnedUtilities(serialized)

        assertEquals(MAX_HOME_PINNED_UTILITIES, parsed.size)
        assertEquals(
            listOf(
                UtilityFeatureId.EARTHQUAKE,
                UtilityFeatureId.WEATHER,
                UtilityFeatureId.BASECAMP_CONTACT,
                UtilityFeatureId.CALCULATOR
            ),
            parsed
        )
    }

    @Test
    fun movePinnedUtility_reordersWithinBoundsAndIgnoresOutOfBounds() {
        val initial = listOf(
            UtilityFeatureId.WEATHER,
            UtilityFeatureId.NEWS,
            UtilityFeatureId.CALCULATOR,
            UtilityFeatureId.EARTHQUAKE
        )

        val movedUp = movePinnedUtility(initial, index = 3, delta = -1)
        assertEquals(
            listOf(
                UtilityFeatureId.WEATHER,
                UtilityFeatureId.NEWS,
                UtilityFeatureId.EARTHQUAKE,
                UtilityFeatureId.CALCULATOR
            ),
            movedUp
        )

        val movedDown = movePinnedUtility(initial, index = 0, delta = +1)
        assertEquals(
            listOf(
                UtilityFeatureId.NEWS,
                UtilityFeatureId.WEATHER,
                UtilityFeatureId.CALCULATOR,
                UtilityFeatureId.EARTHQUAKE
            ),
            movedDown
        )

        // Out-of-bounds moves are safe no-ops
        assertEquals(initial, movePinnedUtility(initial, index = 0, delta = -1))
        assertEquals(initial, movePinnedUtility(initial, index = 3, delta = +1))
    }

    @Test
    fun addAndRemovePinnedUtility_respectMinOneAndMaxFourBounds() {
        val full = DEFAULT_PINNED_UTILITIES
        // Cannot exceed max 4
        assertEquals(full, addPinnedUtility(full, UtilityFeatureId.EARTHQUAKE))

        // Remove one, then add Earthquake
        val removed = removePinnedUtility(full, UtilityFeatureId.NEWS)
        assertEquals(3, removed.size)

        val added = addPinnedUtility(removed, UtilityFeatureId.EARTHQUAKE)
        assertEquals(
            listOf(
                UtilityFeatureId.WEATHER,
                UtilityFeatureId.HIKING_COST,
                UtilityFeatureId.BASECAMP_CONTACT,
                UtilityFeatureId.EARTHQUAKE
            ),
            added
        )

        // Cannot remove last remaining item
        val single = listOf(UtilityFeatureId.EARTHQUAKE)
        assertEquals(single, removePinnedUtility(single, UtilityFeatureId.EARTHQUAKE))

        // Sanitize empty list falls back to default
        assertEquals(DEFAULT_PINNED_UTILITIES, sanitizePinnedUtilities(emptyList()))
    }
}
