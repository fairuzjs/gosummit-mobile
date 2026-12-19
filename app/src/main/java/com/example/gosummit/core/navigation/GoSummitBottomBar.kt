package com.example.gosummit.core.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gosummit.ui.theme.AlpineBlueAccent
import com.example.gosummit.ui.theme.AlpineBlueLight
import com.example.gosummit.ui.theme.GoSummitColors
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.GoSummitVisualStyle
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.LocalGoSummitHazeState
import com.example.gosummit.ui.theme.LocalGoSummitVisualStyle
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import com.example.gosummit.ui.theme.liquidGlass
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Maps a horizontal pointer coordinate inside the floating pill bar to a continuous
 * tab index in `[0f, tabCount - 1]` aligned with the spotlight beam geometry.
 */
internal fun computeBottomBarScrubPosition(
    pointerXPx: Float,
    widthPx: Float,
    horizontalInsetPx: Float,
    tabCount: Int
): Float {
    if (tabCount <= 1 || !widthPx.isFinite() || widthPx <= 0f || !pointerXPx.isFinite()) {
        return 0f
    }
    val insetPx = horizontalInsetPx.coerceAtLeast(0f)
    val usableWidth = (widthPx - insetPx * 2f).coerceAtLeast(1f)
    val tabWidth = usableWidth / tabCount
    val rawPosition = ((pointerXPx - insetPx) / tabWidth) - 0.5f
    return rawPosition.coerceIn(0f, (tabCount - 1).toFloat())
}

/**
 * Converts frame-normalized spotlight velocity into physical pendulum beam tilt degrees.
 */
internal fun computeSpotlightVelocityTiltDegrees(
    deltaPosition: Float,
    sensitivity: Float = 85f,
    maxTiltDegrees: Float = 7.5f
): Float {
    if (!deltaPosition.isFinite()) return 0f
    val limit = maxTiltDegrees.coerceAtLeast(0f)
    return (deltaPosition * sensitivity).coerceIn(-limit, limit)
}

/**
 * Resolves the destination tab index when a user releases a horizontal pill scrub gesture,
 * supporting both nearest-tab settling and brisk directional flicks.
 */
internal fun resolveBottomBarReleaseTarget(
    continuousPosition: Float,
    velocityTabsPerSec: Float,
    tabCount: Int,
    flickThresholdTabsPerSec: Float = 1.6f
): Int {
    if (tabCount <= 1) return 0
    val maxIndex = tabCount - 1
    val clampedPos = if (continuousPosition.isFinite()) {
        continuousPosition.coerceIn(0f, maxIndex.toFloat())
    } else {
        0f
    }
    val safeVelocity = if (velocityTabsPerSec.isFinite()) velocityTabsPerSec else 0f
    return when {
        safeVelocity >= flickThresholdTabsPerSec -> {
            if (clampedPos <= 0.02f) 1 else ceil(clampedPos.toDouble()).toInt().coerceIn(0, maxIndex)
        }
        safeVelocity <= -flickThresholdTabsPerSec -> {
            if (clampedPos >= maxIndex - 0.02f) {
                (maxIndex - 1).coerceAtLeast(0)
            } else {
                floor(clampedPos.toDouble()).toInt().coerceIn(0, maxIndex)
            }
        }
        else -> clampedPos.roundToInt().coerceIn(0, maxIndex)
    }
}

/**
 * Converts a continuous `[0f, pageCount - 1]` position into a valid Compose `PagerState`
 * `(page, pageOffsetFraction)` pair where `pageOffsetFraction` stays strictly in `[-0.5f, 0.5f]`.
 */
internal fun resolvePagerPageAndOffsetFraction(
    continuousPosition: Float,
    pageCount: Int
): Pair<Int, Float> {
    if (pageCount <= 1 || !continuousPosition.isFinite()) return 0 to 0f
    val maxIndex = pageCount - 1
    val clamped = continuousPosition.coerceIn(0f, maxIndex.toFloat())
    val page = clamped.roundToInt().coerceIn(0, maxIndex)
    val offsetFraction = (clamped - page).coerceIn(-0.5f, 0.5f)
    return page to offsetFraction
}

/**
 * Floating Spotlight Navigation Bar with precision-aligned top lamp strip,
 * smooth layered volumetric spotlight cone descending over the active tab, and
 * synchronized horizontal pill scrubbing for 1:1 pager control.
 * Adapts seamlessly between Dark Alpine Blue and Clean Alpine Daylight themes.
 */
