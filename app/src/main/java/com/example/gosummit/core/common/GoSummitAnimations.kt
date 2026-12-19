package com.example.gosummit.core.common

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.gosummit.ui.theme.AlpineNavyBg
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.GoSummitVisualStyle
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.LocalGoSummitVisualStyle
import com.example.gosummit.ui.theme.MountainBlueDark
import com.example.gosummit.ui.theme.MountainBluePrimary
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import com.example.gosummit.ui.theme.liquidGlass
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Shared state for GoSummit shimmer placeholders.
 * Deferring the state read inside drawBehind guarantees zero recompositions per animation frame.
 */
@Immutable
data class GoSummitShimmerState(
    val offsetState: State<Float>,
    val colors: List<Color>
)

@Composable
fun rememberGoSummitShimmerState(): GoSummitShimmerState {
    val colors = GoSummitThemeColors.current
    val shimmerColors = remember(colors.isDark) {
        if (colors.isDark) {
            listOf(
                Color(0xFF142136),
                Color(0xFF233757),
                Color(0xFF142136)
            )
        } else {
            listOf(
                Color(0xFFE2E8F0),
                Color(0xFFF8FAFC),
                Color(0xFFE2E8F0)
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "gosummit_shimmer_transition")
    val offsetState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1350f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gosummit_shimmer_offset"
    )
    return remember(offsetState, shimmerColors) {
        GoSummitShimmerState(offsetState = offsetState, colors = shimmerColors)
    }
}

@Composable
fun ShimmerBox(
    shimmerState: GoSummitShimmerState,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(10.dp)
) {
    Spacer(
        modifier = modifier
            .clip(shape)
            .drawBehind {
                val offset = shimmerState.offsetState.value
                drawRect(
                    brush = Brush.linearGradient(
                        colors = shimmerState.colors,
                        start = Offset(offset - 380f, offset - 380f),
                        end = Offset(offset, offset)
                    )
                )
            }
    )
}

/**
 * Tactile press bounce modifier driven purely in the graphicsLayer phase (zero recompositions).
 */
@Composable
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.97f
): Modifier {
    val scaleAnim = remember { Animatable(1f) }

    LaunchedEffect(interactionSource, enabled) {
        if (!enabled) {
            scaleAnim.snapTo(1f)
            return@LaunchedEffect
        }
        var activePresses = 0
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    activePresses++
                    launch {
                        scaleAnim.animateTo(
                            targetValue = pressedScale,
                            animationSpec = spring(
                                dampingRatio = 0.72f,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                }
                is PressInteraction.Release,
                is PressInteraction.Cancel -> {
                    activePresses = (activePresses - 1).coerceAtLeast(0)
                    if (activePresses == 0) {
                        launch {
                            scaleAnim.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(
                                    dampingRatio = 0.65f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    return this.graphicsLayer {
        val currentScale = scaleAnim.value
        scaleX = currentScale
        scaleY = currentScale
    }
}

/**
 * Branded Alpine radar-pulse loader replacing generic spinners across data-loading states.
 */
@Composable
fun MountainPulseLoader(
    modifier: Modifier = Modifier,
    message: String = "Memuat data...",
    accentColor: Color? = null
) {
    val colors = GoSummitThemeColors.current
    val resolvedAccent = accentColor ?: colors.skyAccent
    val infiniteTransition = rememberInfiniteTransition(label = "mountain_pulse_loader")

    val pulseScale = infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring_scale"
    )
    val pulseAlpha = infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring_alpha"
    )
    val iconBreath = infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badge_breath"
    )

    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(92.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .graphicsLayer {
                        val s = pulseScale.value
                        scaleX = s
                        scaleY = s
                        alpha = pulseAlpha.value
                    }
                    .clip(CircleShape)
                    .background(resolvedAccent.copy(alpha = 0.16f))
                    .border(2.dp, resolvedAccent, CircleShape)
            )

            Surface(
                shape = CircleShape,
                color = colors.surface,
                border = BorderStroke(1.5.dp, resolvedAccent.copy(alpha = 0.48f)),
                shadowElevation = if (colors.isDark) 0.dp else 4.dp,
                modifier = Modifier
                    .size(54.dp)
                    .graphicsLayer {
                        val b = iconBreath.value
                        scaleX = b
                        scaleY = b
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Terrain,
                        contentDescription = null,
                        tint = resolvedAccent,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        if (message.isNotBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = message,
                fontFamily = PlusJakartaSansFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Horizontal recommended mountain shimmer matching MountainCompactCard (236.dp x 262.dp).
 */
@Composable
fun HomeRecommendedShimmerRow(modifier: Modifier = Modifier) {
    val colors = GoSummitThemeColors.current
    val shimmerState = rememberGoSummitShimmerState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState(), enabled = false)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        repeat(2) {
            Surface(
                modifier = Modifier
                    .width(236.dp)
                    .height(262.dp),
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ShimmerBox(
                        shimmerState = shimmerState,
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(20.dp)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.surface.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .width(74.dp)
                                    .height(24.dp)
                            ) {}
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.surface.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .width(58.dp)
                                    .height(24.dp)
                            ) {}
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.surface.copy(alpha = 0.78f),
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .height(18.dp)
                            ) {}
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.surface.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .fillMaxWidth(0.55f)
                                    .height(13.dp)
                            ) {}
                            HorizontalDivider(color = colors.border.copy(alpha = 0.5f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = colors.surface.copy(alpha = 0.68f),
                                    modifier = Modifier
                                        .width(86.dp)
                                        .height(13.dp)
                                ) {}
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = colors.surface.copy(alpha = 0.78f),
                                    modifier = Modifier
                                        .width(64.dp)
                                        .height(14.dp)
                                ) {}
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact search card skeletons matching AlpineMountainSearchCard inside HomeScreen.
 */
@Composable
fun HomeSearchShimmerList(modifier: Modifier = Modifier) {
    val colors = GoSummitThemeColors.current
    val shimmerState = rememberGoSummitShimmerState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(3) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShimmerBox(
                        shimmerState = shimmerState,
                        modifier = Modifier.size(88.dp),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ShimmerBox(
                                shimmerState = shimmerState,
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(18.dp),
                                shape = RoundedCornerShape(6.dp)
                            )
                            ShimmerBox(
                                shimmerState = shimmerState,
                                modifier = Modifier
                                    .width(72.dp)
                                    .height(16.dp),
                                shape = RoundedCornerShape(6.dp)
                            )
                        }
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .height(18.dp),
                            shape = RoundedCornerShape(6.dp)
                        )
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(13.dp),
                            shape = RoundedCornerShape(6.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Contextual shimmer list for ExploreScreen (matches MountainCard vs MountainHorizontalCard).
 */
@Composable
fun ExploreShimmerList(
    isCompactView: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    val shimmerState = rememberGoSummitShimmerState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState(), enabled = false)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isCompactView) {
            repeat(5) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier.size(92.dp),
                            shape = RoundedCornerShape(16.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                ShimmerBox(
                                    shimmerState = shimmerState,
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(18.dp),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                ShimmerBox(
                                    shimmerState = shimmerState,
                                    modifier = Modifier
                                        .width(78.dp)
                                        .height(16.dp),
                                    shape = RoundedCornerShape(6.dp)
                                )
                            }
                            ShimmerBox(
                                shimmerState = shimmerState,
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .height(18.dp),
                                shape = RoundedCornerShape(6.dp)
                            )
                            ShimmerBox(
                                shimmerState = shimmerState,
                                modifier = Modifier
                                    .fillMaxWidth(0.6f)
                                    .height(13.dp),
                                shape = RoundedCornerShape(6.dp)
                            )
                            ShimmerBox(
                                shimmerState = shimmerState,
                                modifier = Modifier
                                    .width(88.dp)
                                    .height(13.dp),
                                shape = RoundedCornerShape(6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier.size(32.dp),
                            shape = CircleShape
                        )
                    }
                }
            }
        } else {
            repeat(3) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(170.dp),
                            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                ShimmerBox(
                                    shimmerState = shimmerState,
                                    modifier = Modifier
                                        .fillMaxWidth(0.55f)
                                        .height(22.dp),
                                    shape = RoundedCornerShape(7.dp)
                                )
                                ShimmerBox(
                                    shimmerState = shimmerState,
                                    modifier = Modifier
                                        .width(84.dp)
                                        .height(22.dp),
                                    shape = RoundedCornerShape(7.dp)
                                )
                            }
                            ShimmerBox(
                                shimmerState = shimmerState,
                                modifier = Modifier
                                    .fillMaxWidth(0.72f)
                                    .height(14.dp),
                                shape = RoundedCornerShape(6.dp)
                            )
                            HorizontalDivider(color = colors.border)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                ShimmerBox(
                                    shimmerState = shimmerState,
                                    modifier = Modifier
                                        .width(150.dp)
                                        .height(14.dp),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                ShimmerBox(
                                    shimmerState = shimmerState,
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(14.dp),
                                    shape = RoundedCornerShape(6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(84.dp))
    }
}

/**
 * Ticket list shimmer matching BookingTicketCardItem in TicketsScreen.
 */
@Composable
fun TicketsShimmerList(modifier: Modifier = Modifier) {
    val colors = GoSummitThemeColors.current
    val shimmerState = rememberGoSummitShimmerState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState(), enabled = false)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(72.dp, 98.dp, 86.dp, 108.dp).forEach { chipWidth ->
                ShimmerBox(
                    shimmerState = shimmerState,
                    modifier = Modifier
                        .width(chipWidth)
                        .height(32.dp),
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }

        repeat(4) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ShimmerBox(
                                shimmerState = shimmerState,
                                modifier = Modifier.size(38.dp),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ShimmerBox(
                                    shimmerState = shimmerState,
                                    modifier = Modifier
                                        .width(128.dp)
                                        .height(16.dp),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                ShimmerBox(
                                    shimmerState = shimmerState,
                                    modifier = Modifier
                                        .width(74.dp)
                                        .height(12.dp),
                                    shape = RoundedCornerShape(5.dp)
                                )
                            }
                        }
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier
                                .width(84.dp)
                                .height(24.dp),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    ShimmerBox(
                        shimmerState = shimmerState,
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .height(14.dp),
                        shape = RoundedCornerShape(6.dp)
                    )

                    HorizontalDivider(color = colors.border)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier
                                .width(104.dp)
                                .height(16.dp),
                            shape = RoundedCornerShape(6.dp)
                        )
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier
                                .width(88.dp)
                                .height(28.dp),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(84.dp))
    }
}

/**
 * Shimmer placeholder for MountainDetailScreen lower content while Hero Bridge already displays photo & title.
 */
@Composable
fun MountainDetailBodyShimmer(
    modifier: Modifier = Modifier,
    shimmerState: GoSummitShimmerState = rememberGoSummitShimmerState()
) {
    val colors = GoSummitThemeColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Review summary bar placeholder
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShimmerBox(
                shimmerState = shimmerState,
                modifier = Modifier
                    .width(148.dp)
                    .height(16.dp),
                shape = RoundedCornerShape(6.dp)
            )
            ShimmerBox(
                shimmerState = shimmerState,
                modifier = Modifier
                    .width(124.dp)
                    .height(16.dp),
                shape = RoundedCornerShape(6.dp)
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 18.dp),
            color = colors.border
        )

        // 4 quick stats columns placeholder
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            repeat(4) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShimmerBox(
                        shimmerState = shimmerState,
                        modifier = Modifier.size(22.dp),
                        shape = CircleShape
                    )
                    ShimmerBox(
                        shimmerState = shimmerState,
                        modifier = Modifier
                            .width(44.dp)
                            .height(10.dp),
                        shape = RoundedCornerShape(5.dp)
                    )
                    ShimmerBox(
                        shimmerState = shimmerState,
                        modifier = Modifier
                            .width(56.dp)
                            .height(14.dp),
                        shape = RoundedCornerShape(6.dp)
                    )
                }
            }
        }

        // 3-tab switcher placeholder
        ShimmerBox(
            shimmerState = shimmerState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(48.dp),
            shape = RoundedCornerShape(16.dp)
        )

        // Schedule / detail card placeholder
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(18.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ShimmerBox(
                        shimmerState = shimmerState,
                        modifier = Modifier
                            .width(136.dp)
                            .height(18.dp),
                        shape = RoundedCornerShape(6.dp)
                    )
                    ShimmerBox(
                        shimmerState = shimmerState,
                        modifier = Modifier
                            .width(72.dp)
                            .height(22.dp),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                ShimmerBox(
                    shimmerState = shimmerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    shape = RoundedCornerShape(14.dp)
                )
                ShimmerBox(
                    shimmerState = shimmerState,
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(14.dp),
                    shape = RoundedCornerShape(6.dp)
                )
            }
        }
    }
}

