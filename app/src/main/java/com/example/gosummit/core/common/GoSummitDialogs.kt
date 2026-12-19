package com.example.gosummit.core.common

import android.view.ViewGroup
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.GoSummitVisualStyle
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.LocalGoSummitVisualStyle
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import com.example.gosummit.ui.theme.resolveLiquidGlassPalette

private val LocalModalProgress = staticCompositionLocalOf<State<Float>> { mutableFloatStateOf(1f) }
private val LocalModalVisible = staticCompositionLocalOf { true }
private val ModalEnterEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

/** Keep the window composed until exit finishes, including externally triggered dismissals. */
@Composable
fun GoSummitModalVisibility(visible: Boolean, content: @Composable () -> Unit) {
    val visibility = remember { MutableTransitionState(false) }
    visibility.targetState = visible
    val transition = rememberTransition(visibility, label = "Modal visibility")
    val progress = transition.animateFloat(
        transitionSpec = {
            if (targetState) tween(FEEDBACK_MOTION_MS, easing = ModalEnterEasing)
            else tween(FEEDBACK_MOTION_MS, easing = FastOutSlowInEasing)
        },
        label = "Modal scale and opacity"
    ) {
        if (it) 1f else 0f
    }
    if (transition.currentState || transition.targetState) {
        CompositionLocalProvider(LocalModalProgress provides progress, LocalModalVisible provides visible, content = content)
    }
}

/** Retain nullable selections during exit without dereferencing a cleared ViewModel value. */
@Composable
fun <T : Any> GoSummitModalItem(item: T?, content: @Composable (T) -> Unit) {
    var retained by remember { mutableStateOf(item) }
    if (item != null) retained = item
    GoSummitModalVisibility(item != null) { retained?.let { content(it) } }
}

@Composable
fun GoSummitDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(),
    edgeToEdge: Boolean = false,
    content: @Composable () -> Unit
) {
    val progress = LocalModalProgress.current
    val visible = LocalModalVisible.current
    val fullScreenProperties = remember(properties) {
        DialogProperties(
            dismissOnBackPress = properties.dismissOnBackPress,
            dismissOnClickOutside = properties.dismissOnClickOutside,
            securePolicy = properties.securePolicy,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    }
    Dialog(onDismissRequest = { if (visible) onDismissRequest() }, properties = fullScreenProperties) {
        val view = LocalView.current
        SideEffect {
            (view.parent as? DialogWindowProvider)?.window?.let { window ->
                window.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                window.setDimAmount(0f)
                @Suppress("DEPRECATION")
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                @Suppress("DEPRECATION")
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
            }
        }
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 0.52f * progress.value }
                    .background(Color.Black)
                    .pointerInput(properties.dismissOnClickOutside, visible, onDismissRequest) {
                        if (properties.dismissOnClickOutside && visible) {
                            detectTapGestures { onDismissRequest() }
                        }
                    }
            )
            Box(
                modifier = Modifier
                    .then(
                        if (edgeToEdge) Modifier
                        else Modifier.systemBarsPadding().imePadding()
                    )
                    .then(
                        if (!edgeToEdge && properties.usePlatformDefaultWidth) {
                            Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(horizontal = 24.dp)
                        } else {
                            Modifier
                        }
                    )
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Main)
                                event.changes.forEach { change ->
                                    if (!change.isConsumed &&
                                        (change.changedToDownIgnoreConsumed() || change.changedToUpIgnoreConsumed())
                                    ) {
                                        change.consume()
                                    }
                                }
                            }
                        }
                    }
                    .graphicsLayer {
                        val p = progress.value
                        val scale = 0.94f + 0.06f * p
                        alpha = p
                        scaleX = scale
                        scaleY = scale
                        translationY = (1f - p) * 18f
                    },
                contentAlignment = Alignment.Center
            ) {
                content()
            }
        }
        GoSummitNotificationLayer()
    }
}

