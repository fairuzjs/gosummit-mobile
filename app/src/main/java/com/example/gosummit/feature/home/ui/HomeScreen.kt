package com.example.gosummit.feature.home.ui

import com.example.gosummit.core.common.GoSummitModalVisibility
import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gosummit.core.common.AnimatedCounterText
import com.example.gosummit.core.common.ErrorStateView
import com.example.gosummit.core.common.Formatters
import com.example.gosummit.core.common.GoSummitBrandMark
import com.example.gosummit.core.common.HomeRecommendedShimmerRow
import com.example.gosummit.core.common.HomeSearchShimmerList
import com.example.gosummit.core.common.HomeUtilityPrefs
import com.example.gosummit.core.common.InteractiveSearchBar
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.core.common.Resource
import com.example.gosummit.core.common.UtilityFeatureId
import com.example.gosummit.core.common.formatNotificationBadgeCount
import com.example.gosummit.core.common.pressScale
import com.example.gosummit.core.navigation.HeroTransitionCoordinator
import com.example.gosummit.core.navigation.LocalHeroTransition
import com.example.gosummit.core.navigation.LocalSharedHeroController
import com.example.gosummit.core.navigation.SplashPhase
import com.example.gosummit.core.navigation.mountainHeroSharedElement
import com.example.gosummit.core.navigation.rememberHeroImageRequest
import com.example.gosummit.core.widget.ClimbingCountdownHelper
import com.example.gosummit.core.widget.TicketWidgetSyncManager
import com.example.gosummit.data.repository.NotificationRepository
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.CommunityReview
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.STATIC_BASECAMP_CONTACTS
import com.example.gosummit.feature.explore.ui.components.MountainCompactCard
import com.example.gosummit.feature.home.viewmodel.HomeViewModel
import com.example.gosummit.ui.theme.AlpineBlueAccent
import com.example.gosummit.ui.theme.AlpineBlueLight
import com.example.gosummit.ui.theme.AlpineEmerald
import com.example.gosummit.ui.theme.AlpineEmeraldDark
import com.example.gosummit.ui.theme.AlpineNavyBg
import com.example.gosummit.ui.theme.AlpineTypography
import com.example.gosummit.ui.theme.GoSummitColors
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import com.example.gosummit.ui.theme.ambientAlpineBackdrop
import com.example.gosummit.ui.theme.liquidGlass
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
private fun HomeTypographyScope(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = AlpineTypography,
        content = content
    )
}

internal data class HomeCountdownTime(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val isToday: Boolean = false,
    val isPast: Boolean = false
)

internal fun calculateHomeCountdown(
    dateString: String,
    nowMs: Long = System.currentTimeMillis(),
    zoneId: ZoneId = ZoneId.systemDefault()
): HomeCountdownTime {
    if (dateString.isBlank()) {
        return HomeCountdownTime(4, 5, 41)
    }
    return try {
        val dates = ClimbingCountdownHelper.parseDates(dateString)
        val startDate = dates.firstOrNull() ?: return HomeCountdownTime(4, 5, 41)
        val endDate = dates.lastOrNull() ?: startDate

        val today = Instant.ofEpochMilli(nowMs).atZone(zoneId).toLocalDate()
        if (today.isAfter(endDate)) {
            return HomeCountdownTime(0, 0, 0, isToday = false, isPast = true)
        }

        // Check-in Posko 07:00
        val targetStartMs = startDate.atTime(7, 0).atZone(zoneId).toInstant().toEpochMilli()
        val isToday = !today.isBefore(startDate) && !today.isAfter(endDate)

        if (nowMs >= targetStartMs) {
            return HomeCountdownTime(0, 0, 0, isToday = isToday, isPast = false)
        }

        val diffMs = (targetStartMs - nowMs).coerceAtLeast(0L)
        val totalMinutes = diffMs / 60_000L
        val totalHours = totalMinutes / 60L
        val days = totalHours / 24L
        val hours = totalHours % 24L
        val minutes = totalMinutes % 60L
        HomeCountdownTime(days = days, hours = hours, minutes = minutes, isToday = isToday, isPast = false)
    } catch (_: Exception) {
        HomeCountdownTime(4, 5, 41)
    }
}

internal fun resolveMountainDisplayTitle(rawName: String): String {
    val clean = rawName.trim().ifBlank { "Gunung Rinjani" }
    return if (clean.startsWith("Gunung", ignoreCase = true)) clean else "Gunung $clean"
}

internal fun resolveActiveTrailLabel(mountainName: String, mountain: Mountain?): String {
    val basecampMatch = STATIC_BASECAMP_CONTACTS.firstOrNull { contact ->
        contact.mountainName.equals(mountainName, ignoreCase = true) ||
            mountainName.contains(contact.mountainName.removePrefix("Gunung ").trim(), ignoreCase = true) ||
            contact.mountainName.contains(mountainName.removePrefix("Gunung ").trim(), ignoreCase = true)
    }
    if (basecampMatch != null) {
        val cleanTrail = basecampMatch.trailName
            .substringBefore("(")
            .trim()
            .replace(Regex("^Jalur\\s+", RegexOption.IGNORE_CASE), "")
            .trim()
        if (cleanTrail.isNotBlank()) return "Via $cleanTrail"
    }

    val knownTrail = when {
        mountainName.contains("Rinjani", ignoreCase = true) -> "Via Sembalun"
        mountainName.contains("Semeru", ignoreCase = true) -> "Via Ranupani"
        mountainName.contains("Merbabu", ignoreCase = true) -> "Via Selo"
        mountainName.contains("Sumbing", ignoreCase = true) -> "Via Garung"
        mountainName.contains("Sindoro", ignoreCase = true) -> "Via Kledung"
        mountainName.contains("Prau", ignoreCase = true) -> "Via Patak Banteng"
        mountainName.contains("Gede", ignoreCase = true) -> "Via Cibodas"
        mountainName.contains("Agung", ignoreCase = true) -> "Via Besakih"
        mountainName.contains("Arjuno", ignoreCase = true) -> "Via Tretes"
        mountainName.contains("Lawu", ignoreCase = true) -> "Via Cemoro Sewu"
        mountainName.contains("Slamet", ignoreCase = true) -> "Via Bambangan"
        else -> null
    }
    if (knownTrail != null) return knownTrail

    val loc = mountain?.location?.substringBefore(",")?.trim()
    return if (!loc.isNullOrBlank()) "Via $loc" else "Jalur Resmi"
}

internal fun resolveElevationLabel(mountainName: String, mountain: Mountain?): String {
    val meters = mountain?.elevationMeters?.takeIf { it > 0 } ?: when {
        mountainName.contains("Rinjani", ignoreCase = true) -> 3726
        mountainName.contains("Semeru", ignoreCase = true) -> 3676
        mountainName.contains("Slamet", ignoreCase = true) -> 3428
        mountainName.contains("Sumbing", ignoreCase = true) -> 3371
        mountainName.contains("Arjuno", ignoreCase = true) -> 3339
        mountainName.contains("Lawu", ignoreCase = true) -> 3265
        mountainName.contains("Sindoro", ignoreCase = true) -> 3153
        mountainName.contains("Merbabu", ignoreCase = true) -> 3145
        mountainName.contains("Agung", ignoreCase = true) -> 3142
        mountainName.contains("Gede", ignoreCase = true) -> 2958
        mountainName.contains("Prau", ignoreCase = true) -> 2565
        else -> 0
    }
    if (meters <= 0) return ""
    return "${Formatters.formatIntegerId(meters)} mdpl"
}