/**
 * Full-screen MountainDetail shimmer when navigated without an active Shared Element hero snapshot.
 */
@Composable
fun MountainDetailShimmer(modifier: Modifier = Modifier) {
    val shimmerState = rememberGoSummitShimmerState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState(), enabled = false)
    ) {
        ShimmerBox(
            shimmerState = shimmerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(282.dp),
            shape = RoundedCornerShape(0.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        MountainDetailBodyShimmer(shimmerState = shimmerState)
    }
}

/**
 * TicketDetailScreen shimmer matching the digital E-Pass and QR pass layout.
 */
@Composable
fun TicketDetailShimmer(modifier: Modifier = Modifier) {
    val colors = GoSummitThemeColors.current
    val shimmerState = rememberGoSummitShimmerState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState(), enabled = false)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier
                                .width(150.dp)
                                .height(20.dp),
                            shape = RoundedCornerShape(6.dp)
                        )
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier
                                .width(98.dp)
                                .height(13.dp),
                            shape = RoundedCornerShape(6.dp)
                        )
                    }
                    ShimmerBox(
                        shimmerState = shimmerState,
                        modifier = Modifier
                            .width(86.dp)
                            .height(28.dp),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                ShimmerBox(
                    shimmerState = shimmerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp)
                )

                ShimmerBox(
                    shimmerState = shimmerState,
                    modifier = Modifier.size(196.dp),
                    shape = RoundedCornerShape(18.dp)
                )

                ShimmerBox(
                    shimmerState = shimmerState,
                    modifier = Modifier
                        .width(160.dp)
                        .height(14.dp),
                    shape = RoundedCornerShape(6.dp)
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                repeat(3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier
                                .width(110.dp)
                                .height(14.dp),
                            shape = RoundedCornerShape(6.dp)
                        )
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier
                                .width(130.dp)
                                .height(14.dp),
                            shape = RoundedCornerShape(6.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * ProfileScreen shimmer matching atmospheric header, overlapping Hiker ID card, stats, and menus.
 */
@Composable
fun ProfileShimmer(modifier: Modifier = Modifier) {
    val colors = GoSummitThemeColors.current
    val shimmerState = rememberGoSummitShimmerState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState(), enabled = false),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            ShimmerBox(
                shimmerState = shimmerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = RoundedCornerShape(0.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ShimmerBox(
                        shimmerState = shimmerState,
                        modifier = Modifier
                            .width(110.dp)
                            .height(12.dp),
                        shape = RoundedCornerShape(5.dp)
                    )
                    ShimmerBox(
                        shimmerState = shimmerState,
                        modifier = Modifier
                            .width(135.dp)
                            .height(24.dp),
                        shape = RoundedCornerShape(7.dp)
                    )
                }
                ShimmerBox(
                    shimmerState = shimmerState,
                    modifier = Modifier
                        .width(74.dp)
                        .height(34.dp),
                    shape = RoundedCornerShape(10.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 160.dp, start = 18.dp, end = 18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    ShimmerBox(
                        shimmerState = shimmerState,
                        modifier = Modifier.size(58.dp),
                        shape = RoundedCornerShape(16.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(18.dp),
                            shape = RoundedCornerShape(6.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ShimmerBox(
                                shimmerState = shimmerState,
                                modifier = Modifier
                                    .width(86.dp)
                                    .height(22.dp),
                                shape = RoundedCornerShape(20.dp)
                            )
                            ShimmerBox(
                                shimmerState = shimmerState,
                                modifier = Modifier
                                    .width(86.dp)
                                    .height(22.dp),
                                shape = RoundedCornerShape(20.dp)
                            )
                        }
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(12.dp),
                            shape = RoundedCornerShape(5.dp)
                        )
                    }
                }
            }
        }

        // 3 stat metric tiles shimmer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            repeat(3) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier.size(28.dp),
                            shape = RoundedCornerShape(8.dp)
                        )
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier
                                .width(36.dp)
                                .height(22.dp),
                            shape = RoundedCornerShape(6.dp)
                        )
                        ShimmerBox(
                            shimmerState = shimmerState,
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(12.dp),
                            shape = RoundedCornerShape(5.dp)
                        )
                    }
                }
            }
        }

        // Saved Roster shimmer
        ShimmerBox(
            shimmerState = shimmerState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .height(64.dp),
            shape = RoundedCornerShape(16.dp)
        )

        // Menu card shimmer
        ShimmerBox(
            shimmerState = shimmerState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .height(168.dp),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(84.dp))
    }
}