@Composable
fun GoSummitDialogIconBadge(
    imageVector: ImageVector,
    tint: Color,
    containerColor: Color,
    borderColor: Color = tint.copy(alpha = 0.28f),
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    iconSize: Dp = 24.dp,
    shape: Shape = RoundedCornerShape(16.dp)
) {
    Surface(
        modifier = modifier.size(size),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = imageVector,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/** Shared shell for confirmations and small informational/form dialogs. */
@Composable
fun GoSummitConfirmationDialog(
    onDismissRequest: () -> Unit,
    confirmButton: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    shape: Shape = RoundedCornerShape(28.dp),
    containerColor: Color = GoSummitThemeColors.current.surface,
    iconContentColor: Color = GoSummitThemeColors.current.primary,
    titleContentColor: Color = GoSummitThemeColors.current.textPrimary,
    textContentColor: Color = GoSummitThemeColors.current.textSecondary,
    tonalElevation: Dp = 0.dp,
    properties: DialogProperties = DialogProperties()
) {
    val themeColors = GoSummitThemeColors.current
    val isLiquidGlass = LocalGoSummitVisualStyle.current == GoSummitVisualStyle.LiquidGlass
    val glassPalette = remember(themeColors.isDark) {
        resolveLiquidGlassPalette(themeColors, LiquidGlassTier.Overlay)
    }
    val effectiveContainerColor = if (isLiquidGlass && containerColor == themeColors.surface) {
        glassPalette.fillTop
    } else if (isLiquidGlass) {
        containerColor.copy(alpha = (containerColor.alpha * 0.94f).coerceIn(0.84f, 0.94f))
    } else {
        containerColor
    }
    val effectiveBorder = remember(isLiquidGlass, themeColors.border, glassPalette) {
        if (isLiquidGlass) {
            BorderStroke(
                width = glassPalette.borderWidth,
                brush = Brush.linearGradient(
                    colors = listOf(
                        glassPalette.rimTopStart,
                        glassPalette.rimMid,
                        glassPalette.rimBottomEnd
                    )
                )
            )
        } else {
            BorderStroke(1.dp, themeColors.border)
        }
    }
    val innerSheen = remember(isLiquidGlass, glassPalette) {
        if (isLiquidGlass) {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to glassPalette.innerSheenTop,
                    0.26f to glassPalette.innerSheenMid,
                    0.55f to Color.Transparent
                )
            )
        } else null
    }

    GoSummitDialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = properties.dismissOnBackPress,
            dismissOnClickOutside = properties.dismissOnClickOutside,
            securePolicy = properties.securePolicy,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = properties.decorFitsSystemWindows
        )
    ) {
        Surface(
            modifier = modifier.widthIn(max = 560.dp).fillMaxWidth().padding(24.dp),
            shape = shape,
            color = effectiveContainerColor,
            tonalElevation = tonalElevation,
            shadowElevation = if (isLiquidGlass) glassPalette.shadowElevation else if (themeColors.isDark) 16.dp else 12.dp,
            border = effectiveBorder
        ) {
            Column(
                modifier = Modifier
                    .then(if (innerSheen != null) Modifier.background(innerSheen) else Modifier)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (icon != null) {
                        CompositionLocalProvider(LocalContentColor provides iconContentColor) { icon() }
                    }
                    if (title != null) {
                        CompositionLocalProvider(LocalContentColor provides titleContentColor) {
                            ProvideTextStyle(
                                MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            ) { title() }
                        }
                    }
                    if (text != null) {
                        CompositionLocalProvider(LocalContentColor provides textContentColor) {
                            ProvideTextStyle(
                                MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    lineHeight = 21.sp
                                )
                            ) { text() }
                        }
                    }
                }
                if (confirmButton != null || dismissButton != null) {
                    // Full-width actions also accommodate long translations and large font sizes.
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        confirmButton?.invoke()
                        dismissButton?.invoke()
                    }
                }
            }
        }
    }
}

@Composable
fun GoSummitConfirmButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = if (destructive) GoSummitThemeColors.current.dangerBg else GoSummitThemeColors.current.primarySolid,
        contentColor = if (destructive) GoSummitThemeColors.current.dangerText else Color.White,
        disabledContainerColor = (if (destructive) GoSummitThemeColors.current.dangerBg else GoSummitThemeColors.current.primarySolid).copy(alpha = 0.55f),
        disabledContentColor = (if (destructive) GoSummitThemeColors.current.dangerText else Color.White).copy(alpha = 0.72f)
    ),
    shape: Shape = RoundedCornerShape(14.dp),
    border: BorderStroke? = if (destructive) BorderStroke(1.dp, GoSummitThemeColors.current.dangerBorder) else null,
    content: @Composable RowScope.() -> Unit
) {
    val active = enabled && LocalModalVisible.current
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .pressScale(interactionSource, enabled = active),
        enabled = active,
        interactionSource = interactionSource,
        shape = shape,
        colors = colors,
        border = border
    ) {
        ProvideTextStyle(
            MaterialTheme.typography.labelLarge.copy(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold
            )
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

@Composable
fun GoSummitDismissButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(
        containerColor = GoSummitThemeColors.current.surfaceInset.copy(
            alpha = if (GoSummitThemeColors.current.isDark) 0.72f else 0.92f
        ),
        contentColor = GoSummitThemeColors.current.textSecondary
    ),
    shape: Shape = RoundedCornerShape(14.dp),
    border: BorderStroke? = BorderStroke(1.dp, GoSummitThemeColors.current.border),
    content: @Composable RowScope.() -> Unit
) {
    val active = enabled && LocalModalVisible.current
    val interactionSource = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .pressScale(interactionSource, enabled = active),
        enabled = active,
        interactionSource = interactionSource,
        shape = shape,
        colors = colors,
        border = border
    ) {
        ProvideTextStyle(
            MaterialTheme.typography.labelLarge.copy(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold
            )
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}
