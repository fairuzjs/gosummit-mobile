package com.example.gosummit.core.common

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.GoSummitVisualStyle
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.LocalGoSummitVisualStyle
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import com.example.gosummit.ui.theme.resolveLiquidGlassPalette
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

internal const val NOTIFICATION_DURATION_MS = 3_000L
internal const val FEEDBACK_MOTION_MS = 240

enum class NotificationStatus { Success, Error, Warning, Info }

/** Compatibility for existing feedback strings; new callers can supply an explicit status. */
internal fun notificationStatus(message: String): NotificationStatus {
    val text = message.lowercase()
    return when {
        listOf("gagal", "tidak dapat", "tidak bisa", "error", "tidak terpasang").any(text::contains) -> NotificationStatus.Error
        listOf("diperlukan", "lengkapi", "belum", "tidak valid", "tidak tersedia").any(text::contains) -> NotificationStatus.Warning
        listOf("berhasil", "disalin", "diperbarui", "disimpan", "dikirim", "dihapus", "direset").any(text::contains) -> NotificationStatus.Success
        else -> NotificationStatus.Info
    }
}

internal fun conciseNotification(message: String): String = when (message) {
    "Data rombongan 5 pendaki berhasil disimpan!" -> "Berhasil memperbarui data rombongan"
    "Profil berhasil diperbarui!", "Profil berhasil diperbarui." -> "Berhasil memperbarui profil"
    "Rincian estimasi disalin ke clipboard!" -> "Rincian estimasi disalin"
    "Tautan profil berhasil disalin!" -> "Tautan profil disalin"
    else -> message.trim()
}

@Stable
class GoSummitNotificationState {
    internal class Entry(val message: String, val status: NotificationStatus, val actionLabel: String?) {
        val result = CompletableDeferred<SnackbarResult>()
        fun dismiss() { result.complete(SnackbarResult.Dismissed) }
    }

    private val queue = Channel<Entry>(Channel.UNLIMITED)
    internal var current by mutableStateOf<Entry?>(null)
        private set
    internal var visible by mutableStateOf(false)
        private set
    internal val layers = mutableStateListOf<Any>()
    internal var forceClassicSolid by mutableStateOf(false)

    // Kept for existing dismiss-before-show call sites.
    val currentSnackbarData: DismissHandle?
        get() = current?.let { entry -> DismissHandle(entry::dismiss) }

    class DismissHandle internal constructor(private val onDismiss: () -> Unit) {
        fun dismiss() = onDismiss()
    }

    fun show(message: CharSequence?, status: NotificationStatus? = null) {
        enqueue(message?.toString().orEmpty(), null, status)
    }

    @Suppress("UNUSED_PARAMETER")
    suspend fun showSnackbar(
        message: String,
        actionLabel: String? = null,
        withDismissAction: Boolean = false,
        duration: SnackbarDuration = SnackbarDuration.Short,
        status: NotificationStatus? = null
    ): SnackbarResult = enqueue(message, actionLabel, status)?.result?.await() ?: SnackbarResult.Dismissed

    private fun enqueue(message: String, action: String?, status: NotificationStatus?): Entry? {
        val text = conciseNotification(message)
        if (text.isBlank()) return null
        return Entry(text, status ?: notificationStatus(message), action).also { queue.trySend(it) }
    }

    /** One app-scoped consumer: navigation or moving between windows never cancels feedback. */
    internal suspend fun run(awaitFrame: suspend () -> Unit = { withFrameNanos { } }) {
        for (entry in queue) {
            current = entry
            visible = false
            // Give the host a frame at its initial position before entering.
            awaitFrame()
            awaitFrame()
            visible = true
            delay(FEEDBACK_MOTION_MS.toLong())
            val result = withTimeoutOrNull(NOTIFICATION_DURATION_MS) { entry.result.await() }
                ?: SnackbarResult.Dismissed
            visible = false
            delay(FEEDBACK_MOTION_MS.toLong())
            current = null
            entry.result.complete(result)
        }
    }
}

private val LocalHasFeedbackProvider = staticCompositionLocalOf { false }