internal fun resolveCounterSlideDirection(
    initialCount: Int,
    targetCount: Int
): Int = when {
    targetCount > initialCount -> 1
    targetCount < initialCount -> -1
    else -> 0
}

internal fun formatNotificationBadgeCount(unreadCount: Int): String {
    return if (unreadCount > 9) "9+" else unreadCount.coerceAtLeast(0).toString()
}

/**
 * Animated numeric counter that slides digits vertically in the direction of change.
 */
@Composable
fun AnimatedCounterText(
    count: Int,
    modifier: Modifier = Modifier,
    color: Color = GoSummitThemeColors.current.textPrimary,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    fontFamily: FontFamily? = null,
    fontWeight: FontWeight? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified,
    maxLines: Int = 1,
    formatter: (Int) -> String = { it.toString() },
    label: String = "animated_counter_text"
) {
    AnimatedContent(
        targetState = count,
        transitionSpec = {
            val direction = resolveCounterSlideDirection(initialState, targetState)
            val enter = if (direction >= 0) {
                slideInVertically(
                    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
                ) { height -> height / 2 } + fadeIn(animationSpec = tween(durationMillis = 180))
            } else {
                slideInVertically(
                    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
                ) { height -> -height / 2 } + fadeIn(animationSpec = tween(durationMillis = 180))
            }
            val exit = if (direction >= 0) {
                slideOutVertically(
                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                ) { height -> -height / 2 } + fadeOut(animationSpec = tween(durationMillis = 130))
            } else {
                slideOutVertically(
                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                ) { height -> height / 2 } + fadeOut(animationSpec = tween(durationMillis = 130))
            }
            (enter togetherWith exit).using(SizeTransform(clip = false))
        },
        modifier = modifier,
        contentAlignment = Alignment.CenterStart,
        label = label
    ) { target ->
        Text(
            text = formatter(target),
            color = color,
            style = style,
            fontFamily = fontFamily,
            fontWeight = fontWeight,
            fontSize = fontSize,
            lineHeight = lineHeight,
            maxLines = maxLines
        )
    }
}

/**
 * Interactive pill search bar with smooth focus glow, search icon micro-motion,
 * animated placeholder reveal, and smooth trailing clear/filter action transitions.
 */
@Composable
fun InteractiveSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    contentPadding: PaddingValues = PaddingValues(start = 16.dp, end = 7.dp),
    textFontFamily: FontFamily? = PlusJakartaSansFontFamily,
    textSize: TextUnit = 13.5.sp,
    unfocusedIconTint: Color = GoSummitThemeColors.current.textSecondary,
    trailingEmptyContent: (@Composable () -> Unit)? = null
) {
    val colors = GoSummitThemeColors.current
    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }
    val isHighlighted = isFocused || query.isNotEmpty()

    val animatedBorderColor by animateColorAsState(
        targetValue = when {
            isFocused -> colors.skyAccent.copy(alpha = 0.92f)
            query.isNotEmpty() -> colors.skyAccent.copy(alpha = 0.56f)
            else -> colors.border
        },
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "search_bar_border_color"
    )
    val animatedBorderWidth by animateDpAsState(
        targetValue = when {
            isFocused -> 1.5.dp
            query.isNotEmpty() -> 1.25.dp
            else -> 1.dp
        },
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "search_bar_border_width"
    )
    val animatedContainerColor by animateColorAsState(
        targetValue = if (colors.isDark && isFocused) colors.surfaceElevated else colors.surface,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "search_bar_surface_color"
    )
    val animatedElevation by animateDpAsState(
        targetValue = when {
            colors.isDark && isFocused -> 4.dp
            colors.isDark -> 0.dp
            isFocused -> 6.dp
            else -> 2.dp
        },
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "search_bar_elevation"
    )
    val animatedIconTint by animateColorAsState(
        targetValue = if (isHighlighted) colors.skyAccent else unfocusedIconTint,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "search_bar_icon_tint"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "search_bar_icon_scale"
    )

    val isLiquidGlass = LocalGoSummitVisualStyle.current == GoSummitVisualStyle.LiquidGlass

    Surface(
        modifier = modifier
            .heightIn(min = 46.dp)
            .then(
                if (isLiquidGlass) {
                    Modifier.liquidGlass(
                        shape = shape,
                        tier = LiquidGlassTier.Pill,
                        borderOverride = if (isFocused || query.isNotEmpty()) animatedBorderColor else null,
                        elevationOverride = animatedElevation
                    )
                } else Modifier
            ),
        shape = shape,
        color = if (isLiquidGlass) Color.Transparent else animatedContainerColor,
        border = if (isLiquidGlass) null else BorderStroke(animatedBorderWidth, animatedBorderColor),
        shadowElevation = if (isLiquidGlass) 0.dp else animatedElevation
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Cari",
                tint = animatedIconTint,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = query.isEmpty(),
                    enter = fadeIn(animationSpec = tween(durationMillis = 160)) +
                        slideInHorizontally(animationSpec = tween(durationMillis = 160)) { -8 },
                    exit = fadeOut(animationSpec = tween(durationMillis = 110)) +
                        slideOutHorizontally(animationSpec = tween(durationMillis = 110)) { -8 }
                ) {
                    Text(
                        text = placeholder,
                        fontFamily = textFontFamily,
                        fontSize = textSize,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = textFontFamily,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Medium,
                        fontSize = textSize
                    ),
                    cursorBrush = SolidColor(colors.skyAccent),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
                )
            }
            if (trailingEmptyContent != null) {
                Spacer(modifier = Modifier.width(8.dp))
                AnimatedContent(
                    targetState = query.isNotEmpty(),
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(170)) +
                            scaleIn(
                                initialScale = 0.72f,
                                animationSpec = tween(190, easing = FastOutSlowInEasing)
                            )) togetherWith
                            (fadeOut(animationSpec = tween(130)) +
                                scaleOut(
                                    targetScale = 0.72f,
                                    animationSpec = tween(130)
                                ))
                    },
                    label = "search_bar_trailing_swap"
                ) { hasQuery ->
                    if (hasQuery) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Hapus",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        trailingEmptyContent()
                    }
                }
            } else {
                Spacer(modifier = Modifier.width(6.dp))
                AnimatedVisibility(
                    visible = query.isNotEmpty(),
                    enter = fadeIn(animationSpec = tween(170)) +
                        scaleIn(
                            initialScale = 0.7f,
                            animationSpec = tween(180, easing = FastOutSlowInEasing)
                        ),
                    exit = fadeOut(animationSpec = tween(130)) +
                        scaleOut(
                            targetScale = 0.7f,
                            animationSpec = tween(130)
                        )
                ) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Hapus Pencarian",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

internal fun computeHeroParallaxOffsetPx(
    scrollPx: Int,
    maxOffsetPx: Float,
    parallaxFactor: Float = 0.32f,
    isHeroTransitionActive: Boolean = false
): Float {
    if (isHeroTransitionActive || scrollPx <= 0 || maxOffsetPx <= 0f || parallaxFactor <= 0f) {
        return 0f
    }
    return (scrollPx * parallaxFactor).coerceIn(0f, maxOffsetPx)
}

internal fun computeBookingStepConnectorProgress(
    currentStep: Int,
    connectorIndex: Int
): Float {
    val stepNumber = connectorIndex + 1
    return if (currentStep > stepNumber) 1f else 0f
}

internal fun computeAnimatedIntCountUp(
    targetValue: Int,
    progress: Float
): Int {
    val safeTarget = targetValue.coerceAtLeast(0)
    if (safeTarget == 0) return 0
    val clampedProgress = progress.coerceIn(0f, 1f)
    if (clampedProgress >= 1f) return safeTarget
    if (clampedProgress <= 0f) return 0
    return (safeTarget * clampedProgress).roundToInt().coerceIn(0, safeTarget)
}

/**
 * Counts an integer metric up smoothly on initial display and whenever [count] changes.
 */
@Composable
fun CountUpIntText(
    count: Int,
    modifier: Modifier = Modifier,
    color: Color = GoSummitThemeColors.current.textPrimary,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    durationMillis: Int = 720,
    formatter: (Int) -> String = { it.toString() }
) {
    val safeCount = count.coerceAtLeast(0)
    val animatedCount = remember { Animatable(0f) }

    LaunchedEffect(safeCount) {
        animatedCount.animateTo(
            targetValue = safeCount.toFloat(),
            animationSpec = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing)
        )
    }

    val renderedValue = animatedCount.value.roundToInt().coerceAtLeast(0)
    Text(
        text = formatter(renderedValue),
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        style = LocalTextStyle.current
    )
}

