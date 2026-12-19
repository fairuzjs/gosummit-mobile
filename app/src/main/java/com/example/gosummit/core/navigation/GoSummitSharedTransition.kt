@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.example.gosummit.core.navigation

import android.graphics.drawable.BitmapDrawable
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.imageLoader
import coil.memory.MemoryCache
import coil.request.ImageRequest
import com.example.gosummit.domain.model.Mountain

internal const val HERO_TRANSITION_DURATION_MS = 350

/**
 * Snapshot passed synchronously when tapping a Mountain card so MountainDetailScreen can render
 * its Shared Element Hero immediately on Frame 0 before Firestore details finish loading.
 */
@Immutable
data class HeroCardSnapshot(
    val heroKey: String,
    val mountain: Mountain,
    val imageUrl: String,
    val sourceCornerRadius: Dp = 0.dp
)

internal class HeroBoundsRange(
    var cardWidthPx: Float,
    var cardHeightPx: Float,
    var detailWidthPx: Float,
    var detailHeightPx: Float
)

/**
 * Coordinates the active Mountain card-to-detail Shared Element Hero key, cached image keys,
 * corner interpolation bounds, and fallback snapshot.
 */
@Stable
class GoSummitSharedHeroController {
    var activeHero by mutableStateOf<HeroCardSnapshot?>(null)
        private set

    private val imageCacheKeys = mutableMapOf<String, MemoryCache.Key>()
    private val boundsRangeByKey = mutableMapOf<String, HeroBoundsRange>()

    fun selectHero(
        heroKey: String,
        mountain: Mountain,
        imageUrl: String,
        sourceCornerRadius: Dp = 0.dp
    ) {
        activeHero = HeroCardSnapshot(
            heroKey = heroKey,
            mountain = mountain,
            imageUrl = imageUrl,
            sourceCornerRadius = sourceCornerRadius
        )
    }

    fun clearActiveHero() {
        activeHero = null
        boundsRangeByKey.clear()
    }

    fun heroForMountain(mountainId: String): HeroCardSnapshot? {
        return activeHero?.takeIf { it.mountain.id == mountainId }
    }

    fun recordImageCacheKey(imageUrl: String, key: MemoryCache.Key?) {
        if (imageUrl.isNotBlank() && key != null) {
            imageCacheKeys[imageUrl] = key
        }
    }

    fun cacheKeyForUrl(imageUrl: String): MemoryCache.Key? {
        return imageCacheKeys[imageUrl]
    }

    internal fun recordTransitionBounds(
        heroKey: String,
        initialBounds: Rect,
        targetBounds: Rect
    ) {
        val initialArea = initialBounds.width * initialBounds.height
        val targetArea = targetBounds.width * targetBounds.height
        val (cardRect, detailRect) = if (targetArea >= initialArea) {
            initialBounds to targetBounds
        } else {
            targetBounds to initialBounds
        }
        val existing = boundsRangeByKey[heroKey]
        if (existing != null) {
            existing.cardWidthPx = cardRect.width
            existing.cardHeightPx = cardRect.height
            existing.detailWidthPx = detailRect.width
            existing.detailHeightPx = detailRect.height
        } else {
            boundsRangeByKey[heroKey] = HeroBoundsRange(
                cardWidthPx = cardRect.width,
                cardHeightPx = cardRect.height,
                detailWidthPx = detailRect.width,
                detailHeightPx = detailRect.height
            )
        }
    }

    internal fun boundsRangeFor(heroKey: String): HeroBoundsRange? {
        return boundsRangeByKey[heroKey]
    }
}

val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }
val LocalNavAnimatedVisibilityScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }
val LocalSharedHeroController = staticCompositionLocalOf<GoSummitSharedHeroController?> { null }

internal fun computeHeroInterpolatedCornerDp(
    sourceCornerDp: Float,
    boundsWidth: Float,
    boundsHeight: Float,
    cardWidth: Float,
    cardHeight: Float,
    detailWidth: Float,
    detailHeight: Float
): Float {
    if (sourceCornerDp <= 0f) return 0f
    val dW = detailWidth - cardWidth
    val dH = detailHeight - cardHeight
    val denom = dW * dW + dH * dH
    if (denom <= 1f) return 0f
    val dot = (boundsWidth - cardWidth) * dW + (boundsHeight - cardHeight) * dH
    val progressToDetail = (dot / denom).coerceIn(0f, 1f)
    return (sourceCornerDp * (1f - progressToDetail)).coerceAtLeast(0f)
}