val LocalGoSummitNotifications = staticCompositionLocalOf<GoSummitNotificationState> {
    error("GoSummitFeedbackProvider is required")
}

@Composable
fun GoSummitFeedbackProvider(content: @Composable () -> Unit) {
    if (LocalHasFeedbackProvider.current) {
        content()
        return
    }
    val state = remember { GoSummitNotificationState() }
    LaunchedEffect(state) { state.run() }
    CompositionLocalProvider(
        LocalGoSummitNotifications provides state,
        LocalHasFeedbackProvider provides true
    ) {
        content()
        if (state.layers.isEmpty()) GoSummitNotificationHost(state)
    }
}

/** Install inside a Dialog or ModalBottomSheet window so feedback is above its scrim. */
@Composable
fun GoSummitNotificationLayer() {
    val state = LocalGoSummitNotifications.current
    val token = remember { Any() }
    DisposableEffect(state, token) {
        state.layers.add(token)
        onDispose { state.layers.remove(token) }
    }
    if (state.layers.lastOrNull() === token) GoSummitNotificationHost(state)
}

private data class NotificationVisuals(
    val accent: androidx.compose.ui.graphics.Color,
    val badgeBg: androidx.compose.ui.graphics.Color,
    val borderColor: androidx.compose.ui.graphics.Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String
)