/**
 * Fase 3 Payment Success Celebration — *Alpine Ticket Print & Stamp*.
 * Renders a SIMAKSI digital printer slot that extrudes a mini E-Ticket downward,
 * lands a tilted emerald "TERKONFIRMASI" rubber stamp with shockwave ripple & haptic thud,
 * then hands off smoothly to TicketDetailScreen QR without flashing the checkout form.
 */
@Composable
fun AlpineTicketPrintAndStampOverlay(
    visible: Boolean,
    mountainName: String,
    climbingDate: String,
    ticketCode: String,
    ticketQuantity: Int,
    totalAmountText: String,
    onCelebrationFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!visible) return

    BackHandler(enabled = true) {
        // Celebration runs strictly briefly before auto-opening TicketDetailScreen QR
    }

    val colors = GoSummitThemeColors.current
    val haptic = LocalHapticFeedback.current
    val latestOnFinished = androidx.compose.runtime.rememberUpdatedState(onCelebrationFinished)

    val backdropAlpha = remember { Animatable(0f) }
    val housingProgress = remember { Animatable(0f) }
    val ticketReveal = remember { Animatable(0f) }
    val stampAlpha = remember { Animatable(0f) }
    val stampScale = remember { Animatable(2.15f) }
    val rippleProgress = remember { Animatable(0f) }
    val footerAlpha = remember { Animatable(0f) }

    var hasFinished by remember(ticketCode) { mutableStateOf(false) }
    var canSkipManually by remember(ticketCode) { mutableStateOf(false) }

    val finishOnce: () -> Unit = {
        if (!hasFinished) {
            hasFinished = true
            latestOnFinished.value.invoke()
        }
    }

    LaunchedEffect(visible, ticketCode) {
        hasFinished = false
        canSkipManually = false
        backdropAlpha.snapTo(0f)
        housingProgress.snapTo(0f)
        ticketReveal.snapTo(0f)
        stampAlpha.snapTo(0f)
        stampScale.snapTo(2.15f)
        rippleProgress.snapTo(0f)
        footerAlpha.snapTo(0f)

        // Beat 1: Atmospheric scrim + printer housing lock-in
        val fadeJob = launch {
            backdropAlpha.animateTo(1f, tween(durationMillis = 240, easing = FastOutSlowInEasing))
        }
        housingProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
        )
        fadeJob.join()

        // Beat 2: Mini pass prints/slides downward out of printer slit
        ticketReveal.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
        )
        delay(60)

        // Beat 3: Official SIMAKSI stamp impact + emerald shockwave + haptic thud
        runCatching { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
        val stampFadeJob = launch {
            stampAlpha.animateTo(1f, tween(durationMillis = 90))
        }
        val stampImpactJob = launch {
            stampScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.46f, stiffness = 420f)
            )
        }
        val rippleJob = launch {
            rippleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
        stampFadeJob.join()
        stampImpactJob.join()
        canSkipManually = true
        footerAlpha.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
        rippleJob.join()

        delay(700)
        finishOnce()
    }

    val safeTicketCode = remember(ticketCode) {
        ticketCode.ifBlank { "GOSUMMIT-SIMAKSI" }
    }
    val emeraldAccent = Color(0xFF10B981)
    val emeraldBright = Color(0xFF34D399)
    val blockerInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(50f)
            .testTag("alpine_ticket_print_overlay")
            .graphicsLayer { alpha = backdropAlpha.value },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF040916).copy(alpha = 0.84f))
                .clearAndSetSemantics {}
                .clickable(
                    interactionSource = blockerInteraction,
                    indication = null,
                    onClick = {}
                )
        )
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Metallic Thermal Printer Feed Housing
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF0F172A),
                border = BorderStroke(1.dp, Color(0xFF334155)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(2f)
                    .graphicsLayer {
                        val s = 0.9f + 0.1f * housingProgress.value
                        scaleX = s
                        scaleY = s
                        alpha = housingProgress.value
                    }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(emeraldBright)
                            )
                            Text(
                                text = "SIMAKSI PRINTER • POSKO DIGITAL",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 0.7.sp,
                                color = Color(0xFFE2E8F0)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Terrain,
                            contentDescription = null,
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(Color(0xFF020617))
                    )
                }
            }

            // 2. Clipped Paper Feed Viewport where ticket emerges downward
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .clipToBounds()
            ) {
                Surface(
                    shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
                    shadowElevation = if (colors.isDark) 0.dp else 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            val reveal = ticketReveal.value
                            translationY = -size.height * (1f - reveal)
                            alpha = if (reveal > 0.02f) 1f else 0f
                        }
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                AlpineNavyBg,
                                                MountainBlueDark,
                                                MountainBluePrimary
                                            )
                                        )
                                    )
                                    .padding(horizontal = 18.dp, vertical = 16.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "GOSUMMIT • E-SIMAKSI PASS",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.8.sp,
                                        color = Color(0xFF93C5FD)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = mountainName.ifBlank { "Pendakian Resmi" },
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 19.sp,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = climbingDate.ifBlank { "Jadwal Terkonfirmasi" },
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = Color(0xFFE2E8F0)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color.White.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "$ticketQuantity Orang",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .padding(horizontal = 14.dp)
                                ) {
                                    drawLine(
                                        color = colors.border,
                                        start = Offset(0f, 0f),
                                        end = Offset(size.width, 0f),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f),
                                        strokeWidth = 2f
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "KODE TIKET RESMI",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp,
                                        letterSpacing = 0.6.sp,
                                        color = colors.textMuted
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = safeTicketCode,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.5.sp,
                                        color = colors.skyAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (totalAmountText.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Lunas • $totalAmountText",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp,
                                            color = colors.emeraldText
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.surfaceInset,
                                    border = BorderStroke(1.dp, colors.border),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.QrCode,
                                            contentDescription = null,
                                            tint = colors.textPrimary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Official Emerald Stamp Seal + Expanding Shockwave Ring
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 18.dp, bottom = 52.dp)
                                .size(110.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        alpha = if (rippleProgress.value > 0f && rippleProgress.value < 1f) {
                                            (1f - rippleProgress.value) * 0.65f
                                        } else {
                                            0f
                                        }
                                    }
                            ) {
                                val radius = (size.minDimension * 0.34f) +
                                    (size.minDimension * 0.24f * rippleProgress.value)
                                drawCircle(
                                    color = emeraldAccent,
                                    radius = radius,
                                    style = Stroke(width = 3.dp.toPx())
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .graphicsLayer {
                                        val s = stampScale.value
                                        scaleX = s
                                        scaleY = s
                                        alpha = stampAlpha.value
                                        rotationZ = -11f
                                    }
                                    .clip(CircleShape)
                                    .background(emeraldAccent.copy(alpha = 0.14f))
                                    .border(2.5.dp, emeraldAccent, CircleShape)
                                    .padding(5.dp)
                                    .border(1.dp, emeraldBright.copy(alpha = 0.72f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Terkonfirmasi",
                                        tint = emeraldAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "TERKONFIRMASI",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 8.sp,
                                        letterSpacing = 0.5.sp,
                                        color = emeraldAccent,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "SIMAKSI SAH",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 7.5.sp,
                                        color = if (colors.isDark) emeraldBright else Color(0xFF047857)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 4. Footer Status + Manual Quick-Open Pill
            Column(
                modifier = Modifier.graphicsLayer {
                    alpha = footerAlpha.value
                    translationY = 12f * (1f - footerAlpha.value)
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = emeraldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Pembayaran Diterima & Tiket Resmi Terbit",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(enabled = canSkipManually, role = Role.Button) {
                                finishOnce()
                            }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Lihat E-Ticket QR Sekarang",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}


/**
 * Animasi Pembayaran Gagal & Pembatalan Otomatis — *Alpine Void Slip & Stamp*.
 * Menampilkan slot terminal transaksi yang mengeluarkan slip tagihan gagal ke bawah,
 * menghentakkan stempel merah "DIBATALKAN" dengan shockwave ripple, getaran penolakan
 * horizontal pada slip, haptic feedback, serta konfirmasi pengembalian kuota jadwal.
 */
@Composable
fun AlpinePaymentFailedOverlay(
    visible: Boolean,
    mountainName: String,
    climbingDate: String,
    bookingCode: String,
    ticketQuantity: Int,
    totalAmountText: String,
    failureReason: String,
    onOverlayFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!visible) return

    val colors = GoSummitThemeColors.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val latestOnFinished = androidx.compose.runtime.rememberUpdatedState(onOverlayFinished)

    val backdropAlpha = remember { Animatable(0f) }
    val housingProgress = remember { Animatable(0f) }
    val slipReveal = remember { Animatable(0f) }
    val stampAlpha = remember { Animatable(0f) }
    val stampScale = remember { Animatable(2.25f) }
    val rippleProgress = remember { Animatable(0f) }
    val shakeOffsetPx = remember { Animatable(0f) }
    val footerAlpha = remember { Animatable(0f) }

    var hasFinished by remember(bookingCode) { mutableStateOf(false) }
    var canSkipManually by remember(bookingCode) { mutableStateOf(false) }

    val finishOnce: () -> Unit = {
        if (!hasFinished) {
            hasFinished = true
            latestOnFinished.value.invoke()
        }
    }

    BackHandler(enabled = true) {
        if (canSkipManually) {
            finishOnce()
        }
    }

    val maxShakePx = remember(density) { with(density) { 8.dp.toPx() } }

    LaunchedEffect(visible, bookingCode) {
        hasFinished = false
        canSkipManually = false
        backdropAlpha.snapTo(0f)
        housingProgress.snapTo(0f)
        slipReveal.snapTo(0f)
        stampAlpha.snapTo(0f)
        stampScale.snapTo(2.25f)
        rippleProgress.snapTo(0f)
        shakeOffsetPx.snapTo(0f)
        footerAlpha.snapTo(0f)

        // Beat 1: Atmospheric crimson scrim + gateway terminal header
        val fadeJob = launch {
            backdropAlpha.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
        }
        housingProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
        )
        fadeJob.join()

        // Beat 2: Void payment slip slides downward out of terminal slot
        slipReveal.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
        )
        delay(60)

        // Beat 3: Crimson "DIBATALKAN" stamp impact + shockwave ripple + horizontal card recoil + haptic thud
        runCatching { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
        val stampFadeJob = launch {
            stampAlpha.animateTo(1f, tween(durationMillis = 90))
        }
        val stampImpactJob = launch {
            stampScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.44f, stiffness = 440f)
            )
        }
        val rippleJob = launch {
            rippleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
        val shakeJob = launch {
            shakeOffsetPx.animateTo(-maxShakePx, tween(durationMillis = 45, easing = LinearEasing))
            shakeOffsetPx.animateTo(maxShakePx * 0.8f, tween(durationMillis = 50, easing = LinearEasing))
            shakeOffsetPx.animateTo(-maxShakePx * 0.45f, tween(durationMillis = 50, easing = LinearEasing))
            shakeOffsetPx.animateTo(maxShakePx * 0.2f, tween(durationMillis = 45, easing = LinearEasing))
            shakeOffsetPx.animateTo(0f, tween(durationMillis = 50, easing = FastOutSlowInEasing))
        }
        stampFadeJob.join()
        stampImpactJob.join()
        shakeJob.join()
        footerAlpha.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
        rippleJob.join()
        canSkipManually = true

        // Beat 4: Hold briefly so status & quota rollback message are clearly readable before routing
        delay(1500)
        finishOnce()
    }

    val safeBookingCode = remember(bookingCode) {
        bookingCode.ifBlank { "#GOSUMMIT" }
    }
    val crimsonAccent = Color(0xFFEF4444)
    val crimsonBright = Color(0xFFFCA5A5)
    val blockerInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(50f)
            .testTag("alpine_payment_failed_overlay")
            .graphicsLayer { alpha = backdropAlpha.value },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF040812).copy(alpha = 0.91f))
                .clearAndSetSemantics {}
                .clickable(
                    interactionSource = blockerInteraction,
                    indication = null,
                    onClick = {}
                )
        )
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Metallic Gateway Status Terminal Housing
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF0F172A),
                border = BorderStroke(1.dp, Color(0xFF7F1D1D).copy(alpha = 0.72f)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(2f)
                    .graphicsLayer {
                        val s = 0.9f + 0.1f * housingProgress.value
                        scaleX = s
                        scaleY = s
                        alpha = housingProgress.value
                    }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(crimsonAccent)
                            )
                            Text(
                                text = "SIMULASI GATEWAY • PEMBAYARAN GAGAL",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = crimsonBright
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = crimsonBright,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(Color(0xFF020617))
                    )
                }
            }

            // 2. Clipped Paper Feed Viewport where voided slip emerges downward and recoils horizontally
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .clipToBounds()
            ) {
                Surface(
                    shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, Color(0xFF991B1B).copy(alpha = 0.52f)),
                    shadowElevation = if (colors.isDark) 0.dp else 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            val reveal = slipReveal.value
                            translationY = -size.height * (1f - reveal)
                            translationX = shakeOffsetPx.value
                            alpha = if (reveal > 0.02f) 1f else 0f
                        }
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFF280B14),
                                                Color(0xFF6B1424),
                                                Color(0xFF991B1B)
                                            )
                                        )
                                    )
                                    .padding(horizontal = 18.dp, vertical = 16.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "TRANSAKSI GAGAL • KUOTA DIKEMBALIKAN",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp,
                                        letterSpacing = 0.7.sp,
                                        color = crimsonBright
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = mountainName.ifBlank { "Pendakian GoSummit" },
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 19.sp,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = climbingDate.ifBlank { "Jadwal Dibatalkan" },
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = Color(0xFFFEE2E2)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color.White.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "$ticketQuantity Orang",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .padding(horizontal = 14.dp)
                                ) {
                                    drawLine(
                                        color = colors.border,
                                        start = Offset(0f, 0f),
                                        end = Offset(size.width, 0f),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f),
                                        strokeWidth = 2f
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "KODE PEMESANAN",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp,
                                        letterSpacing = 0.6.sp,
                                        color = colors.textMuted
                                    )
                                    Text(
                                        text = safeBookingCode,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = crimsonBright,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (totalAmountText.isNotBlank()) {
                                        Text(
                                            text = "Dibatalkan • $totalAmountText",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp,
                                            color = colors.dangerText
                                        )
                                    }
                                    if (failureReason.isNotBlank()) {
                                        Text(
                                            text = failureReason,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 10.5.sp,
                                            lineHeight = 14.sp,
                                            color = colors.textSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.surfaceInset,
                                    border = BorderStroke(1.dp, colors.border),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                            contentDescription = null,
                                            tint = colors.textMuted,
                                            modifier = Modifier.size(25.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Official Crimson Void Stamp Seal + Expanding Shockwave Ring
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 16.dp, bottom = 84.dp)
                                .size(110.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        alpha = if (rippleProgress.value > 0f && rippleProgress.value < 1f) {
                                            (1f - rippleProgress.value) * 0.68f
                                        } else {
                                            0f
                                        }
                                    }
                            ) {
                                val radius = (size.minDimension * 0.34f) +
                                    (size.minDimension * 0.24f * rippleProgress.value)
                                drawCircle(
                                    color = crimsonAccent,
                                    radius = radius,
                                    style = Stroke(width = 3.dp.toPx())
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .graphicsLayer {
                                        val s = stampScale.value
                                        scaleX = s
                                        scaleY = s
                                        alpha = stampAlpha.value
                                        rotationZ = -11f
                                    }
                                    .clip(CircleShape)
                                    .background(crimsonAccent.copy(alpha = 0.16f))
                                    .border(2.5.dp, crimsonAccent, CircleShape)
                                    .padding(5.dp)
                                    .border(1.dp, crimsonBright.copy(alpha = 0.78f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Cancel,
                                        contentDescription = "Dibatalkan",
                                        tint = crimsonAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "DIBATALKAN",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 8.5.sp,
                                        letterSpacing = 0.5.sp,
                                        color = crimsonAccent,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "GAGAL BAYAR",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 7.5.sp,
                                        color = if (colors.isDark) crimsonBright else Color(0xFFB91C1C)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 4. Footer Status + Quick-Open History Pill
            Column(
                modifier = Modifier.graphicsLayer {
                    alpha = footerAlpha.value
                    translationY = 12f * (1f - footerAlpha.value)
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = null,
                        tint = crimsonBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Pembayaran Gagal • Pesanan Dibatalkan",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Status pesanan otomatis dibatalkan & kuota jadwal dikembalikan.",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.5.sp,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF991B1B).copy(alpha = 0.42f),
                    border = BorderStroke(1.dp, crimsonBright.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(enabled = canSkipManually, role = Role.Button) {
                                finishOnce()
                            }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Lihat Riwayat Tiket",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun extractClimberInitials(name: String, email: String): String {
    val clean = name.trim()
    val source = clean.ifBlank { email.substringBefore("@").trim() }
    if (source.isBlank()) return "GS"
    val parts = source.split(" ").filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first().uppercase()}${parts[1].first().uppercase()}"
        parts.size == 1 && parts[0].length >= 2 -> parts[0].take(2).uppercase()
        parts.size == 1 -> parts[0].uppercase()
        else -> "GS"
    }
}

private fun extractGreetingName(fullName: String, email: String): String {
    val clean = fullName.trim()
    if (clean.isNotBlank()) {
        if (clean.length <= 22) return clean
        val words = clean.split(" ").filter { it.isNotBlank() }
        return if (words.size >= 2) "${words[0]} ${words[1]}" else words.firstOrNull().orEmpty().ifBlank { "Pendaki" }
    }
    return email.substringBefore("@")
        .trim()
        .replaceFirstChar { it.uppercase() }
        .ifBlank { "Pendaki" }
}

/**
 * Animasi Register Berhasil (Opsi A) — *Alpine Climber ID Card & Stamp*.
 * Menampilkan header penerbitan akun, kartu identitas pendaki yang muncul ke bawah,
 * stempel emerald "TERDAFTAR • AKUN AKTIF" dengan shockwave ripple & haptic thud,
 * lalu mengarahkan pengguna ke halaman Login dengan email akun baru ter-prefill.
 */
@Composable
fun AlpineRegisterSuccessOverlay(
    visible: Boolean,
    fullName: String,
    email: String,
    onOverlayFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!visible) return

    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val latestOnFinished = androidx.compose.runtime.rememberUpdatedState(onOverlayFinished)

    val safeEmail = remember(email) { email.trim().ifBlank { "pendaki@gosummit.app" } }
    val safeName = remember(fullName, safeEmail) {
        fullName.trim().ifBlank {
            safeEmail.substringBefore("@").replaceFirstChar { it.uppercase() }.ifBlank { "Pendaki GoSummit" }
        }
    }
    val initials = remember(safeName, safeEmail) { extractClimberInitials(safeName, safeEmail) }

    val backdropAlpha = remember { Animatable(0f) }
    val headerProgress = remember { Animatable(0f) }
    val cardReveal = remember { Animatable(0f) }
    val cardThudOffsetPx = remember { Animatable(0f) }
    val stampAlpha = remember { Animatable(0f) }
    val stampScale = remember { Animatable(2.25f) }
    val rippleProgress = remember { Animatable(0f) }
    val footerAlpha = remember { Animatable(0f) }

    var hasFinished by remember(safeEmail) { mutableStateOf(false) }
    var canSkipManually by remember(safeEmail) { mutableStateOf(false) }

    val finishOnce: () -> Unit = {
        if (!hasFinished) {
            hasFinished = true
            latestOnFinished.value.invoke()
        }
    }

    BackHandler(enabled = true) {
        if (canSkipManually) {
            finishOnce()
        }
    }

    val maxThudPx = remember(density) { with(density) { 4.dp.toPx() } }

    LaunchedEffect(visible, safeEmail) {
        hasFinished = false
        canSkipManually = false
        backdropAlpha.snapTo(0f)
        headerProgress.snapTo(0f)
        cardReveal.snapTo(0f)
        cardThudOffsetPx.snapTo(0f)
        stampAlpha.snapTo(0f)
        stampScale.snapTo(2.25f)
        rippleProgress.snapTo(0f)
        footerAlpha.snapTo(0f)

        // Beat 1: Backdrop & issuer header bar
        val fadeJob = launch {
            backdropAlpha.animateTo(1f, tween(durationMillis = 200, easing = FastOutSlowInEasing))
        }
        headerProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
        )
        fadeJob.join()

        // Beat 2: Alpine Climber ID Card glides smoothly out of header slot
        cardReveal.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
        )
        delay(55)

        // Beat 3: Emerald "TERDAFTAR" stamp slam + shockwave ripple + subtle card recoil thud + haptic
        runCatching { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
        val stampFadeJob = launch {
            stampAlpha.animateTo(1f, tween(durationMillis = 90))
        }
        val stampImpactJob = launch {
            stampScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.45f, stiffness = 430f)
            )
        }
        val rippleJob = launch {
            rippleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
        val thudJob = launch {
            cardThudOffsetPx.animateTo(maxThudPx, tween(durationMillis = 55, easing = LinearEasing))
            cardThudOffsetPx.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
        }
        stampFadeJob.join()
        stampImpactJob.join()
        thudJob.join()
        footerAlpha.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
        rippleJob.join()
        canSkipManually = true

        // Beat 4: Hold briefly so user sees registration confirmation before opening Login form
        delay(1450)
        finishOnce()
    }

    val authNavy = Color(0xFF080E1E)
    val authCard = Color(0xFF111A2E)
    val authBorder = Color(0xFF26344C)
    val authSky = Color(0xFF60A5FA)
    val authBlue = Color(0xFF2563EB)
    val emeraldAccent = Color(0xFF10B981)
    val emeraldBright = Color(0xFF34D399)
    val blockerInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(50f)
            .testTag("alpine_register_success_overlay")
            .graphicsLayer { alpha = backdropAlpha.value },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF040812).copy(alpha = 0.96f))
                .clearAndSetSemantics {}
                .clickable(
                    interactionSource = blockerInteraction,
                    indication = null,
                    onClick = {}
                )
        )
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthInMax(440.dp)
                .fillMaxWidth()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Issuer Terminal Header Bar
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF0F172A),
                border = BorderStroke(1.dp, authSky.copy(alpha = 0.36f)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(2f)
                    .graphicsLayer {
                        val s = 0.90f + 0.10f * headerProgress.value
                        scaleX = s
                        scaleY = s
                        alpha = headerProgress.value
                    }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(emeraldBright)
                            )
                            Text(
                                text = "PASPOR PENDAKI • AKUN TERBIT",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = Color(0xFFBAE6FD)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = null,
                            tint = authSky,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(Color(0xFF020617))
                    )
                }
            }

            // 2. Clipped CardViewport where Climber ID Card emerges downward
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .clipToBounds()
            ) {
                Surface(
                    shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
                    color = authCard,
                    border = BorderStroke(1.dp, authBorder),
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            val reveal = cardReveal.value
                            translationY = (-size.height * (1f - reveal)) + cardThudOffsetPx.value
                            alpha = if (reveal > 0.02f) 1f else 0f
                        }
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Top Climber Pass Header Band
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                authNavy,
                                                Color(0xFF162D5E),
                                                authBlue
                                            )
                                        )
                                    )
                                    .padding(horizontal = 18.dp, vertical = 16.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "KARTU ANGGOTA PENDAKI",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.5.sp,
                                            letterSpacing = 0.7.sp,
                                            color = Color(0xFF93C5FD)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color.White.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "ID BARU",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = authNavy.copy(alpha = 0.85f),
                                            border = BorderStroke(1.5.dp, authSky),
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = initials,
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 17.sp,
                                                    color = authSky
                                                )
                                            }
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = safeName,
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 18.sp,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Pendaki Terdaftar GoSummit",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.5.sp,
                                                color = Color(0xFFDBEAFE)
                                            )
                                        }
                                    }
                                }
                            }

                            // Dashed perforation line
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .padding(horizontal = 14.dp)
                                ) {
                                    drawLine(
                                        color = authBorder,
                                        start = Offset(0f, 0f),
                                        end = Offset(size.width, 0f),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f),
                                        strokeWidth = 2f
                                    )
                                }
                            }

                            // Bottom Identity Detail Row (padded end so circular stamp never overlaps text)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 122.dp, top = 6.dp, bottom = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "EMAIL AKUN BARU",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp,
                                    letterSpacing = 0.6.sp,
                                    color = Color(0xFF9AAAC4)
                                )
                                Text(
                                    text = safeEmail,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF93C5FD),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(emeraldBright)
                                    )
                                    Text(
                                        text = "Siap digunakan untuk masuk",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = Color(0xFFCBD5E1),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // 3. Official Emerald Registration Stamp + Shockwave Ripple
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 14.dp, bottom = 12.dp)
                                .size(102.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        alpha = if (rippleProgress.value > 0f && rippleProgress.value < 1f) {
                                            (1f - rippleProgress.value) * 0.65f
                                        } else {
                                            0f
                                        }
                                    }
                            ) {
                                val radius = (size.minDimension * 0.34f) +
                                    (size.minDimension * 0.24f * rippleProgress.value)
                                drawCircle(
                                    color = emeraldAccent,
                                    radius = radius,
                                    style = Stroke(width = 3.dp.toPx())
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .graphicsLayer {
                                        val s = stampScale.value
                                        scaleX = s
                                        scaleY = s
                                        alpha = stampAlpha.value
                                        rotationZ = -10f
                                    }
                                    .clip(CircleShape)
                                    .background(emeraldAccent.copy(alpha = 0.16f))
                                    .border(2.5.dp, emeraldAccent, CircleShape)
                                    .padding(5.dp)
                                    .border(1.dp, emeraldBright.copy(alpha = 0.78f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Terdaftar",
                                        tint = emeraldAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "TERDAFTAR",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 8.5.sp,
                                        letterSpacing = 0.5.sp,
                                        color = emeraldAccent,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "AKUN AKTIF",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 7.5.sp,
                                        color = emeraldBright
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 4. Footer Status + Quick Continue to Login Pill
            Column(
                modifier = Modifier.graphicsLayer {
                    alpha = footerAlpha.value
                    translationY = 12f * (1f - footerAlpha.value)
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = emeraldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Registrasi Berhasil • Akun Siap Login",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Silakan masuk menggunakan akun baru Anda di halaman login.",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.5.sp,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = emeraldAccent.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, emeraldBright.copy(alpha = 0.52f))
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(enabled = canSkipManually, role = Role.Button) {
                                finishOnce()
                            }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Lanjut ke Halaman Masuk",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Animasi Login Berhasil (Opsi 1) — *Basecamp Gate Unlock & Summit Greeting*.
 * Menampilkan cincin kompas berputar, transformasi emblem kunci -> puncak terverifikasi,
 * gelombang cahaya horizon biru-emerald, sapaan personal nama pengguna, serta bar sinkronisasi
 * sesi sebelum masuk mulus ke Beranda.
 */
@Composable
fun AlpineLoginSuccessOverlay(
    visible: Boolean,
    fullName: String,
    email: String,
    onOverlayFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!visible) return

    val haptic = LocalHapticFeedback.current
    val latestOnFinished = androidx.compose.runtime.rememberUpdatedState(onOverlayFinished)

    val safeEmail = remember(email) { email.trim() }
    val greetingName = remember(fullName, safeEmail) { extractGreetingName(fullName, safeEmail) }

    val backdropAlpha = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(0.76f) }
    val unlockProgress = remember { Animatable(0f) }
    val waveProgress = remember { Animatable(0f) }
    val greetingAlpha = remember { Animatable(0f) }
    val syncBarProgress = remember { Animatable(0f) }

    var isGateUnlocked by remember(safeEmail, fullName) { mutableStateOf(false) }
    var hasFinished by remember(safeEmail, fullName) { mutableStateOf(false) }
    var canSkipManually by remember(safeEmail, fullName) { mutableStateOf(false) }

    val finishOnce: () -> Unit = {
        if (!hasFinished) {
            hasFinished = true
            latestOnFinished.value.invoke()
        }
    }

    BackHandler(enabled = true) {
        if (canSkipManually) {
            finishOnce()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "login_gate_compass")
    val compassRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "login_compass_rotation"
    )

    LaunchedEffect(visible, safeEmail, greetingName) {
        isGateUnlocked = false
        hasFinished = false
        canSkipManually = false
        backdropAlpha.snapTo(0f)
        emblemScale.snapTo(0.76f)
        unlockProgress.snapTo(0f)
        waveProgress.snapTo(0f)
        greetingAlpha.snapTo(0f)
        syncBarProgress.snapTo(0f)

        // Beat 1: Atmospheric Auth backdrop + compass emblem pops in
        val fadeJob = launch {
            backdropAlpha.animateTo(1f, tween(durationMillis = 180, easing = FastOutSlowInEasing))
        }
        val scaleJob = launch {
            emblemScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.56f, stiffness = 420f)
            )
        }
        fadeJob.join()
        scaleJob.join()

        // Beat 2: Unlock gate transition + expanding horizon wave + haptic confirmation
        isGateUnlocked = true
        runCatching { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
        val unlockJob = launch {
            unlockProgress.animateTo(1f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
        }
        val waveJob = launch {
            waveProgress.animateTo(1f, tween(durationMillis = 620, easing = FastOutSlowInEasing))
        }
        greetingAlpha.animateTo(1f, tween(durationMillis = 240, easing = FastOutSlowInEasing))
        unlockJob.join()
        canSkipManually = true

        // Beat 3: Synchronizing basecamp progress sweep, brief dwell at 100%, then handoff to Home
        syncBarProgress.animateTo(1f, tween(durationMillis = 820, easing = FastOutSlowInEasing))
        waveJob.join()
        delay(420)
        finishOnce()
    }

    val authSky = Color(0xFF60A5FA)
    val authBlue = Color(0xFF2563EB)
    val emeraldAccent = Color(0xFF10B981)
    val emeraldBright = Color(0xFF34D399)
    val blockerInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(50f)
            .testTag("alpine_login_success_overlay")
            .graphicsLayer { alpha = backdropAlpha.value },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF050A17).copy(alpha = 0.96f))
                .clearAndSetSemantics {}
                .clickable(
                    interactionSource = blockerInteraction,
                    indication = null,
                    onClick = {}
                )
        )
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthInMax(420.dp)
                .fillMaxWidth()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Compass Telemetry Ring + Horizon Beacon Wave + Unlocking Squircle Emblem
            Box(
                modifier = Modifier.size(156.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val centerOffset = Offset(cx, cy)

                    // Subtle atmospheric glow shifting from sky blue to emerald
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                emeraldAccent.copy(alpha = 0.20f * unlockProgress.value + 0.06f),
                                authBlue.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = centerOffset,
                            radius = size.minDimension * 0.5f
                        ),
                        radius = size.minDimension * 0.5f,
                        center = centerOffset
                    )

                    // Expanding dual horizon beacon waves on unlock
                    val wave = waveProgress.value
                    if (wave > 0f && wave < 1f) {
                        val r1 = size.minDimension * (0.31f + 0.22f * wave)
                        val r2 = size.minDimension * (0.28f + 0.17f * wave)
                        drawCircle(
                            color = emeraldBright.copy(alpha = (1f - wave) * 0.60f),
                            radius = r1,
                            center = centerOffset,
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                        drawCircle(
                            color = authSky.copy(alpha = (1f - wave) * 0.42f),
                            radius = r2,
                            center = centerOffset,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }

                    // Rotating dashed telemetry compass ring
                    val ringRadius = 64.dp.toPx()
                    rotate(degrees = compassRotation, pivot = centerOffset) {
                        drawCircle(
                            color = if (isGateUnlocked) {
                                emeraldBright.copy(alpha = 0.34f)
                            } else {
                                authSky.copy(alpha = 0.28f)
                            },
                            radius = ringRadius,
                            center = centerOffset,
                            style = Stroke(
                                width = 1.25.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()))
                            )
                        )
                    }

                    // Cardinal compass tick marks
                    val tickInner = 56.dp.toPx()
                    val tickLen = 6.dp.toPx()
                    val tickColor = if (isGateUnlocked) emeraldBright.copy(alpha = 0.72f) else authSky.copy(alpha = 0.55f)
                    drawLine(tickColor, Offset(cx, cy - tickInner), Offset(cx, cy - tickInner - tickLen), 1.5.dp.toPx(), StrokeCap.Round)
                    drawLine(tickColor, Offset(cx, cy + tickInner), Offset(cx, cy + tickInner + tickLen), 1.5.dp.toPx(), StrokeCap.Round)
                    drawLine(tickColor, Offset(cx - tickInner, cy), Offset(cx - tickInner - tickLen, cy), 1.5.dp.toPx(), StrokeCap.Round)
                    drawLine(tickColor, Offset(cx + tickInner, cy), Offset(cx + tickInner + tickLen, cy), 1.5.dp.toPx(), StrokeCap.Round)
                }

                // Center Emblem Squircle + Corner Verified Badge
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .graphicsLayer {
                            val s = emblemScale.value
                            scaleX = s
                            scaleY = s
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF0F1930),
                        border = BorderStroke(
                            2.dp,
                            Brush.linearGradient(
                                colors = if (isGateUnlocked) {
                                    listOf(emeraldBright, emeraldAccent, authSky)
                                } else {
                                    listOf(authSky, authBlue)
                                }
                            )
                        ),
                        shadowElevation = 10.dp,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedContent(
                                targetState = isGateUnlocked,
                                transitionSpec = {
                                    (scaleIn(initialScale = 0.72f, animationSpec = tween(220)) +
                                        fadeIn(tween(180))) togetherWith
                                        (scaleOut(targetScale = 1.15f, animationSpec = tween(140)) +
                                            fadeOut(tween(120)))
                                },
                                label = "gate_unlock_emblem"
                            ) { unlocked ->
                                Icon(
                                    imageVector = if (unlocked) Icons.Default.Terrain else Icons.Default.LockOpen,
                                    contentDescription = if (unlocked) "Login Berhasil" else "Membuka Gerbang",
                                    tint = if (unlocked) emeraldBright else authSky,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }
                    }

                    // Small Verified Seal docked at bottom-right of Emblem
                    if (isGateUnlocked) {
                        Surface(
                            shape = CircleShape,
                            color = emeraldAccent,
                            border = BorderStroke(2.dp, Color(0xFF050A17)),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(28.dp)
                                .graphicsLayer {
                                    val badgeScale = 0.5f + 0.5f * unlockProgress.value
                                    scaleX = badgeScale
                                    scaleY = badgeScale
                                    alpha = unlockProgress.value
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Eyebrow & Personalized Greeting
            Column(
                modifier = Modifier.graphicsLayer {
                    alpha = greetingAlpha.value
                    translationY = 14f * (1f - greetingAlpha.value)
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = emeraldAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, emeraldBright.copy(alpha = 0.38f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = emeraldBright,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "AUTENTIKASI BERHASIL • GERBANG TERBUKA",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp,
                            color = emeraldBright
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Selamat Datang, $greetingName!",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 23.sp,
                    lineHeight = 29.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (safeEmail.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = safeEmail,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = Color(0xFF93C5FD),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 3. Basecamp Sync Progress Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(emeraldBright)
                    )
                    Text(
                        text = "Sesi Aktif • Membuka Beranda…",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = Color(0xFFCBD5E1)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .width(196.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF1E293B))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(syncBarProgress.value.coerceIn(0.08f, 1f))
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(authBlue, authSky, emeraldBright)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(enabled = canSkipManually, role = Role.Button) {
                                finishOnce()
                            }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Masuk Beranda Sekarang",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun Modifier.widthInMax(maxDp: androidx.compose.ui.unit.Dp): Modifier =
    this.widthIn(max = maxDp)