@Composable
fun GoSummitBottomBar(
    selectedRoute: String,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = LocalGoSummitHazeState.current,
    continuousPositionProvider: (() -> Float)? = null,
    onScrubStart: () -> Unit = {},
    onScrubToPosition: ((Float) -> Unit)? = null,
    onScrubEnd: ((Int) -> Unit)? = null
) {
    val colors = GoSummitThemeColors.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    val items = BottomNavItem.items
    val tabCount = items.size
    val maxIndex = (tabCount - 1).coerceAtLeast(0)
    val selectedIndex = remember(selectedRoute) {
        items.indexOfFirst { it.route == selectedRoute }.let { if (it == -1) 0 else it }
    }

    // Fallback spotlight glide when no continuous pager provider is attached
    val animatedPositionState = animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.86f,
            stiffness = 340f
        ),
        label = "spotlight_beam_pos"
    )

    val readPosition = remember(continuousPositionProvider, animatedPositionState, maxIndex) {
        {
            (continuousPositionProvider?.invoke() ?: animatedPositionState.value)
                .coerceIn(0f, maxIndex.toFloat())
        }
    }
    val currentReadPosition by rememberUpdatedState(readPosition)

    // Physical lamp pendulum inertia driven by continuous spotlight speed (screen swipe, scrub, or tap)
    var swingAngleDegrees by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var previousPos = currentReadPosition()
        var lastUpdateNs = System.nanoTime()
        snapshotFlow { currentReadPosition() }
            .collectLatest { newPos ->
                val nowNs = System.nanoTime()
                val dtSeconds = ((nowNs - lastUpdateNs) / 1_000_000_000f).coerceIn(0.004f, 0.05f)
                lastUpdateNs = nowNs

                val deltaPos = newPos - previousPos
                previousPos = newPos

                val normalizedDelta = deltaPos / (dtSeconds * 60f)
                val targetTilt = computeSpotlightVelocityTiltDegrees(normalizedDelta)
                swingAngleDegrees += (targetTilt - swingAngleDegrees) * 0.42f

                var lastDecayNs = nowNs
                while (abs(swingAngleDegrees) > 0.08f) {
                    val decayFrameNs = withFrameNanos { it }
                    val decayDt = ((decayFrameNs - lastDecayNs) / 1_000_000_000f)
                        .coerceIn(0.004f, 0.05f)
                    lastDecayNs = decayFrameNs
                    val decayFactor = (decayDt * 12f).coerceIn(0f, 1f)
                    swingAngleDegrees *= (1f - decayFactor)
                }
                swingAngleDegrees = 0f
            }
    }

    val barShape = remember { RoundedCornerShape(33.dp) }
    val horizontalInset = 10.dp
    val horizontalInsetPx = remember(density, horizontalInset) {
        with(density) { horizontalInset.toPx() }
    }
    var barWidthPx by remember { mutableFloatStateOf(0f) }
    var isScrubbing by remember { mutableStateOf(false) }
    var fingerScrubPos by remember { mutableFloatStateOf(selectedIndex.toFloat()) }
    val scrubCatchUpOffset = remember { Animatable(0f) }
    var activeScrubCatchUpJob by remember { mutableStateOf<Job?>(null) }

    val currentOnScrubStart by rememberUpdatedState(onScrubStart)
    val currentOnScrubToPosition by rememberUpdatedState(onScrubToPosition)
    val currentOnScrubEnd by rememberUpdatedState(onScrubEnd)

    // Push smooth combined finger + catch-up spotlight positions while actively scrubbing the pill
    LaunchedEffect(isScrubbing) {
        if (isScrubbing) {
            val callback = currentOnScrubToPosition ?: return@LaunchedEffect
            snapshotFlow {
                (fingerScrubPos + scrubCatchUpOffset.value).coerceIn(0f, maxIndex.toFloat())
            }.collect { blendedPos ->
                callback(blendedPos)
            }
        }
    }

    // Active tab highlight switches right at midpoints (0.5, 1.5, 2.5) without per-pixel recomposition
    val visualSelectedIndex by remember(continuousPositionProvider, selectedIndex, maxIndex) {
        derivedStateOf {
            continuousPositionProvider?.invoke()
                ?.roundToInt()
                ?.coerceIn(0, maxIndex)
                ?: selectedIndex
        }
    }

    // Crisp tactile detent tick when crossing tab boundaries while scrubbing the pill
    var suppressInitialScrubHaptic by remember { mutableStateOf(false) }
    LaunchedEffect(isScrubbing) {
        suppressInitialScrubHaptic = isScrubbing
    }
    LaunchedEffect(visualSelectedIndex) {
        if (isScrubbing) {
            if (suppressInitialScrubHaptic) {
                suppressInitialScrubHaptic = false
            } else {
                runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
            }
        }
    }

    val isLiquidGlass = LocalGoSummitVisualStyle.current == GoSummitVisualStyle.LiquidGlass
    val borderBrush = remember(colors.bottomBarBorderTop, colors.bottomBarBorderBottom) {
        Brush.verticalGradient(
            colors = listOf(
                colors.bottomBarBorderTop,
                colors.bottomBarBorderBottom
            )
        )
    }

    val barContainerModifier = if (isLiquidGlass) {
        modifier
            .height(66.dp)
            .liquidGlass(
                shape = barShape,
                tier = LiquidGlassTier.FloatingChrome,
                enableLiveBlur = true,
                useOpticalRefraction = true,
                hazeState = hazeState
            )
    } else {
        modifier.height(66.dp)
    }

    Surface(
        modifier = barContainerModifier,
        shape = barShape,
        color = if (isLiquidGlass) Color.Transparent else colors.bottomBarBg.copy(alpha = 0.97f),
        shadowElevation = if (isLiquidGlass) 0.dp else if (colors.isDark) 18.dp else 14.dp,
        tonalElevation = 0.dp,
        border = if (isLiquidGlass) {
            null
        } else {
            BorderStroke(
                width = 1.dp,
                brush = borderBrush
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(barShape)
                .onSizeChanged { barWidthPx = it.width.toFloat() }
                .pointerInput(tabCount, horizontalInsetPx, onScrubToPosition != null) {
                    if (onScrubToPosition == null || tabCount <= 1) return@pointerInput
                    val velocityTracker = VelocityTracker()
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            velocityTracker.resetTracking()
                            val startPagerPos = currentReadPosition()
                            val targetFingerPos = computeBottomBarScrubPosition(
                                pointerXPx = startOffset.x,
                                widthPx = barWidthPx,
                                horizontalInsetPx = horizontalInsetPx,
                                tabCount = tabCount
                            )
                            val initialGap = startPagerPos - targetFingerPos
                            fingerScrubPos = targetFingerPos
                            currentOnScrubStart()
                            activeScrubCatchUpJob?.cancel()
                            activeScrubCatchUpJob = coroutineScope.launch {
                                scrubCatchUpOffset.snapTo(initialGap)
                                isScrubbing = true
                                if (abs(initialGap) > 0.01f) {
                                    scrubCatchUpOffset.animateTo(
                                        targetValue = 0f,
                                        animationSpec = tween(
                                            durationMillis = if (abs(initialGap) > 0.45f) 115 else 50,
                                            easing = FastOutSlowInEasing
                                        )
                                    )
                                }
                            }
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            velocityTracker.addPointerInputChange(change)
                            fingerScrubPos = computeBottomBarScrubPosition(
                                pointerXPx = change.position.x,
                                widthPx = barWidthPx,
                                horizontalInsetPx = horizontalInsetPx,
                                tabCount = tabCount
                            )
                        },
                        onDragEnd = {
                            val usableWidth = (barWidthPx - horizontalInsetPx * 2f).coerceAtLeast(1f)
                            val tabWidthPx = usableWidth / tabCount
                            val vxPxPerSec = runCatching { velocityTracker.calculateVelocity().x }
                                .getOrDefault(0f)
                            val velocityTabsPerSec = if (tabWidthPx > 0f && vxPxPerSec.isFinite()) {
                                vxPxPerSec / tabWidthPx
                            } else {
                                0f
                            }
                            val targetIndex = resolveBottomBarReleaseTarget(
                                continuousPosition = fingerScrubPos,
                                velocityTabsPerSec = velocityTabsPerSec,
                                tabCount = tabCount
                            )
                            activeScrubCatchUpJob?.cancel()
                            activeScrubCatchUpJob = null
                            isScrubbing = false
                            coroutineScope.launch { scrubCatchUpOffset.snapTo(0f) }
                            val fallbackRoute = items.getOrNull(targetIndex)?.route ?: selectedRoute
                            currentOnScrubEnd?.invoke(targetIndex) ?: onSelectRoute(fallbackRoute)
                        },
                        onDragCancel = {
                            val settledPos = (fingerScrubPos + scrubCatchUpOffset.value)
                                .coerceIn(0f, maxIndex.toFloat())
                            val targetIndex = resolveBottomBarReleaseTarget(
                                continuousPosition = settledPos,
                                velocityTabsPerSec = 0f,
                                tabCount = tabCount
                            )
                            activeScrubCatchUpJob?.cancel()
                            activeScrubCatchUpJob = null
                            isScrubbing = false
                            coroutineScope.launch { scrubCatchUpOffset.snapTo(0f) }
                            val fallbackRoute = items.getOrNull(targetIndex)?.route ?: selectedRoute
                            currentOnScrubEnd?.invoke(targetIndex) ?: onSelectRoute(fallbackRoute)
                        }
                    )
                }
        ) {
            // Layer 1: Cached Precision Spotlight Cone & Top Lamp Strip (zero Path/Brush allocs per frame)
            val isDark = colors.isDark
            val lampEdge = colors.bottomBarLampEdge
            val lampCore = colors.bottomBarLampCore
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .drawWithCache {
                        val insetPx = horizontalInset.toPx()
                        val usableWidth = (size.width - insetPx * 2f).coerceAtLeast(1f)
                        val tabWidth = usableWidth / tabCount
                        val barHeight = size.height

                        val topBloomRadius = 28.dp.toPx()
                        val topBloomBrush = Brush.radialGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xFF60A5FA).copy(alpha = 0.36f),
                                    Color(0xFF2563EB).copy(alpha = 0.12f),
                                    Color.Transparent
                                )
                            } else {
                                listOf(
                                    AlpineBlueAccent.copy(alpha = 0.24f),
                                    AlpineBlueLight.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            },
                            center = Offset.Zero,
                            radius = topBloomRadius
                        )

                        // 1. Outer atmospheric cone centered at local x = 0
                        val outerTopHalf = 17.dp.toPx()
                        val outerBottomHalf = 46.dp.toPx()
                        val outerPath = Path().apply {
                            moveTo(-outerTopHalf, 0f)
                            lineTo(outerTopHalf, 0f)
                            lineTo(outerBottomHalf, barHeight)
                            lineTo(-outerBottomHalf, barHeight)
                            close()
                        }
                        val outerBrush = Brush.verticalGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xFF93C5FD).copy(alpha = 0.14f),
                                    Color(0xFF3B82F6).copy(alpha = 0.06f),
                                    Color(0xFF2563EB).copy(alpha = 0.015f),
                                    Color.Transparent
                                )
                            } else {
                                listOf(
                                    AlpineBlueAccent.copy(alpha = 0.14f),
                                    AlpineBlueLight.copy(alpha = 0.06f),
                                    AlpineBlueAccent.copy(alpha = 0.015f),
                                    Color.Transparent
                                )
                            },
                            startY = 0f,
                            endY = barHeight
                        )

                        // 2. Mid diffused cone centered at local x = 0
                        val midTopHalf = 12.dp.toPx()
                        val midBottomHalf = 33.dp.toPx()
                        val midPath = Path().apply {
                            moveTo(-midTopHalf, 0f)
                            lineTo(midTopHalf, 0f)
                            lineTo(midBottomHalf, barHeight * 0.94f)
                            lineTo(-midBottomHalf, barHeight * 0.94f)
                            close()
                        }
                        val midBrush = Brush.verticalGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xFFDBEAFE).copy(alpha = 0.22f),
                                    Color(0xFF60A5FA).copy(alpha = 0.10f),
                                    Color.Transparent
                                )
                            } else {
                                listOf(
                                    AlpineBlueLight.copy(alpha = 0.20f),
                                    AlpineBlueAccent.copy(alpha = 0.07f),
                                    Color.Transparent
                                )
                            },
                            startY = 0f,
                            endY = barHeight * 0.94f
                        )

                        // 3. Focused inner beam core centered at local x = 0
                        val coreTopHalf = 7.5.dp.toPx()
                        val coreBottomHalf = 21.dp.toPx()
                        val corePath = Path().apply {
                            moveTo(-coreTopHalf, 0f)
                            lineTo(coreTopHalf, 0f)
                            lineTo(coreBottomHalf, barHeight * 0.82f)
                            lineTo(-coreBottomHalf, barHeight * 0.82f)
                            close()
                        }
                        val coreBrush = Brush.verticalGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color.White.copy(alpha = 0.30f),
                                    Color(0xFFBAE6FD).copy(alpha = 0.13f),
                                    Color.Transparent
                                )
                            } else {
                                listOf(
                                    AlpineBlueAccent.copy(alpha = 0.24f),
                                    Color(0xFF60A5FA).copy(alpha = 0.10f),
                                    Color.Transparent
                                )
                            },
                            startY = 0f,
                            endY = barHeight * 0.82f
                        )

                        // 4. Soft light pool illuminating the active icon
                        val iconPoolRadius = 30.dp.toPx()
                        val iconPoolCenter = Offset(0f, barHeight * 0.44f)
                        val iconPoolBrush = Brush.radialGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xFF60A5FA).copy(alpha = 0.16f),
                                    Color(0xFF2563EB).copy(alpha = 0.05f),
                                    Color.Transparent
                                )
                            } else {
                                listOf(
                                    AlpineBlueAccent.copy(alpha = 0.12f),
                                    AlpineBlueLight.copy(alpha = 0.04f),
                                    Color.Transparent
                                )
                            },
                            center = iconPoolCenter,
                            radius = iconPoolRadius
                        )

                        // 5. Precision Top Emitter Strip centered at local x = 0
                        val emitterWidth = 28.dp.toPx()
                        val emitterHeight = 2.5.dp.toPx()
                        val emitterTopLeft = Offset(-emitterWidth / 2f, 0.5.dp.toPx())
                        val emitterSize = Size(emitterWidth, emitterHeight)
                        val emitterCorner = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        val emitterBrush = Brush.horizontalGradient(
                            colors = listOf(
                                lampEdge,
                                lampCore,
                                lampCore,
                                lampEdge
                            ),
                            startX = -emitterWidth / 2f,
                            endX = emitterWidth / 2f
                        )

                        onDrawBehind {
                            val centerX = insetPx + (currentReadPosition() + 0.5f) * tabWidth
                            val angle = swingAngleDegrees
                            translate(left = centerX, top = 0f) {
                                drawCircle(
                                    brush = topBloomBrush,
                                    radius = topBloomRadius,
                                    center = Offset.Zero
                                )

                                rotate(degrees = angle, pivot = Offset.Zero) {
                                    drawPath(path = outerPath, brush = outerBrush)
                                    drawPath(path = midPath, brush = midBrush)
                                    drawPath(path = corePath, brush = coreBrush)
                                    drawCircle(
                                        brush = iconPoolBrush,
                                        radius = iconPoolRadius,
                                        center = iconPoolCenter
                                    )
                                }

                                drawRoundRect(
                                    brush = emitterBrush,
                                    topLeft = emitterTopLeft,
                                    size = emitterSize,
                                    cornerRadius = emitterCorner
                                )
                            }
                        }
                    }
            )

            // Layer 2: Precision-Aligned Tab Items (matches exact horizontalInset)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalInset),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = visualSelectedIndex == index

                    FloatingNavItem(
                        item = item,
                        isSelected = isSelected,
                        colors = colors,
                        onClick = {
                            if (selectedRoute != item.route) {
                                onSelectRoute(item.route)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingNavItem(
    item: BottomNavItem,
    isSelected: Boolean,
    colors: GoSummitColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) colors.bottomBarActiveIcon else colors.bottomBarInactive,
        animationSpec = tween(durationMillis = 200),
        label = "nav_item_icon_color"
    )

    val textColor by animateColorAsState(
        targetValue = if (isSelected) colors.bottomBarActiveText else colors.bottomBarInactive,
        animationSpec = tween(durationMillis = 200),
        label = "nav_item_text_color"
    )

    val scaleState = animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1.0f,
        animationSpec = spring(
            dampingRatio = 0.8f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "nav_item_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(top = 3.dp)
                .graphicsLayer {
                    val s = scaleState.value
                    scaleX = s
                    scaleY = s
                }
        ) {
            Icon(
                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                contentDescription = item.title,
                tint = iconColor,
                modifier = Modifier.size(23.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = item.title,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}