private class InterpolatedHeroOverlayClip(
    private val heroKey: String,
    private val fallbackCornerRadius: Dp,
    private val controller: GoSummitSharedHeroController?
) : SharedTransitionScope.OverlayClip {
    private val clipPath = Path()

    override fun getClipPath(
        sharedContentState: SharedTransitionScope.SharedContentState,
        bounds: Rect,
        layoutDirection: LayoutDirection,
        density: Density
    ): Path {
        val activeHero = controller?.activeHero
        val sourceCornerDp = if (activeHero?.heroKey == heroKey) {
            activeHero.sourceCornerRadius.value
        } else {
            fallbackCornerRadius.value
        }
        val range = controller?.boundsRangeFor(heroKey)
        val cornerDp = if (range != null && sourceCornerDp > 0f) {
            computeHeroInterpolatedCornerDp(
                sourceCornerDp = sourceCornerDp,
                boundsWidth = bounds.width,
                boundsHeight = bounds.height,
                cardWidth = range.cardWidthPx,
                cardHeight = range.cardHeightPx,
                detailWidth = range.detailWidthPx,
                detailHeight = range.detailHeightPx
            )
        } else {
            fallbackCornerRadius.value
        }
        val cornerPx = with(density) { cornerDp.dp.toPx() }.coerceAtLeast(0f)
        clipPath.reset()
        clipPath.addRoundRect(
            RoundRect(
                rect = bounds,
                cornerRadius = CornerRadius(cornerPx, cornerPx)
            )
        )
        return clipPath
    }
}

/**
 * Attaches a Compose Shared Element transition to a Mountain photo when both SharedTransitionScope
 * and AnimatedVisibilityScope are available and [enabled] is true. Safe no-op in previews/tests.
 */
@Composable
fun Modifier.mountainHeroSharedElement(
    heroKey: String?,
    cornerRadius: Dp = 0.dp,
    enabled: Boolean = true
): Modifier {
    val sharedScope = LocalSharedTransitionScope.current
    val animatedScope = LocalNavAnimatedVisibilityScope.current
    val sharedHeroController = LocalSharedHeroController.current
    if (!enabled || heroKey.isNullOrBlank() || sharedScope == null || animatedScope == null) {
        return this
    }

    val boundsTransform = remember(heroKey, sharedHeroController) {
        BoundsTransform { initialBounds, targetBounds ->
            sharedHeroController?.recordTransitionBounds(heroKey, initialBounds, targetBounds)
            tween(durationMillis = HERO_TRANSITION_DURATION_MS, easing = FastOutSlowInEasing)
        }
    }
    val overlayClip = remember(heroKey, cornerRadius, sharedHeroController) {
        InterpolatedHeroOverlayClip(
            heroKey = heroKey,
            fallbackCornerRadius = cornerRadius,
            controller = sharedHeroController
        )
    }

    return with(sharedScope) {
        this@mountainHeroSharedElement.sharedElement(
            rememberSharedContentState(key = heroKey),
            animatedVisibilityScope = animatedScope,
            boundsTransform = boundsTransform,
            clipInOverlayDuringTransition = overlayClip
        )
    }
}

/**
 * Elevates non-shared Hero overlays (e.g., Top Glass Action Buttons, Bottom Scrim & Title Row)
 * into the SharedTransition overlay when active so the expanding photo never covers them or
 * causes an abrupt pop when the transition settles.
 */
@Composable
fun Modifier.mountainHeroOverlayElement(
    zIndexInOverlay: Float = 1f,
    enterDelayMillis: Int = 180,
    enterDurationMillis: Int = 160,
    exitDurationMillis: Int = 110,
    enabled: Boolean = true
): Modifier {
    val sharedScope = LocalSharedTransitionScope.current
    val animatedScope = LocalNavAnimatedVisibilityScope.current
    if (!enabled || sharedScope == null || animatedScope == null) {
        return this
    }

    val overlayModifier = with(sharedScope) {
        this@mountainHeroOverlayElement.renderInSharedTransitionScopeOverlay(
            zIndexInOverlay = zIndexInOverlay,
            renderInOverlay = { isTransitionActive && enabled }
        )
    }
    return with(animatedScope) {
        overlayModifier.animateEnterExit(
            enter = fadeIn(
                animationSpec = tween(
                    durationMillis = enterDurationMillis,
                    delayMillis = enterDelayMillis,
                    easing = FastOutSlowInEasing
                )
            ),
            exit = fadeOut(
                animationSpec = tween(
                    durationMillis = exitDurationMillis,
                    easing = FastOutSlowInEasing
                )
            )
        )
    }
}

/**
 * Builds a Coil model with synchronous MemoryCache BitmapDrawable placeholder continuity and
 * crossfade disabled when participating in a Shared Element Hero transition so neither Frame 0
 * nor back navigation flashes blank or crossfades mid-flight.
 */
@Composable
fun rememberHeroImageRequest(
    imageUrl: String,
    isHeroActive: Boolean,
    targetWidthPx: Int = 0,
    targetHeightPx: Int = 0
): Any {
    if (!isHeroActive) return imageUrl

    val context = LocalContext.current
    val sharedHeroController = LocalSharedHeroController.current
    val cachedKey = sharedHeroController?.cacheKeyForUrl(imageUrl)

    return remember(context, imageUrl, cachedKey, targetWidthPx, targetHeightPx) {
        val imageLoader = context.imageLoader
        val cachedBitmap = cachedKey?.let { imageLoader.memoryCache?.get(it)?.bitmap }
        ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(false)
            .apply {
                if (targetWidthPx > 0 && targetHeightPx > 0) {
                    size(targetWidthPx, targetHeightPx)
                }
                if (cachedKey != null) {
                    placeholderMemoryCacheKey(cachedKey)
                }
                if (cachedBitmap != null) {
                    placeholder(BitmapDrawable(context.resources, cachedBitmap))
                }
            }
            .build()
    }
}
