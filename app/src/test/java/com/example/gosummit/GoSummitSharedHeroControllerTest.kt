package com.example.gosummit

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import coil.memory.MemoryCache
import com.example.gosummit.core.navigation.GoSummitSharedHeroController
import com.example.gosummit.core.navigation.computeHeroInterpolatedCornerDp
import com.example.gosummit.domain.model.Mountain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class GoSummitSharedHeroControllerTest {

    @Test
    fun selectHero_exposesSnapshotOnlyForMatchingMountain() {
        val controller = GoSummitSharedHeroController()
        assertNull(controller.activeHero)
        assertNull(controller.heroForMountain("rinjani"))

        val rinjani = Mountain(id = "rinjani", name = "Gunung Rinjani", elevationMeters = 3726)
        controller.selectHero(
            heroKey = "home_rec_rinjani",
            mountain = rinjani,
            imageUrl = "https://example.com/rinjani.jpg",
            sourceCornerRadius = 20.dp
        )

        val matched = controller.heroForMountain("rinjani")
        assertEquals("home_rec_rinjani", matched?.heroKey)
        assertEquals("Gunung Rinjani", matched?.mountain?.name)
        assertEquals("https://example.com/rinjani.jpg", matched?.imageUrl)
        assertEquals(20.dp, matched?.sourceCornerRadius)

        assertNull(controller.heroForMountain("semeru"))
    }

    @Test
    fun selectHero_replacesPreviousHeroAndClearResetsBoundsAndHero() {
        val controller = GoSummitSharedHeroController()
        val rinjani = Mountain(id = "rinjani", name = "Gunung Rinjani")
        val merbabu = Mountain(id = "merbabu", name = "Gunung Merbabu")
        val cacheKey = MemoryCache.Key("https://example.com/2.jpg")

        controller.selectHero("home_rec_rinjani", rinjani, "https://example.com/1.jpg", 20.dp)
        controller.selectHero("explore_card_merbabu", merbabu, "https://example.com/2.jpg", 22.dp)
        controller.recordImageCacheKey("https://example.com/2.jpg", cacheKey)
        controller.recordTransitionBounds(
            heroKey = "explore_card_merbabu",
            initialBounds = Rect(20f, 300f, 920f, 700f),
            targetBounds = Rect(0f, 0f, 1080f, 846f)
        )

        assertNull(controller.heroForMountain("rinjani"))
        assertEquals("explore_card_merbabu", controller.heroForMountain("merbabu")?.heroKey)
        assertEquals(22.dp, controller.heroForMountain("merbabu")?.sourceCornerRadius)
        assertNotNull(controller.boundsRangeFor("explore_card_merbabu"))
        assertEquals(cacheKey, controller.cacheKeyForUrl("https://example.com/2.jpg"))

        controller.clearActiveHero()
        assertNull(controller.activeHero)
        assertNull(controller.heroForMountain("merbabu"))
        assertNull(controller.boundsRangeFor("explore_card_merbabu"))
        // Cached bitmap key stays warm across revisits
        assertEquals(cacheKey, controller.cacheKeyForUrl("https://example.com/2.jpg"))
    }

    @Test
    fun recordTransitionBounds_normalizesCardAsSmallerAndDetailAsLargerRegardlessOfDirection() {
        val controller = GoSummitSharedHeroController()
        val cardRect = Rect(40f, 500f, 304f, 764f) // 264 x 264
        val detailRect = Rect(0f, 0f, 1080f, 846f) // 1080 x 846

        // Forward: Card -> Detail
        controller.recordTransitionBounds("k1", initialBounds = cardRect, targetBounds = detailRect)
        val forwardRange = controller.boundsRangeFor("k1")
        assertNotNull(forwardRange)
        assertEquals(264f, forwardRange!!.cardWidthPx, 0.01f)
        assertEquals(1080f, forwardRange.detailWidthPx, 0.01f)

        // Back: Detail -> Card
        controller.recordTransitionBounds("k1", initialBounds = detailRect, targetBounds = cardRect)
        val backRange = controller.boundsRangeFor("k1")
        assertEquals(264f, backRange!!.cardWidthPx, 0.01f)
        assertEquals(264f, backRange.cardHeightPx, 0.01f)
        assertEquals(1080f, backRange.detailWidthPx, 0.01f)
        assertEquals(846f, backRange.detailHeightPx, 0.01f)
    }

    @Test
    fun computeHeroInterpolatedCornerDp_interpolatesLinearlyAcrossBoundsAndClamps() {
        val start = computeHeroInterpolatedCornerDp(
            sourceCornerDp = 20f,
            boundsWidth = 200f,
            boundsHeight = 200f,
            cardWidth = 200f,
            cardHeight = 200f,
            detailWidth = 1000f,
            detailHeight = 600f
        )
        assertEquals(20f, start, 0.001f)

        val mid = computeHeroInterpolatedCornerDp(
            sourceCornerDp = 20f,
            boundsWidth = 600f,
            boundsHeight = 400f,
            cardWidth = 200f,
            cardHeight = 200f,
            detailWidth = 1000f,
            detailHeight = 600f
        )
        assertEquals(10f, mid, 0.001f)

        val end = computeHeroInterpolatedCornerDp(
            sourceCornerDp = 20f,
            boundsWidth = 1000f,
            boundsHeight = 600f,
            cardWidth = 200f,
            cardHeight = 200f,
            detailWidth = 1000f,
            detailHeight = 600f
        )
        assertEquals(0f, end, 0.001f)

        val degenerate = computeHeroInterpolatedCornerDp(
            sourceCornerDp = 20f,
            boundsWidth = 500f,
            boundsHeight = 500f,
            cardWidth = 500f,
            cardHeight = 500f,
            detailWidth = 500f,
            detailHeight = 500f
        )
        assertEquals(0f, degenerate, 0.001f)
    }
}