@Composable
private fun GoSummitNotificationHost(state: GoSummitNotificationState) {
    val entry = state.current ?: return
    val colors = GoSummitThemeColors.current
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val safeInsets = WindowInsets.safeDrawing
    val headroomPx = with(density) { 32.dp.roundToPx() }
    val restTopPx = safeInsets.getTop(density) + with(density) { 12.dp.roundToPx() }
    val popupTopPx = (restTopPx - headroomPx).coerceAtLeast(0)
    val topHeadroomDp = with(density) { (restTopPx - popupTopPx).toDp() }
    val left = safeInsets.getLeft(density, layoutDirection)
    val right = safeInsets.getRight(density, layoutDirection)
    val windowWidth = LocalWindowInfo.current.containerSize.width
    val availableWidth = with(density) { (windowWidth - left - right).coerceAtLeast(1).toDp() }
    val position = remember(popupTopPx, left, right) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize
            ) = IntOffset(left + (windowSize.width - left - right - popupContentSize.width) / 2, popupTopPx)
        }
    }
    Popup(popupPositionProvider = position, properties = PopupProperties(focusable = false)) {
        val alpha by animateFloatAsState(
            targetValue = if (state.visible) 1f else 0f,
            animationSpec = tween(
                durationMillis = FEEDBACK_MOTION_MS,
                easing = if (state.visible) FastOutSlowInEasing else FastOutLinearInEasing
            ),
            label = "Notification opacity"
        )
        val scale by animateFloatAsState(
            targetValue = if (state.visible) 1f else 0.94f,
            animationSpec = if (state.visible) {
                spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMedium)
            } else {
                tween(FEEDBACK_MOTION_MS)
            },
            label = "Notification scale"
        )
        val offset by animateIntAsState(
            targetValue = if (state.visible) 0 else with(density) { (-28).dp.roundToPx() },
            animationSpec = if (state.visible) {
                spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMedium)
            } else {
                tween(FEEDBACK_MOTION_MS)
            },
            label = "Notification slide"
        )
        var dragOffsetY by remember(entry) { mutableFloatStateOf(0f) }
        val smoothDragOffsetY by animateFloatAsState(
            targetValue = dragOffsetY,
            animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
            label = "Notification drag settle"
        )
        val dismissThresholdPx = with(density) { 28.dp.toPx() }
        val visuals = when (entry.status) {
            NotificationStatus.Success -> NotificationVisuals(
                colors.emeraldText, colors.emeraldBg, colors.emeraldBorder, Icons.Outlined.CheckCircle, "Berhasil"
            )
            NotificationStatus.Error -> NotificationVisuals(
                colors.dangerText, colors.dangerBg, colors.dangerBorder, Icons.Outlined.ErrorOutline, "Kesalahan"
            )
            NotificationStatus.Warning -> NotificationVisuals(
                colors.warningText, colors.warningBg, colors.warningBorder, Icons.Outlined.WarningAmber, "Perhatian"
            )
            NotificationStatus.Info -> NotificationVisuals(
                colors.infoText, colors.infoBg, colors.infoBorder, Icons.Outlined.Info, "Informasi"
            )
        }
        val isLiquidGlass = LocalGoSummitVisualStyle.current == GoSummitVisualStyle.LiquidGlass && !state.forceClassicSolid
        val glassPalette = remember(colors.isDark) {
            resolveLiquidGlassPalette(colors, LiquidGlassTier.Overlay)
        }
        val surfaceColor = when {
            isLiquidGlass -> glassPalette.fillTop
            colors.isDark -> colors.surfaceElevated
            else -> colors.surface
        }
        val surfaceBorder = remember(isLiquidGlass, colors.isDark, visuals.borderColor, glassPalette) {
            if (isLiquidGlass) {
                BorderStroke(
                    width = 1.1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            glassPalette.rimTopStart,
                            visuals.borderColor.copy(alpha = if (colors.isDark) 0.55f else 0.72f),
                            glassPalette.rimBottomEnd
                        )
                    )
                )
            } else {
                BorderStroke(1.dp, visuals.borderColor)
            }
        }
        val topSheenBrush = remember(isLiquidGlass, glassPalette) {
            if (isLiquidGlass) {
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to glassPalette.innerSheenTop,
                        0.45f to glassPalette.innerSheenMid,
                        1.0f to Color.Transparent
                    )
                )
            } else null
        }

        Box(modifier = Modifier.padding(top = topHeadroomDp, bottom = 18.dp)) {
            Surface(
                modifier = Modifier
                    .widthIn(max = minOf(520.dp, availableWidth))
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .draggable(
                        orientation = Orientation.Vertical,
                        state = rememberDraggableState { delta ->
                            if (delta < 0f || dragOffsetY < 0f) {
                                dragOffsetY = (dragOffsetY + delta).coerceIn(-dismissThresholdPx * 2f, 0f)
                            }
                        },
                        onDragStopped = {
                            if (dragOffsetY <= -dismissThresholdPx) entry.dismiss() else dragOffsetY = 0f
                        }
                    )
                    .graphicsLayer {
                        val dragFade = (-smoothDragOffsetY / (dismissThresholdPx * 2.4f)).coerceIn(0f, 0.55f)
                        this.alpha = (alpha * (1f - dragFade)).coerceIn(0f, 1f)
                        scaleX = scale
                        scaleY = scale
                        translationY = offset.toFloat() + smoothDragOffsetY
                    }
                    .semantics { liveRegion = LiveRegionMode.Polite },
                shape = RoundedCornerShape(22.dp),
                color = surfaceColor,
                contentColor = colors.textPrimary,
                shadowElevation = if (isLiquidGlass) glassPalette.shadowElevation else if (colors.isDark) 12.dp else 10.dp,
                border = surfaceBorder
            ) {
                Row(
                    modifier = Modifier
                        .then(if (topSheenBrush != null) Modifier.background(topSheenBrush) else Modifier)
                        .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = visuals.badgeBg,
                        border = BorderStroke(1.dp, visuals.borderColor)
                    ) {
                        Icon(
                            imageVector = visuals.icon,
                            contentDescription = visuals.label,
                            tint = visuals.accent,
                            modifier = Modifier.padding(9.dp).size(20.dp)
                        )
                    }
                    Text(
                        text = entry.message,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 20.sp
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (entry.actionLabel != null) {
                        val actionInteraction = remember { MutableInteractionSource() }
                        TextButton(
                            onClick = { entry.result.complete(SnackbarResult.ActionPerformed) },
                            interactionSource = actionInteraction,
                            modifier = Modifier.pressScale(actionInteraction),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.textButtonColors(contentColor = visuals.accent),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = entry.actionLabel,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    } else {
                        val dismissInteraction = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = entry::dismiss,
                            interactionSource = dismissInteraction,
                            modifier = Modifier.size(38.dp).pressScale(dismissInteraction)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Tutup notifikasi",
                                tint = colors.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