internal fun formatDisplayClimbingDate(rawDate: String): String {
    val trimmed = rawDate.trim()
    if (trimmed.isBlank()) return "Segera"
    if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(trimmed)) {
        return runCatching {
            val date = LocalDate.parse(trimmed)
            date.format(Formatters.displayDateFormatter)
        }.getOrDefault(trimmed)
    }
    return trimmed
}

@Composable
fun HomeScreen(
    onNavigateToExplore: () -> Unit,
    onNavigateToMountainDetail: (String) -> Unit,
    onNavigateToTickets: () -> Unit = {},
    onNavigateToTicketDetail: (String) -> Unit = {},
    onNavigateToCalculator: () -> Unit = {},
    onNavigateToHikingCost: () -> Unit = {},
    onNavigateToThermalSafety: () -> Unit = {},
    onNavigateToHikingTime: () -> Unit = {},
    onNavigateToWeather: () -> Unit = {},
    onNavigateToEarthquake: () -> Unit = {},
    onNavigateToBasecampContact: () -> Unit = {},
    onNavigateToNews: () -> Unit = {},
    isTabActive: Boolean = true,
    isSharedHeroSourceActive: Boolean = isTabActive,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel()
) {
    HomeTypographyScope {
        val uiState by viewModel.uiState.collectAsState()
        val context = LocalContext.current
        val notifications = LocalGoSummitNotifications.current
        val colors = GoSummitThemeColors.current
        var pinnedUtilities by remember(context) {
            mutableStateOf(HomeUtilityPrefs.getPinnedUtilities(context))
        }
        val openUtilityFeature: (UtilityFeatureId) -> Unit = { featureId ->
            when (featureId) {
                UtilityFeatureId.EARTHQUAKE -> onNavigateToEarthquake()
                UtilityFeatureId.WEATHER -> onNavigateToWeather()
                UtilityFeatureId.THERMAL_SAFETY -> onNavigateToThermalSafety()
                UtilityFeatureId.BASECAMP_CONTACT -> onNavigateToBasecampContact()
                UtilityFeatureId.HIKING_COST -> onNavigateToHikingCost()
                UtilityFeatureId.HIKING_TIME -> onNavigateToHikingTime()
                UtilityFeatureId.NEWS -> onNavigateToNews()
                UtilityFeatureId.CALCULATOR -> onNavigateToCalculator()
            }
        }
        val userName = uiState.userProfile?.fullName?.takeIf { it.isNotBlank() } ?: "Pendaki"
        val userPhotoUrl = uiState.userProfile?.photoUrl
        val heroCoordinator = LocalHeroTransition.current

        val splashPhase = heroCoordinator?.phase
        LaunchedEffect(uiState.confirmedWidgetBooking, uiState.bookingsLoaded, uiState.allMountains, splashPhase) {
            if (uiState.bookingsLoaded && (splashPhase == null || splashPhase == SplashPhase.COMPLETED)) {
                val widgetElevation = uiState.confirmedWidgetBooking?.let { booking ->
                    uiState.findMountainForBooking(booking)?.elevationMeters ?: 0
                } ?: 0
                TicketWidgetSyncManager.syncFromConfirmedBooking(
                    context = context,
                    booking = uiState.confirmedWidgetBooking,
                    elevationMeters = widgetElevation
                )
            }
        }

        // Expandable E-Ticket accordion state (collapsed by default)
        var isTicketExpanded by remember { mutableStateOf(false) }

        var showReviewInfoDialog by remember { mutableStateOf(false) }
        var showAllUtilitiesSheet by remember { mutableStateOf(false) }
        var showNotificationPopup by remember { mutableStateOf(false) }
        val notificationPopupTransition = remember { MutableTransitionState(false) }
        LaunchedEffect(showNotificationPopup) {
            notificationPopupTransition.targetState = showNotificationPopup
        }
        LaunchedEffect(isTabActive) {
            if (!isTabActive) {
                showNotificationPopup = false
                showAllUtilitiesSheet = false
            }
        }
        val shouldRenderNotificationPopup =
            notificationPopupTransition.currentState || notificationPopupTransition.targetState

        val bellRingAngle = remember { Animatable(0f) }
        var lastObservedUnreadCount by remember { mutableIntStateOf(uiState.unreadCount) }
        LaunchedEffect(uiState.unreadCount, isTabActive) {
            if (isTabActive && uiState.unreadCount > lastObservedUnreadCount) {
                bellRingAngle.snapTo(0f)
                bellRingAngle.animateTo(-14f, animationSpec = tween(65, easing = FastOutSlowInEasing))
                bellRingAngle.animateTo(12f, animationSpec = tween(80, easing = FastOutSlowInEasing))
                bellRingAngle.animateTo(-6f, animationSpec = tween(70, easing = FastOutSlowInEasing))
                bellRingAngle.animateTo(0f, animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
            }
            lastObservedUnreadCount = uiState.unreadCount
        }
        val homeListState = rememberLazyListState()
        val recommendedRowState = rememberLazyListState()
        val reviewsRowState = rememberLazyListState()
        val topGlowBrush = remember(colors.isDark, colors.bg) {
            Brush.verticalGradient(
                colors = listOf(
                    AlpineBlueAccent.copy(alpha = if (colors.isDark) 0.14f else 0.06f),
                    colors.bg.copy(alpha = 0.0f)
                )
            )
        }

        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .ambientAlpineBackdrop(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = Color.Transparent
        ) { innerPadding ->
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                // Subtle Alpine Blue atmospheric radial glow at the top
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .background(topGlowBrush)
                )

                LazyColumn(
                    state = homeListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding()),
                    contentPadding = PaddingValues(bottom = 108.dp)
                ) {
                    // ==========================================
                    // 1. TOP BAR & SEARCH BAR
                    // ==========================================
                    item(key = "home_top_header", contentType = "top_header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 20.dp)
                                .padding(top = 14.dp, bottom = 20.dp)
                        ) {
                        // Top Bar: Avatar + mini GoSummit badge, "Halo, Name!" + verified checkmark, Notification bell
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                // Avatar with mini GoSummit badge at bottom-right
                                Box(modifier = Modifier.size(48.dp)) {
                                    Surface(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .graphicsLayer {
                                                alpha = heroCoordinator?.destinationRevealFraction(0.24f, 0.78f) ?: 1f
                                            },
                                        shape = CircleShape,
                                        color = colors.surfaceElevated,
                                        border = BorderStroke(1.5.dp, AlpineBlueLight.copy(alpha = 0.65f))
                                    ) {
                                        if (!userPhotoUrl.isNullOrBlank()) {
                                            AsyncImage(
                                                model = userPhotoUrl,
                                                contentDescription = "Avatar Pengguna",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.linearGradient(
                                                            colors = listOf(AlpineBlueAccent, Color(0xFF1D4ED8))
                                                        )
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = userName.firstOrNull()?.uppercase() ?: "P",
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 18.sp,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }

                                    // Mini GoSummit logo badge (unified faceted mark)
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(20.dp)
                                            .onGloballyPositioned { coords ->
                                                if (coords.isAttached) {
                                                    heroCoordinator?.homeBadgeBounds = coords.boundsInRoot()
                                                }
                                            }
                                            .graphicsLayer {
                                                alpha = if (heroCoordinator?.shouldHideDestinationHeroLogo == true) 0f else 1f
                                            }
                                            .clip(CircleShape)
                                            .background(colors.bg)
                                            .padding(2.dp)
                                            .clip(CircleShape)
                                            .background(AlpineBlueAccent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        GoSummitBrandMark(
                                            modifier = Modifier.size(15.dp),
                                            onDarkSurface = true,
                                            monochromeOnAccent = true
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                // Clean single greeting line + Blue verified icon (no redundant subtitle)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .weight(1f)
                                        .graphicsLayer {
                                            alpha = heroCoordinator?.destinationRevealFraction(0.24f, 0.78f) ?: 1f
                                        }
                                ) {
                                    Text(
                                        text = "Halo, $userName!",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    // Verified badge with crisp white checkmark cutout
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(19.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .background(Color.White, CircleShape)
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = "Akun Terverifikasi",
                                            tint = AlpineBlueAccent,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            // Notification Bell + Red Unread Badge + Anchored Popover
                            val bellInteraction = remember { MutableInteractionSource() }
                            val bellBgColor by animateColorAsState(
                                targetValue = if (showNotificationPopup) colors.infoBg else colors.surface,
                                animationSpec = tween(durationMillis = 180),
                                label = "home_bell_bg"
                            )
                            val bellBorderColor by animateColorAsState(
                                targetValue = if (showNotificationPopup) colors.skyAccent.copy(alpha = 0.72f) else colors.border,
                                animationSpec = tween(durationMillis = 180),
                                label = "home_bell_border"
                            )
                            val bellIconTint by animateColorAsState(
                                targetValue = if (showNotificationPopup) colors.skyAccent else colors.textPrimary,
                                animationSpec = tween(durationMillis = 180),
                                label = "home_bell_icon_tint"
                            )

                            Box(
                                contentAlignment = Alignment.TopEnd,
                                modifier = Modifier.graphicsLayer {
                                    alpha = heroCoordinator?.destinationRevealFraction(0.24f, 0.78f) ?: 1f
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .pressScale(interactionSource = bellInteraction, pressedScale = 0.92f)
                                        .liquidGlass(
                                            shape = CircleShape,
                                            tier = LiquidGlassTier.Pill,
                                            tintOverride = if (showNotificationPopup) bellBgColor else null,
                                            borderOverride = if (showNotificationPopup) bellBorderColor else null
                                        )
                                        .clickable(
                                            interactionSource = bellInteraction,
                                            indication = LocalIndication.current
                                        ) {
                                            showNotificationPopup = !showNotificationPopup
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = "Notifikasi",
                                        tint = bellIconTint,
                                        modifier = Modifier
                                            .size(21.dp)
                                            .graphicsLayer {
                                                rotationZ = bellRingAngle.value
                                            }
                                    )
                                }

                                androidx.compose.animation.AnimatedVisibility(
                                    visible = uiState.unreadCount > 0,
                                    enter = scaleIn(
                                        animationSpec = spring(
                                            dampingRatio = 0.55f,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    ) + fadeIn(animationSpec = tween(150)),
                                    exit = scaleOut(animationSpec = tween(130)) +
                                        fadeOut(animationSpec = tween(120)),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 2.dp, y = (-2).dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(19.dp)
                                            .clip(CircleShape)
                                            .background(colors.bg)
                                            .padding(1.5.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEF4444)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AnimatedCounterText(
                                            count = uiState.unreadCount,
                                            formatter = ::formatNotificationBadgeCount,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            color = Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 10.sp,
                                            label = "home_bell_badge_count"
                                        )
                                    }
                                }

                                if (shouldRenderNotificationPopup) {
                                    val density = LocalDensity.current
                                    Popup(
                                        alignment = Alignment.TopEnd,
                                        offset = IntOffset(x = 0, y = with(density) { 52.dp.roundToPx() }),
                                        onDismissRequest = { showNotificationPopup = false },
                                        properties = PopupProperties(
                                            focusable = true,
                                            dismissOnClickOutside = true,
                                            dismissOnBackPress = true
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(start = 12.dp, top = 2.dp, end = 2.dp, bottom = 16.dp)
                                        ) {
                                            androidx.compose.animation.AnimatedVisibility(
                                                visibleState = notificationPopupTransition,
                                                enter = scaleIn(
                                                    initialScale = 0.88f,
                                                    transformOrigin = TransformOrigin(0.92f, 0f),
                                                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                                                ) + slideInVertically(
                                                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                                                    initialOffsetY = { -it / 10 }
                                                ) + fadeIn(animationSpec = tween(durationMillis = 180)),
                                                exit = scaleOut(
                                                    targetScale = 0.90f,
                                                    transformOrigin = TransformOrigin(0.92f, 0f),
                                                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                                                ) + fadeOut(animationSpec = tween(durationMillis = 140))
                                            ) {
                                                Card(
                                                    modifier = Modifier
                                                        .width(320.dp)
                                                        .liquidGlass(
                                                            shape = RoundedCornerShape(22.dp),
                                                            tier = LiquidGlassTier.Overlay
                                                        ),
                                                    shape = RoundedCornerShape(22.dp),
                                                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(16.dp)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Column {
                                                                Text(
                                                                    text = "Notifikasi",
                                                                    fontFamily = PlusJakartaSansFontFamily,
                                                                    fontSize = 15.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = colors.textPrimary
                                                                )
                                                                Spacer(modifier = Modifier.height(2.dp))
                                                                AnimatedContent(
                                                                    targetState = uiState.unreadCount > 0,
                                                                    transitionSpec = {
                                                                        fadeIn(tween(170)) togetherWith fadeOut(tween(130))
                                                                    },
                                                                    label = "notif_unread_status_label"
                                                                ) { hasUnread ->
                                                                    if (hasUnread) {
                                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                                            AnimatedCounterText(
                                                                                count = uiState.unreadCount,
                                                                                fontFamily = PlusJakartaSansFontFamily,
                                                                                fontSize = 11.5.sp,
                                                                                fontWeight = FontWeight.SemiBold,
                                                                                color = colors.skyAccent,
                                                                                label = "notif_popup_unread_count"
                                                                            )
                                                                            Text(
                                                                                text = " belum dibaca",
                                                                                fontFamily = PlusJakartaSansFontFamily,
                                                                                fontSize = 11.5.sp,
                                                                                color = colors.textSecondary
                                                                            )
                                                                        }
                                                                    } else {
                                                                        Text(
                                                                            text = "Semua pesan telah dibaca",
                                                                            fontFamily = PlusJakartaSansFontFamily,
                                                                            fontSize = 11.5.sp,
                                                                            color = colors.textSecondary
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                            AnimatedVisibility(
                                                                visible = uiState.unreadCount > 0,
                                                                enter = fadeIn(tween(160)) + scaleIn(initialScale = 0.85f),
                                                                exit = fadeOut(tween(130)) + scaleOut(targetScale = 0.85f)
                                                            ) {
                                                                Text(
                                                                    text = "Tandai dibaca",
                                                                    fontFamily = PlusJakartaSansFontFamily,
                                                                    fontSize = 11.sp,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    color = colors.skyAccent,
                                                                    modifier = Modifier
                                                                        .clip(RoundedCornerShape(6.dp))
                                                                        .clickable { viewModel.markAllNotificationsAsRead() }
                                                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                                                )
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(12.dp))
                                                        HorizontalDivider(color = colors.border)
                                                        Spacer(modifier = Modifier.height(10.dp))

                                                        Text(
                                                            text = "Terbaru",
                                                            fontFamily = PlusJakartaSansFontFamily,
                                                            color = colors.textSecondary,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        Spacer(modifier = Modifier.height(8.dp))

                                                        AnimatedContent(
                                                            targetState = uiState.notifications.isEmpty(),
                                                            transitionSpec = {
                                                                fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                                                            },
                                                            label = "notif_popup_body_state"
                                                        ) { isEmpty ->
                                                            if (isEmpty) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .padding(vertical = 20.dp),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                        Icon(
                                                                            imageVector = Icons.Outlined.Notifications,
                                                                            contentDescription = null,
                                                                            tint = colors.textMuted,
                                                                            modifier = Modifier.size(32.dp)
                                                                        )
                                                                        Spacer(modifier = Modifier.height(6.dp))
                                                                        Text(
                                                                            text = "Belum ada notifikasi baru",
                                                                            fontFamily = PlusJakartaSansFontFamily,
                                                                            color = colors.textSecondary,
                                                                            fontSize = 12.sp
                                                                        )
                                                                    }
                                                                }
                                                            } else {
                                                                LazyColumn(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .heightIn(max = 340.dp),
                                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                                ) {
                                                                    itemsIndexed(
                                                                        items = uiState.notifications,
                                                                        key = { _, notif -> notif.id },
                                                                        contentType = { _, _ -> "notif_popup_item" }
                                                                    ) { index, notif ->
                                                                        val isUnread = notif.isUnreadBy(uiState.userId ?: "") &&
                                                                            !NotificationRepository.localReadNotifIds.contains(notif.id)
                                                                        val (icon, iconTint, iconBg) = when (notif.type) {
                                                                            "ticket" -> Triple(Icons.Default.ConfirmationNumber, colors.emerald, colors.emeraldBg)
                                                                            "weather" -> Triple(
                                                                                Icons.Default.WbSunny,
                                                                                if (colors.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
                                                                                colors.infoBg
                                                                            )
                                                                            "mountain" -> Triple(Icons.Default.Explore, colors.skyAccent, colors.infoBg)
                                                                            "promo" -> Triple(
                                                                                Icons.Default.LocalOffer,
                                                                                if (colors.isDark) Color(0xFFF59E0B) else Color(0xFFD97706),
                                                                                colors.warningBg
                                                                            )
                                                                            else -> Triple(
                                                                                Icons.Default.Campaign,
                                                                                colors.purpleText,
                                                                                colors.purpleBg
                                                                            )
                                                                        }

                                                                        Column(
                                                                            modifier = Modifier
                                                                                .fillMaxWidth()
                                                                                .animateItem(
                                                                                    fadeInSpec = tween(durationMillis = 180),
                                                                                    placementSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                                                                    fadeOutSpec = tween(durationMillis = 160)
                                                                                )
                                                                        ) {
                                                                            NotificationPopupItem(
                                                                                colors = colors,
                                                                                icon = icon,
                                                                                iconTint = iconTint,
                                                                                iconBg = iconBg,
                                                                                boldTitle = notif.title,
                                                                                normalText = notif.message,
                                                                                timeText = formatRelativeTimeId(notif.createdAt),
                                                                                isUnread = isUnread,
                                                                                onClick = {
                                                                                    viewModel.markNotificationAsRead(notif.id)
                                                                                    when (notif.type) {
                                                                                        "ticket" -> {
                                                                                            showNotificationPopup = false
                                                                                            val ticketId = notif.referenceId.ifBlank { uiState.activeBooking?.id.orEmpty() }
                                                                                            if (ticketId.isNotBlank()) onNavigateToTicketDetail(ticketId)
                                                                                        }
                                                                                        "mountain" -> {
                                                                                            showNotificationPopup = false
                                                                                            onNavigateToExplore()
                                                                                        }
                                                                                        "weather" -> {
                                                                                            showNotificationPopup = false
                                                                                            onNavigateToWeather()
                                                                                        }
                                                                                        "earthquake" -> {
                                                                                            showNotificationPopup = false
                                                                                            onNavigateToEarthquake()
                                                                                        }
                                                                                    }
                                                                                },
                                                                                onDeleteClick = {
                                                                                    viewModel.deleteNotification(notif.id)
                                                                                }
                                                                            )

                                                                            if (index < uiState.notifications.lastIndex) {
                                                                                HorizontalDivider(
                                                                                    modifier = Modifier.padding(top = 4.dp),
                                                                                    color = colors.border.copy(alpha = 0.7f)
                                                                                )
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Interactive Search Bar with focus glow, clear transition & filter button
                        val homeFilterInteraction = remember { MutableInteractionSource() }
                        InteractiveSearchBar(
                            query = uiState.searchQuery,
                            onQueryChange = viewModel::onSearchQueryChanged,
                            placeholder = "Cari gunung, jalur, atau provinsi...",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .graphicsLayer {
                                    alpha = heroCoordinator?.destinationRevealFraction(0.24f, 0.78f) ?: 1f
                                },
                            shape = RoundedCornerShape(24.dp),
                            contentPadding = PaddingValues(start = 16.dp, end = 7.dp),
                            textFontFamily = PlusJakartaSansFontFamily,
                            textSize = 13.5.sp,
                            unfocusedIconTint = colors.textSecondary,
                            trailingEmptyContent = {
                                Surface(
                                    shape = CircleShape,
                                    color = AlpineBlueAccent,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .pressScale(
                                            interactionSource = homeFilterInteraction,
                                            pressedScale = 0.92f
                                        )
                                        .clip(CircleShape)
                                        .clickable(
                                            interactionSource = homeFilterInteraction,
                                            indication = LocalIndication.current
                                        ) { onNavigateToExplore() }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Tune,
                                            contentDescription = "Filter Lengkap",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        )
                        }
                    }

                    // ==========================================
                    // CONDITIONAL VIEW: SEARCH RESULTS OR FEED
                    // ==========================================
                    if (uiState.searchQuery.isNotBlank()) {
                        item(key = "search_header", contentType = "search_header") {
                            HomeSearchResultsHeader(
                                colors = colors,
                                count = uiState.searchResults.size
                            )
                        }
                        if (uiState.isSearching) {
                            item(key = "search_loading", contentType = "search_loading") {
                                HomeSearchShimmerList()
                            }
                        } else if (uiState.searchResults.isEmpty()) {
                            item(key = "search_empty", contentType = "search_empty") {
                                HomeSearchEmptyCard(
                                    colors = colors,
                                    searchQuery = uiState.searchQuery,
                                    modifier = Modifier
                                        .animateItem(
                                            fadeInSpec = tween(durationMillis = 200),
                                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                            fadeOutSpec = tween(durationMillis = 150)
                                        )
                                        .padding(horizontal = 20.dp)
                                )
                            }
                        } else {
                            items(
                                items = uiState.searchResults,
                                key = { "search_${it.id}" },
                                contentType = { "search_mountain_card" }
                            ) { mountain ->
                                AlpineMountainSearchCard(
                                    colors = colors,
                                    mountain = mountain,
                                    price = uiState.getPriceForMountain(mountain),
                                    rating = uiState.getRatingForMountain(mountain),
                                    reviewCount = uiState.getReviewCountForMountain(mountain),
                                    remainingQuota = uiState.getQuotaForMountain(mountain),
                                    heroTag = "home_search_${mountain.id}",
                                    isSharedElementEnabled = isSharedHeroSourceActive && uiState.searchQuery.isNotBlank(),
                                    onClick = { onNavigateToMountainDetail(mountain.id) },
                                    modifier = Modifier
                                        .animateItem(
                                            fadeInSpec = tween(durationMillis = 200),
                                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                            fadeOutSpec = tween(durationMillis = 150)
                                        )
                                        .padding(horizontal = 20.dp)
                                        .padding(bottom = 12.dp)
                                )
                            }
                        }
                    } else {
                        // ========================================================
                        // 2. KARTU E-TIKET AKTIF (EXPANDABLE & COLLAPSIBLE ACCORDION)
                        // ========================================================
                        val activeBooking = uiState.activeBooking
                        val confirmedId = uiState.latestConfirmedBookingId
                        if (uiState.hasConfirmedBooking && (activeBooking != null || confirmedId != null)) {
                            item(key = "active_ticket", contentType = "active_ticket") {
                                val matchedMountain = activeBooking?.let { uiState.findMountainForBooking(it) }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heroSectionReveal(heroCoordinator, 0.28f, 0.84f)
                                ) {
                                    ActiveTicketAccordionCard(
                                        colors = colors,
                                        booking = activeBooking,
                                        fallbackId = confirmedId,
                                        matchedMountain = matchedMountain,
                                        fallbackHikerName = userName,
                                        isExpanded = isTicketExpanded,
                                        isAnimating = isTabActive,
                                        onToggleExpand = { isTicketExpanded = !isTicketExpanded },
                                        onOpenTicketClick = { targetId ->
                                            if (activeBooking?.bookingStatus == "pending_payment") {
                                                onNavigateToTickets()
                                            } else {
                                                onNavigateToTicketDetail(targetId)
                                            }
                                        },
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                        }

                        // ==========================================
                        // 3. HERO BANNER PROMOSI
                        // ==========================================
                        item(key = "hero_promo_banner", contentType = "promo_banner") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heroSectionReveal(heroCoordinator, 0.42f, 0.90f)
                                    .padding(horizontal = 20.dp)
                                    .padding(bottom = 22.dp)
                            ) {
                                HeroPromoBanner(
                                    colors = colors,
                                    onExploreClick = onNavigateToExplore
                                )
                            }
                        }

                        // ==========================================
                        // 4. FITUR & UTILITAS PENDAKI (KUSTOM + LIHAT SEMUA)
                        // ==========================================
                        item(key = "quick_utility_menu", contentType = "utility_menu") {
                            val pinnedItems = remember(pinnedUtilities, colors.isDark) {
                                pinnedUtilities.map { findUtilityFeature(it, colors) }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heroSectionReveal(heroCoordinator, 0.42f, 0.90f)
                                    .padding(horizontal = 20.dp)
                                    .padding(bottom = 26.dp)
                            ) {
                                Text(
                                    text = "Fitur & Utilitas Pendaki",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = colors.textPrimary
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    pinnedItems.forEach { feature ->
                                        QuickUtilityMenu(
                                            colors = colors,
                                            iconVector = feature.icon,
                                            accentColor = feature.accentColor,
                                            label = feature.label,
                                            onClick = { openUtilityFeature(feature.id) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    QuickUtilityMenu(
                                        colors = colors,
                                        iconVector = Icons.Default.GridView,
                                        accentColor = if (colors.isDark) Color(0xFF818CF8) else Color(0xFF6366F1),
                                        label = "Lihat Semua",
                                        onClick = { showAllUtilitiesSheet = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // ==========================================
                        // 5A. REKOMENDASI PILIHAN (HORIZONTAL CAROUSEL)
                        // ==========================================
                        item(key = "recommended_section", contentType = "recommended_section") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heroFadeReveal(heroCoordinator, 0.55f, 1.0f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "REKOMENDASI PILIHAN",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            letterSpacing = 0.5.sp,
                                            color = colors.textPrimary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Jalur terbaik dengan kuota tiket tersedia",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textSecondary
                                        )
                                    }
                                    Text(
                                        text = "Lihat Semua",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = colors.skyAccent,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onNavigateToExplore() }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                val recRes = uiState.recommendedMountains
                                val recStateKey = when (recRes) {
                                    is Resource.Loading -> "loading"
                                    is Resource.Success -> "success"
                                    is Resource.Error -> "error"
                                    else -> "idle"
                                }

                                AnimatedContent(
                                    targetState = recStateKey,
                                    transitionSpec = {
                                        fadeIn(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) togetherWith
                                            fadeOut(animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing))
                                    },
                                    label = "home_recommended_state"
                                ) { stateKey ->
                                    when (stateKey) {
                                        "loading" -> {
                                            HomeRecommendedShimmerRow()
                                        }
                                        "success" -> {
                                            val recommendedList = (recRes as? Resource.Success<List<Mountain>>)?.data.orEmpty()
                                            LazyRow(
                                                state = recommendedRowState,
                                                contentPadding = PaddingValues(horizontal = 20.dp),
                                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                                            ) {
                                                items(
                                                    items = recommendedList,
                                                    key = { it.id },
                                                    contentType = { "recommended_mountain_card" }
                                                ) { mountain ->
                                                    MountainCompactCard(
                                                        mountain = mountain,
                                                        price = uiState.getPriceForMountain(mountain),
                                                        remainingQuota = uiState.getQuotaForMountain(mountain),
                                                        heroTag = "home_rec_${mountain.id}",
                                                        isSharedElementEnabled = isSharedHeroSourceActive && uiState.searchQuery.isBlank(),
                                                        modifier = Modifier.animateItem(
                                                            fadeInSpec = tween(durationMillis = 200),
                                                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                                            fadeOutSpec = tween(durationMillis = 150)
                                                        ),
                                                        onClick = { onNavigateToMountainDetail(mountain.id) }
                                                    )
                                                }
                                            }
                                        }
                                        "error" -> {
                                            val errorMsg = (recRes as? Resource.Error)?.message ?: "Gagal memuat gunung."
                                            ErrorStateView(
                                                message = errorMsg,
                                                onRetryClick = { viewModel.loadData() },
                                                modifier = Modifier.height(200.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(28.dp))
                            }
                        }

                        // ==========================================
                        // 5B. CERITA & ULASAN KOMUNITAS (HORIZONTAL CAROUSEL)
                        // ==========================================
                        item(key = "community_reviews_section", contentType = "community_reviews_section") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heroFadeReveal(heroCoordinator, 0.55f, 1.0f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp)
                                ) {
                                    Text(
                                        text = "CERITA & ULASAN KOMUNITAS",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        letterSpacing = 0.5.sp,
                                        color = colors.textPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Pengalaman nyata dari pendaki resmi GoSummit",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        color = colors.textSecondary
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                if (uiState.pinnedReviews.isNotEmpty()) {
                                    val singleReview = uiState.pinnedReviews.size == 1
                                    LazyRow(
                                        state = reviewsRowState,
                                        contentPadding = PaddingValues(horizontal = 20.dp),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        items(
                                            items = uiState.pinnedReviews,
                                            key = { it.id },
                                            contentType = { "community_review_card" }
                                        ) { review ->
                                            CommunityReviewCard(
                                                colors = colors,
                                                review = review,
                                                modifier = if (singleReview) {
                                                    Modifier.fillParentMaxWidth()
                                                } else {
                                                    Modifier.width(296.dp)
                                                }
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                }
                            }
                        }

                        // CTA ajakan kontribusi ulasan pasca-pendakian
                        item(key = "review_cta_card", contentType = "info_card") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heroFadeReveal(heroCoordinator, 0.55f, 1.0f)
                                    .padding(horizontal = 20.dp)
                                    .padding(bottom = 18.dp)
                            ) {
                                val reviewCtaInteraction = remember { MutableInteractionSource() }
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .pressScale(interactionSource = reviewCtaInteraction)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(
                                            interactionSource = reviewCtaInteraction,
                                            indication = LocalIndication.current
                                        ) { showReviewInfoDialog = true },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = colors.surface
                                    ),
                                    border = BorderStroke(1.dp, colors.infoBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = colors.infoBg,
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.RateReview,
                                                    contentDescription = null,
                                                    tint = colors.skyAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Selesai mendaki gunung?",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                color = colors.textPrimary
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Bagikan ulasanmu di riwayat tiket untuk kesempatan disematkan langsung oleh Admin di Beranda!",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                color = colors.textSecondary,
                                                fontSize = 11.5.sp,
                                                lineHeight = 16.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // ==========================================
                        // 6. PANDUAN & ETIKA PENDAKI (LEAVE NO TRACE)
                        // ==========================================
                        item(key = "leave_no_trace_card", contentType = "info_card") {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heroFadeReveal(heroCoordinator, 0.55f, 1.0f)
                                    .padding(horizontal = 20.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = colors.surface),
                                border = BorderStroke(1.dp, colors.border)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.emeraldBg,
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Spa,
                                                contentDescription = null,
                                                tint = colors.emerald,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "Panduan & Etika Pendaki (Leave No Trace)",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = colors.textPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Persiapkan fisik & logistik standar, pantau kuota resmi, serta bawa turun sampahmu untuk menjaga kelestarian alam nusantara.",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textSecondary,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        GoSummitModalVisibility(showReviewInfoDialog) {
            GoSummitConfirmationDialog(
                onDismissRequest = { showReviewInfoDialog = false },
                containerColor = colors.surface,
                titleContentColor = colors.textPrimary,
                textContentColor = colors.textSecondary,
                icon = {
                    GoSummitDialogIconBadge(
                        imageVector = Icons.Default.Star,
                        tint = if (colors.isDark) Color(0xFFF59E0B) else Color(0xFFD97706),
                        containerColor = colors.warningBg,
                        borderColor = colors.warningBorder,
                        size = 54.dp,
                        iconSize = 28.dp,
                        shape = CircleShape
                    )
                },
                title = {
                    Text(
                        text = "Ulasan Pendaki Resmi",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Text(
                        text = "Setelah tanggal pendakian selesai, tombol 'Tulis Ulasan' akan otomatis aktif di halaman Tiket Saya. Ulasan terbaik akan dikurasi dan disematkan oleh Admin GoSummit di halaman utama aplikasi.",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.5.sp,
                        textAlign = TextAlign.Center,
                        color = colors.textSecondary
                    )
                },
                confirmButton = {
                    GoSummitConfirmButton(
                        onClick = { showReviewInfoDialog = false }) {
                        Text(
                            text = "Siap!",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }

        if (showAllUtilitiesSheet) {
            AllUtilitiesBottomSheet(
                colors = colors,
                pinnedFeatureIds = pinnedUtilities,
                onDismiss = { showAllUtilitiesSheet = false },
                onFeatureSelected = openUtilityFeature,
                onSavePinnedFeatures = { updated ->
                    pinnedUtilities = HomeUtilityPrefs.savePinnedUtilities(context, updated)
                    notifications.show("Susunan menu Beranda disimpan", NotificationStatus.Success)
                }
            )
        }
    }
}

@Composable
private fun BlinkingStatusDot(
    color: Color,
    isAnimating: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (!isAnimating) {
        Box(
            modifier = modifier.size(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(7.5.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
        return
    }

    val infiniteTransition = rememberInfiniteTransition(label = "simaksi_status_dot")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )
    val coreAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_alpha"
    )

    Box(
        modifier = modifier.size(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                    alpha = pulseAlpha
                }
                .clip(CircleShape)
                .background(color)
        )
        Box(
            modifier = Modifier
                .size(7.5.dp)
                .graphicsLayer { alpha = coreAlpha }
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
private fun ActiveTicketAccordionCard(
    colors: GoSummitColors,
    booking: Booking?,
    fallbackId: String?,
    matchedMountain: Mountain?,
    fallbackHikerName: String,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenTicketClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    isAnimating: Boolean = true
) {
    val rawMountainName = booking?.mountainName?.takeIf { it.isNotBlank() } ?: "Gunung Rinjani"
    val context = LocalContext.current
    val cachedOrigin = booking?.id?.let { bId ->
        com.example.gosummit.core.common.OriginPostPrefs.getOriginPost(context, "", bId)
    }
    val displayTitle = resolveMountainDisplayTitle(rawMountainName)
    val trailLabel = cachedOrigin?.name?.takeIf { it.isNotBlank() }
        ?: booking?.originPostName?.takeIf { it.isNotBlank() }
        ?: resolveActiveTrailLabel(rawMountainName, matchedMountain)
    val elevationLabel = resolveElevationLabel(rawMountainName, matchedMountain)
    val subtitleText = if (elevationLabel.isNotBlank()) "$trailLabel • $elevationLabel" else trailLabel

    val rawClimbingDate = booking?.climbingDate?.takeIf { it.isNotBlank() } ?: "14 Nov 2026"
    val displayDate = formatDisplayClimbingDate(rawClimbingDate)
    val hikerName = booking?.hikerName?.takeIf { it.isNotBlank() } ?: fallbackHikerName
    val ticketQuantity = booking?.ticketQuantity ?: 1
    val bookingCode = booking?.id?.takeLast(8)?.uppercase()
        ?: fallbackId?.takeLast(8)?.uppercase()
        ?: "CONFIRMED"
    val targetTicketId = booking?.id ?: fallbackId.orEmpty()
    val isPendingPayment = booking?.bookingStatus == "pending_payment"

    val statusAccent = if (isPendingPayment) Color(0xFFF59E0B) else colors.emerald
    val statusTextColor = if (isPendingPayment) colors.warningText else colors.emeraldText
    val stripLabel = if (isPendingPayment) "MENUNGGU PEMBAYARAN TIKET" else "SIMAKSI RESMI TERKONFIRMASI"

    val countdown = calculateHomeCountdown(rawClimbingDate)
    val countdownPillText = when {
        countdown.isPast -> "Selesai"
        countdown.days > 0 -> "H-${countdown.days} Hari"
        else -> "Hari Ini"
    }

    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "ticket_accordion_chevron"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = RoundedCornerShape(22.dp),
                tier = LiquidGlassTier.Card,
                borderOverride = statusAccent.copy(alpha = 0.38f)
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Strip (Clickable to toggle)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() }
            ) {
                Surface(
                    color = statusAccent.copy(alpha = if (colors.isDark) 0.10f else 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            BlinkingStatusDot(color = statusAccent, isAnimating = isAnimating)
                            Text(
                                text = stripLabel,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = statusTextColor,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.surfaceElevated,
                            border = BorderStroke(1.dp, colors.border)
                        ) {
                            Text(
                                text = "#$bookingCode",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }

                // Header Bar (Always visible & clickable for Expand/Collapse)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        // Mountain Squircle Icon
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.infoBg,
                            border = BorderStroke(1.dp, colors.infoBorder),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Terrain,
                                    contentDescription = null,
                                    tint = colors.skyAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayTitle,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = subtitleText,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = statusAccent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.38f))
                        ) {
                            Text(
                                text = countdownPillText,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = statusTextColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = colors.surfaceElevated,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = if (isExpanded) "Tutup Detail" else "Buka Detail",
                                    tint = colors.textSecondary,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .rotate(chevronRotation)
                                )
                            }
                        }
                    }
                }
            }

            // Expanded Body
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(animationSpec = tween(240, easing = FastOutSlowInEasing)) +
                    fadeIn(animationSpec = tween(200)),
                exit = shrinkVertically(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                    fadeOut(animationSpec = tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    HorizontalDivider(
                        color = colors.border,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // a. Bar Hitung Mundur Horizontal Ringkas
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceInset,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Hitung Mundur •\nCheck-in Posko 07:00",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = colors.textSecondary,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CompactDigitBox(
                                    colors = colors,
                                    value = String.format(Locale.US, "%02d", countdown.days),
                                    unit = "HARI"
                                )
                                Text(
                                    text = ":",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.skyAccent,
                                    modifier = Modifier.padding(horizontal = 3.dp)
                                )
                                CompactDigitBox(
                                    colors = colors,
                                    value = String.format(Locale.US, "%02d", countdown.hours),
                                    unit = "JAM"
                                )
                                Text(
                                    text = ":",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.skyAccent,
                                    modifier = Modifier.padding(horizontal = 3.dp)
                                )
                                CompactDigitBox(
                                    colors = colors,
                                    value = String.format(Locale.US, "%02d", countdown.minutes),
                                    unit = "MNT"
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // b. Grid 2 Kolom Sejajar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TicketMetaBox(
                            colors = colors,
                            icon = Icons.Default.CalendarMonth,
                            label = "JADWAL PENDAKIAN",
                            value = displayDate,
                            modifier = Modifier.weight(1f)
                        )
                        TicketMetaBox(
                            colors = colors,
                            icon = Icons.Default.Groups,
                            label = "KETUA & KUOTA",
                            value = "$hikerName ($ticketQuantity Tiket)",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // c. Tombol Utama Emerald Hijau Tegas
                    val ticketActionInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = { onOpenTicketClick(targetTicketId) },
                        interactionSource = ticketActionInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .pressScale(interactionSource = ticketActionInteraction),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPendingPayment) AlpineBlueAccent else AlpineEmeraldDark,
                            contentColor = Color.White
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isPendingPayment) AlpineBlueLight.copy(alpha = 0.5f) else AlpineEmerald.copy(alpha = 0.6f)
                        )
                    ) {
                        Icon(
                            imageVector = if (isPendingPayment) Icons.Default.ConfirmationNumber else Icons.Default.QrCode2,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPendingPayment) "Lanjutkan Pembayaran Tiket" else "Lihat E-Tiket Digital (QR Code)",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactDigitBox(colors: GoSummitColors, value: String, unit: String) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.infoBorder),
        modifier = Modifier.widthIn(min = 38.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = colors.textPrimary,
                lineHeight = 15.sp
            )
            Text(
                text = unit,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 7.5.sp,
                color = colors.skyAccent,
                letterSpacing = 0.4.sp,
                lineHeight = 9.sp
            )
        }
    }
}

@Composable
private fun TicketMetaBox(
    colors: GoSummitColors,
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceInset,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.skyAccent,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = label,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 0.4.sp,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = value,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HeroPromoBanner(
    colors: GoSummitColors,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(178.dp),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 6.dp else 3.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=1000",
                contentDescription = "GoSummit Hero",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            val bannerScrimBrush = remember {
                Brush.verticalGradient(
                    colors = listOf(
                        AlpineNavyBg.copy(alpha = 0.25f),
                        AlpineNavyBg.copy(alpha = 0.70f),
                        AlpineNavyBg.copy(alpha = 0.92f)
                    )
                )
            }
            // Rich directional Alpine dark overlay for high readability over photo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bannerScrimBrush)
            )

            // Badge "Rekomendasi Musim Ini"
            Surface(
                color = AlpineEmeraldDark,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.TopStart)
            ) {
                Text(
                    text = "Rekomendasi Musim Ini",
                    fontFamily = PlusJakartaSansFontFamily,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontSize = 10.5.sp
                )
            }

            // Title + Subtitle + White CTA Button
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Booking Tiket Resmi & Kuota Terjamin",
                    fontFamily = PlusJakartaSansFontFamily,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Pilih jalur pendakian favoritmu tanpa antre di posko.",
                    fontFamily = PlusJakartaSansFontFamily,
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
                val exploreCtaInteraction = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    modifier = Modifier
                        .pressScale(interactionSource = exploreCtaInteraction, pressedScale = 0.95f)
                        .clip(RoundedCornerShape(50))
                        .clickable(
                            interactionSource = exploreCtaInteraction,
                            indication = LocalIndication.current
                        ) { onExploreClick() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Jelajahi Sekarang",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = AlpineNavyBg
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = AlpineNavyBg,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickUtilityMenu(
    colors: GoSummitColors,
    iconVector: ImageVector,
    accentColor: Color,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val menuInteraction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .pressScale(interactionSource = menuInteraction, pressedScale = 0.94f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = menuInteraction,
                indication = LocalIndication.current
            ) { onClick() }
            .padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .liquidGlass(
                    shape = RoundedCornerShape(15.dp),
                    tier = LiquidGlassTier.Pill,
                    tintOverride = accentColor.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                    borderOverride = accentColor.copy(alpha = if (colors.isDark) 0.40f else 0.32f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = 13.5.sp,
            color = colors.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CommunityReviewCard(
    colors: GoSummitColors,
    review: CommunityReview,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.liquidGlass(
            shape = RoundedCornerShape(20.dp),
            tier = LiquidGlassTier.Card
        ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = AlpineBlueAccent,
                    modifier = Modifier.size(38.dp)
                ) {
                    if (review.userPhotoUrl.isNotBlank()) {
                        AsyncImage(
                            model = review.userPhotoUrl,
                            contentDescription = review.userName,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = review.userName.firstOrNull()?.uppercase() ?: "P",
                                fontFamily = PlusJakartaSansFontFamily,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = review.userName,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Pendakian: ${review.climbingDate}",
                        fontFamily = PlusJakartaSansFontFamily,
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 5 Star Rating Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                repeat(review.rating.coerceIn(1, 5)) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "\"${review.storyText}\"",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.5.sp,
                color = if (colors.isDark) Color(0xFFCBD5E1) else colors.textSecondary,
                fontStyle = FontStyle.Italic,
                lineHeight = 18.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            if (review.photoUrls.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(
                        items = review.photoUrls,
                        key = { index, photoUrl -> "${index}_$photoUrl" },
                        contentType = { _, _ -> "review_photo" }
                    ) { _, photoUrl ->
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Dokumentasi Pendakian",
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mountain & Trail Tag
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.infoBg,
                border = BorderStroke(1.dp, colors.infoBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Terrain,
                        contentDescription = null,
                        tint = colors.infoText,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = review.mountainName + if (review.trailName.isNotBlank()) " (${review.trailName})" else "",
                        fontFamily = PlusJakartaSansFontFamily,
                        color = colors.infoText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun Modifier.heroSectionReveal(
    heroCoordinator: HeroTransitionCoordinator?,
    startAt: Float,
    endAt: Float
): Modifier = graphicsLayer {
    if (heroCoordinator != null && heroCoordinator.phase != SplashPhase.COMPLETED) {
        val menuReveal = heroCoordinator.destinationRevealFraction(startAt, endAt)
        alpha = menuReveal
        translationY = (1f - menuReveal) * 20.dp.toPx()
    } else {
        alpha = 1f
        translationY = 0f
    }
}

private fun Modifier.heroFadeReveal(
    heroCoordinator: HeroTransitionCoordinator?,
    startAt: Float,
    endAt: Float
): Modifier = graphicsLayer {
    alpha = heroCoordinator?.destinationRevealFraction(startAt, endAt) ?: 1f
}

@Composable
private fun HomeSearchResultsHeader(
    colors: GoSummitColors,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 6.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Hasil Pencarian",
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = colors.textPrimary
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedCounterText(
                count = count,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colors.skyAccent,
                label = "home_search_result_count"
            )
            Text(
                text = " gunung ditemukan",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp,
                color = colors.textSecondary
            )
        }
    }
}

@Composable
private fun HomeSearchEmptyCard(
    colors: GoSummitColors,
    searchQuery: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(38.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Gunung Tidak Ditemukan",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tidak ada gunung yang cocok dengan \"$searchQuery\". Coba kata kunci nama gunung atau lokasi lain.",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AlpineMountainSearchCard(
    colors: GoSummitColors,
    mountain: Mountain,
    price: Double,
    rating: Double,
    reviewCount: Int,
    remainingQuota: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    heroTag: String? = null,
    isSharedElementEnabled: Boolean = true
) {
    val sharedHeroController = LocalSharedHeroController.current
    val searchCardInteraction = remember { MutableInteractionSource() }
    val heroImageUrl = mountain.images.firstOrNull()
        ?: "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=600"

    val formattedPrice = remember(price) {
        Formatters.formatCompactRupiah(price)
    }

    val formattedElevation = remember(mountain.elevationMeters) {
        "${Formatters.formatIntegerId(mountain.elevationMeters)} mdpl"
    }

    val diffLabel = mountain.difficulty.ifBlank { "Sedang" }
    val diffColor = when {
        diffLabel.equals("Mudah", ignoreCase = true) -> colors.emeraldText
        diffLabel.equals("Sedang", ignoreCase = true) -> colors.skyAccent
        else -> if (colors.isDark) Color(0xFFF59E0B) else Color(0xFFD97706)
    }

    val quotaLabel = when {
        !mountain.status.equals("active", ignoreCase = true) -> "Jalur Tutup"
        remainingQuota != null && remainingQuota > 0 -> "Sisa $remainingQuota kuota"
        remainingQuota != null && remainingQuota <= 0 -> "Kuota Penuh"
        else -> "Kuota Tersedia"
    }

    val quotaColor = when {
        !mountain.status.equals("active", ignoreCase = true) -> colors.dangerText
        remainingQuota != null && remainingQuota <= 0 -> colors.warningText
        else -> colors.emeraldText
    }

    val isHeroCardActive = isSharedElementEnabled &&
        !heroTag.isNullOrBlank() &&
        sharedHeroController?.activeHero?.heroKey == heroTag
    val heroModel = rememberHeroImageRequest(
        imageUrl = heroImageUrl,
        isHeroActive = isHeroCardActive
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(
                interactionSource = searchCardInteraction,
                enabled = heroTag.isNullOrBlank() || !isSharedElementEnabled
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = searchCardInteraction,
                indication = LocalIndication.current
            ) {
                if (!heroTag.isNullOrBlank()) {
                    sharedHeroController?.selectHero(
                        heroKey = heroTag,
                        mountain = mountain,
                        imageUrl = heroImageUrl,
                        sourceCornerRadius = 14.dp
                    )
                }
                onClick()
            },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceInset)
            ) {
                AsyncImage(
                    model = heroModel,
                    contentDescription = mountain.name,
                    onSuccess = { state ->
                        sharedHeroController?.recordImageCacheKey(heroImageUrl, state.result.memoryCacheKey)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .mountainHeroSharedElement(
                            heroKey = heroTag,
                            cornerRadius = 14.dp,
                            enabled = isSharedElementEnabled
                        ),
                    contentScale = ContentScale.Crop
                )
                val hasReviews = reviewCount > 0 || rating > 0.0
                Surface(
                    color = AlpineNavyBg.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (hasReviews) Color(0xFFF59E0B) else Color(0xFF94A3B8),
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = if (hasReviews) String.format(Locale.US, "%.1f", rating) else "0",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 9.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = diffColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = diffLabel,
                            fontFamily = PlusJakartaSansFontFamily,
                            color = diffColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            fontSize = 10.sp
                        )
                    }

                    Text(
                        text = formattedPrice,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = mountain.name,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = colors.skyAccent,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = mountain.location.ifBlank { mountain.province },
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.5.sp,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formattedElevation,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = colors.skyAccent
                    )
                    Text(
                        text = quotaLabel,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = quotaColor
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = CircleShape,
                color = colors.surfaceElevated,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Detail",
                        tint = colors.skyAccent,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

private fun formatRelativeTimeId(millis: Long): String {
    val diff = System.currentTimeMillis() - millis
    if (diff < 60_000) return "Baru saja"
    val minutes = diff / (60 * 1000)
    if (minutes < 60) return "$minutes menit lalu"
    val hours = diff / (60 * 60 * 1000)
    if (hours < 24) return "$hours jam lalu"
    val days = diff / (24 * 60 * 60 * 1000)
    if (days < 7) return "$days hari lalu"
    return Formatters.formatShortDateId(millis)
}

@Composable
private fun NotificationPopupItem(
    colors: GoSummitColors,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    boldTitle: String,
    normalText: String,
    timeText: String,
    isUnread: Boolean = false,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val itemBgColor by animateColorAsState(
        targetValue = if (isUnread) colors.infoBg else Color.Transparent,
        animationSpec = tween(durationMillis = 220),
        label = "notif_item_unread_bg"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(itemBgColor)
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = iconBg,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = boldTitle,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
                AnimatedVisibility(
                    visible = isUnread,
                    enter = scaleIn(animationSpec = tween(160)) + fadeIn(animationSpec = tween(160)),
                    exit = scaleOut(animationSpec = tween(140)) + fadeOut(animationSpec = tween(140))
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(Color(0xFFEF4444), CircleShape)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = normalText,
                fontFamily = PlusJakartaSansFontFamily,
                color = colors.textSecondary,
                fontSize = 11.5.sp,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(11.dp)
                )
                Text(
                    text = timeText,
                    fontFamily = PlusJakartaSansFontFamily,
                    color = colors.textMuted,
                    fontSize = 10.5.sp
                )
            }
        }
        IconButton(
            onClick = onDeleteClick,
            modifier = Modifier
                .size(24.dp)
                .padding(2.dp)
        ) {
            Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = "Hapus notifikasi",
                tint = colors.textMuted,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
