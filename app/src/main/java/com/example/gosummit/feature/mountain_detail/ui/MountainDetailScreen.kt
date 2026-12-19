package com.example.gosummit.feature.mountain_detail.ui

import com.example.gosummit.core.common.GoSummitModalItem
import com.example.gosummit.core.common.GoSummitNotificationLayer
import com.example.gosummit.core.common.GoSummitDialog
import com.example.gosummit.core.common.LocalGoSummitNotifications
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gosummit.core.common.ErrorStateView
import com.example.gosummit.core.common.MountainDetailBodyShimmer
import com.example.gosummit.core.common.MountainDetailShimmer
import com.example.gosummit.core.common.Resource
import com.example.gosummit.core.common.computeHeroParallaxOffsetPx
import com.example.gosummit.core.common.pressScale
import com.example.gosummit.core.navigation.GoSummitSharedHeroController
import com.example.gosummit.core.navigation.LocalSharedHeroController
import com.example.gosummit.core.navigation.LocalSharedTransitionScope
import com.example.gosummit.core.navigation.mountainHeroOverlayElement
import com.example.gosummit.core.navigation.mountainHeroSharedElement
import com.example.gosummit.core.navigation.rememberHeroImageRequest
import com.example.gosummit.domain.model.CommunityReview
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.STATIC_BASECAMP_CONTACTS
import com.example.gosummit.domain.model.Schedule
import com.example.gosummit.feature.mountain_detail.viewmodel.MountainDetailViewModel
import com.example.gosummit.ui.theme.*
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun MountainDetailScreen(
    mountainId: String,
    onNavigateBack: () -> Unit,
    onScheduleSelectedForBooking: (String, String) -> Unit, // (mountainId, scheduleId)
    modifier: Modifier = Modifier,
    viewModel: MountainDetailViewModel = viewModel()
) {
    val context = LocalContext.current
    val notifications = LocalGoSummitNotifications.current
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(mountainId) {
        viewModel.loadMountainDetail(mountainId)
    }

    val uiState by viewModel.uiState.collectAsState()

    // Auto-select first available schedule if none is selected
    LaunchedEffect(uiState.schedulesResult) {
        if (uiState.selectedSchedule == null && uiState.schedulesResult is Resource.Success) {
            val list = (uiState.schedulesResult as Resource.Success<List<Schedule>>).data
            val defaultSched = list.firstOrNull { it.isAvailable } ?: list.firstOrNull()
            if (defaultSched != null) {
                viewModel.selectSchedule(defaultSched)
            }
        }
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var isBookmarked by remember { mutableStateOf(false) }
    var lightboxImageUrl by remember { mutableStateOf<String?>(null) }
    var showReviewsBottomSheet by remember { mutableStateOf(false) }
    val colors = GoSummitThemeColors.current
    val density = LocalDensity.current
    val detailHazeState = rememberHazeState()
    val sharedHeroController = LocalSharedHeroController.current
    val heroSnapshot = sharedHeroController?.heroForMountain(mountainId)
    val res = uiState.mountainResult
    val loadedMountain = (res as? Resource.Success<Mountain>)?.data
    val displayMountain = loadedMountain ?: heroSnapshot?.mountain

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(preserveTopBaseColor = true),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (res !is Resource.Error && displayMountain != null) {
                StickyBottomBookingBar(
                    mountain = displayMountain,
                    selectedSchedule = uiState.selectedSchedule,
                    hazeState = detailHazeState,
                    onBookingClicked = {
                        val isMountainActive = displayMountain.status.equals("active", ignoreCase = true)
                        if (!isMountainActive) return@StickyBottomBookingBar

                        val sched = uiState.selectedSchedule
                        if (sched != null && sched.isAvailable && !sched.isPast()) {
                            onScheduleSelectedForBooking(displayMountain.id, sched.id)
                        } else {
                            // Switch to Calendar tab if no valid schedule selected
                            selectedTabIndex = 0
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        when {
            res is Resource.Error -> {
                ErrorStateView(
                    message = res.message,
                    onRetryClick = { viewModel.loadMountainDetail(mountainId) }
                )
            }
            displayMountain == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    MountainDetailShimmer()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(top = 8.dp, start = 16.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassTopActionButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White,
                            onClick = onNavigateBack
                        )
                    }
                }
            }
            else -> {
                val mountain = displayMountain
                val isMountainReady = loadedMountain != null
                val schedules = when (val s = uiState.schedulesResult) {
                    is Resource.Success -> s.data
                    else -> emptyList()
                }

                val imageList = if (mountain.images.isNotEmpty()) {
                    mountain.images
                } else {
                    listOf(
                        heroSnapshot?.imageUrl?.takeIf { it.isNotBlank() }
                            ?: "https://images.unsplash.com/photo-1589556264800-08ae9e129a8c?w=800"
                    )
                }

                val pagerState = rememberPagerState(pageCount = { imageList.size })
                val heroScrollState = rememberScrollState()
                val sharedTransitionScope = LocalSharedTransitionScope.current
                val heroHeightDp = 282.dp
                val heroHeightPx = remember(density) { with(density) { heroHeightDp.roundToPx() } }
                val maxHeroParallaxPx = remember(density) { with(density) { 78.dp.toPx() } }
                val heroWidthPx = remember(context) { context.resources.displayMetrics.widthPixels.coerceAtLeast(1) }
                val heroVisibleThresholdPx = remember(density) { with(density) { 260.dp.roundToPx() } }
                val isHeroVisibleOnScreen = heroScrollState.value < heroVisibleThresholdPx
                val isHeroActiveForScreen = heroSnapshot != null &&
                    pagerState.currentPage == 0 &&
                    isHeroVisibleOnScreen
                val heroScrollOffsetProvider = remember(heroScrollState) {
                    { heroScrollState.value }
                }
                val isSharedTransitionActiveProvider = remember(sharedTransitionScope) {
                    { sharedTransitionScope?.isTransitionActive == true }
                }

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .hazeSource(state = detailHazeState)
                            .verticalScroll(heroScrollState)
                    ) {
                        // -------------------------------------------------------------------------
                        // 1. HALF-SCREEN BOXLESS HERO (~405dp total upper section)
                        // -------------------------------------------------------------------------
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(heroHeightDp)
                                .graphicsLayer {
                                    clip = !isSharedTransitionActiveProvider() && heroScrollOffsetProvider() > 0
                                }
                                .background(AlpineNavyBg)
                        ) {
                            if (imageList.size <= 1) {
                                val imageUrl = imageList.first()
                                DetailHeroPhotoItem(
                                    imageUrl = imageUrl,
                                    contentDescription = "${mountain.name} Foto 1",
                                    heroKey = heroSnapshot?.heroKey,
                                    isFirstPageWithHeroSnapshot = heroSnapshot != null,
                                    isSharedElementEnabled = heroSnapshot != null &&
                                        pagerState.currentPage == 0 &&
                                        isHeroVisibleOnScreen,
                                    heroWidthPx = heroWidthPx,
                                    heroHeightPx = heroHeightPx,
                                    sharedHeroController = sharedHeroController,
                                    scrollOffsetPxProvider = heroScrollOffsetProvider,
                                    maxParallaxPx = maxHeroParallaxPx,
                                    isHeroTransitionActiveProvider = isSharedTransitionActiveProvider,
                                    onPhotoClick = { lightboxImageUrl = imageUrl }
                                )
                            } else {
                                HorizontalPager(
                                    state = pagerState,
                                    modifier = Modifier.fillMaxSize()
                                ) { page ->
                                    val imageUrl = imageList[page]
                                    DetailHeroPhotoItem(
                                        imageUrl = imageUrl,
                                        contentDescription = "${mountain.name} Foto ${page + 1}",
                                        heroKey = heroSnapshot?.heroKey,
                                        isFirstPageWithHeroSnapshot = page == 0 && heroSnapshot != null,
                                        isSharedElementEnabled = page == 0 &&
                                            heroSnapshot != null &&
                                            pagerState.currentPage == 0 &&
                                            isHeroVisibleOnScreen,
                                        heroWidthPx = heroWidthPx,
                                        heroHeightPx = heroHeightPx,
                                        sharedHeroController = sharedHeroController,
                                        scrollOffsetPxProvider = heroScrollOffsetProvider,
                                        maxParallaxPx = maxHeroParallaxPx,
                                        isHeroTransitionActiveProvider = isSharedTransitionActiveProvider,
                                        onPhotoClick = { lightboxImageUrl = imageUrl }
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .mountainHeroOverlayElement(
                                        zIndexInOverlay = 1f,
                                        enterDelayMillis = 190,
                                        enterDurationMillis = 150,
                                        exitDurationMillis = 110,
                                        enabled = isHeroActiveForScreen
                                    )
                            ) {
                                // Top subtle vignette so glassmorphism buttons & status bar icons stay clear
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .align(Alignment.TopCenter)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    AlpineNavyBg.copy(alpha = 0.58f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )

                                // Bottom gradient transition: dark-to-#080E1E in Dark Mode; crisp readable scrim in Light Mode
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(155.dp)
                                        .align(Alignment.BottomCenter)
                                        .background(
                                            Brush.verticalGradient(
                                                colorStops = if (colors.isDark) {
                                                    arrayOf(
                                                        0.0f to Color.Transparent,
                                                        0.42f to AlpineNavyBg.copy(alpha = 0.52f),
                                                        0.78f to AlpineNavyBg.copy(alpha = 0.90f),
                                                        1.0f to AlpineNavyBg
                                                    )
                                                } else {
                                                    arrayOf(
                                                        0.0f to Color.Transparent,
                                                        0.45f to Color(0xFF080E1E).copy(alpha = 0.52f),
                                                        0.85f to Color(0xFF080E1E).copy(alpha = 0.86f),
                                                        1.0f to Color(0xFF080E1E).copy(alpha = 0.92f)
                                                    )
                                                }
                                            )
                                        )
                                )

                                // Slider Navigation Dots above title (only when multiple images)
                                if (imageList.size > 1) {
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 86.dp),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        imageList.indices.forEach { index ->
                                            val isCurrent = pagerState.currentPage == index
                                            val dotWidth by animateDpAsState(
                                                targetValue = if (isCurrent) 18.dp else 5.dp,
                                                animationSpec = spring(
                                                    dampingRatio = 0.72f,
                                                    stiffness = Spring.StiffnessMedium
                                                ),
                                                label = "hero_pager_dot_width_$index"
                                            )
                                            val dotColor by animateColorAsState(
                                                targetValue = if (isCurrent) AlpineSkyAccent else Color.White.copy(alpha = 0.55f),
                                                animationSpec = tween(durationMillis = 200),
                                                label = "hero_pager_dot_color_$index"
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .height(5.dp)
                                                    .width(dotWidth)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(dotColor)
                                            )
                                        }
                                    }
                                }

                                // Overlay Identity Row: Name & Location (Left) + Boxless Mdpl (Right)
                                val displayLocation = remember(mountain.location, mountain.province) {
                                    resolveMountainDisplayLocation(mountain.location, mountain.province)
                                }
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 12.dp)
                                    ) {
                                        Text(
                                            text = mountain.name,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 25.sp,
                                            lineHeight = 30.sp,
                                            letterSpacing = (-0.3).sp,
                                            color = Color.White,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    val mapTarget = if (mountain.locationUrl.isNotBlank()) {
                                                        mountain.locationUrl
                                                    } else {
                                                        "https://www.google.com/maps/search/?api=1&query=" + Uri.encode("${mountain.name} ${mountain.location}")
                                                    }
                                                    try {
                                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(mapTarget)))
                                                    } catch (_: Exception) {
                                                        runCatching {
                                                            context.startActivity(
                                                                Intent(
                                                                    Intent.ACTION_VIEW,
                                                                    Uri.parse("https://maps.google.com/?q=" + Uri.encode("${mountain.name} ${mountain.location}"))
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                                .padding(vertical = 2.dp, horizontal = 2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = "Buka Peta Lokasi",
                                                tint = AlpineSkyAccent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = displayLocation,
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.5.sp,
                                                lineHeight = 18.sp,
                                                letterSpacing = 0.sp,
                                                color = Color(0xFFE2E8F0),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                                contentDescription = "Buka Google Maps",
                                                tint = AlpineSkyAccent,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }

                                    // Boxless Elevation Label on Right (no card/border/background)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Terrain,
                                            contentDescription = null,
                                            tint = AlpineSkyAccent,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = formatHeroMdpl(mountain.elevationMeters),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            lineHeight = 18.sp,
                                            letterSpacing = 0.sp,
                                            color = AlpineSkyAccent
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedContent(
                            targetState = isMountainReady,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) togetherWith
                                    fadeOut(animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing))
                            },
                            label = "mountain_detail_body_state"
                        ) { bodyReady ->
                            if (!bodyReady) {
                                MountainDetailBodyShimmer(modifier = Modifier.padding(bottom = 26.dp))
                            } else {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // Boxless Reviews Row (cleanly integrated below hero photo)
                                    val reviewSummary = remember(uiState.totalReviews, uiState.averageRating, uiState.satisfactionPercent) {
                                        buildReviewSummaryLabels(
                                            totalReviews = uiState.totalReviews,
                                            averageRating = uiState.averageRating,
                                            satisfactionPercent = uiState.satisfactionPercent
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showReviewsBottomSheet = true }
                                            .padding(horizontal = 18.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = Color(0xFFFBBF24),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = reviewSummary.ratingText,
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                lineHeight = 18.sp,
                                                letterSpacing = 0.sp,
                                                color = colors.textPrimary
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = reviewSummary.countText,
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.Normal,
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp,
                                                letterSpacing = 0.sp,
                                                color = colors.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = reviewSummary.satisfactionText,
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp,
                                                letterSpacing = 0.sp,
                                                color = colors.emeraldText
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Lihat Ulasan",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp,
                                                letterSpacing = 0.sp,
                                                color = colors.skyAccent
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Icon(
                                                imageVector = Icons.Default.ChevronRight,
                                                contentDescription = null,
                                                tint = colors.skyAccent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }

                                    // Thin divider separating reviews row from 4 boxless quick stats
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 18.dp),
                                        thickness = 1.dp,
                                        color = if (colors.isDark) Color.White.copy(alpha = 0.15f) else colors.border
                                    )

                                    // 2. 4-STATS BOXLESS STRIP (No background boxes around stat items)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        val diffColor = when {
                                            mountain.difficulty.contains("Mudah", ignoreCase = true) -> colors.emeraldText
                                            mountain.difficulty.contains("Sedang", ignoreCase = true) -> colors.warningText
                                            else -> colors.dangerText
                                        }
                                        val isMountainActive = mountain.status.equals("active", ignoreCase = true)

                                        BoxlessQuickStatItem(
                                            icon = Icons.Default.Terrain,
                                            iconTint = colors.skyAccent,
                                            label = "Ketinggian",
                                            value = formatStatMeters(mountain.elevationMeters),
                                            valueColor = colors.textPrimary,
                                            useMonoValue = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        BoxlessQuickStatItem(
                                            icon = Icons.Default.Schedule,
                                            iconTint = if (colors.isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
                                            label = "Estimasi",
                                            value = "3H 2M",
                                            valueColor = colors.textPrimary,
                                            useMonoValue = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        BoxlessQuickStatItem(
                                            icon = Icons.Default.Bolt,
                                            iconTint = diffColor,
                                            label = "Kesulitan",
                                            value = mountain.difficulty,
                                            valueColor = diffColor,
                                            useMonoValue = false,
                                            modifier = Modifier.weight(1f)
                                        )
                                        BoxlessQuickStatItem(
                                            icon = if (isMountainActive) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel,
                                            iconTint = if (isMountainActive) colors.emeraldText else colors.dangerText,
                                            label = "Status",
                                            value = if (isMountainActive) "Buka" else "Tutup",
                                            valueColor = if (isMountainActive) colors.emeraldText else colors.dangerText,
                                            useMonoValue = false,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    // -------------------------------------------------------------------------
                                    // 3. ANIMATED 3-TAB SWITCHER (Sliding Blue Pill Indicator)
                                    // -------------------------------------------------------------------------
                                    val tabs = remember { listOf("Kalender Jadwal", "Tentang", "SOP & Syarat") }
                                    AnimatedDetailTabSwitcher(
                                        tabs = tabs,
                                        selectedIndex = selectedTabIndex,
                                        onTabSelected = { selectedTabIndex = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp)
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // -------------------------------------------------------------------------
                                    // 4. ANIMATED TAB CONTENT CONTAINER (Slide-Fade Transition)
                                    // -------------------------------------------------------------------------
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp)
                                    ) {
                                        AnimatedContent(
                                            targetState = selectedTabIndex,
                                            transitionSpec = {
                                                val direction = if (targetState > initialState) 1 else -1
                                                (slideInHorizontally(animationSpec = tween(260, easing = FastOutSlowInEasing)) { w ->
                                                    direction * (w / 5)
                                                } + fadeIn(animationSpec = tween(220))) togetherWith
                                                    (slideOutHorizontally(animationSpec = tween(200, easing = FastOutSlowInEasing)) { w ->
                                                        -direction * (w / 5)
                                                    } + fadeOut(animationSpec = tween(160)))
                                            },
                                            label = "MountainDetailTabContent"
                                        ) { tabIdx ->
                                            when (tabIdx) {
                                                0 -> {
                                                    CalendarBookingTabContent(
                                                        schedules = schedules,
                                                        selectedSchedule = uiState.selectedSchedule,
                                                        mountain = mountain,
                                                        onScheduleSelected = { viewModel.selectSchedule(it) }
                                                    )
                                                }
                                                1 -> {
                                                    AboutTabContent(
                                                        mountain = mountain,
                                                        imageList = imageList,
                                                        currentPageIndex = pagerState.currentPage,
                                                        onThumbnailClicked = { index, url ->
                                                            coroutineScope.launch {
                                                                pagerState.animateScrollToPage(index)
                                                            }
                                                            lightboxImageUrl = url
                                                        },
                                                        onViewGalleryClicked = {
                                                            val safeIndex = pagerState.currentPage.coerceIn(0, imageList.lastIndex)
                                                            lightboxImageUrl = imageList[safeIndex]
                                                        }
                                                    )
                                                }
                                                else -> {
                                                    SopAndSafetyTabContent(mountain = mountain)
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(innerPadding.calculateBottomPadding() + 26.dp))
                                }
                            }
                        }
                    }

                    // -----------------------------------------------------------------------------
                    // FLOATING TOP BAR (Liquid Glass Live Blur with 8.dp Gap)
                    // -----------------------------------------------------------------------------
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .mountainHeroOverlayElement(
                                zIndexInOverlay = 2f,
                                enterDelayMillis = 180,
                                enterDurationMillis = 160,
                                exitDurationMillis = 110,
                                enabled = isHeroActiveForScreen
                            )
                            .statusBarsPadding()
                            .padding(top = 8.dp, start = 16.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassTopActionButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White,
                            hazeState = detailHazeState,
                            onClick = onNavigateBack
                        )

                        // Center photo counter pill (when > 1 photos) — avoids colliding with Bookmark/Share
                        if (imageList.size > 1) {
                            Surface(
                                modifier = Modifier.liquidGlass(
                                    shape = RoundedCornerShape(20.dp),
                                    tier = LiquidGlassTier.Pill,
                                    enableLiveBlur = true,
                                    hazeState = detailHazeState,
                                    tintOverride = Color(0xFF0F172A).copy(alpha = 0.56f),
                                    borderOverride = Color.White.copy(alpha = 0.24f),
                                    elevationOverride = 0.dp
                                ),
                                shape = RoundedCornerShape(20.dp),
                                color = Color.Transparent
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AnimatedContent(
                                        targetState = pagerState.currentPage + 1,
                                        transitionSpec = {
                                            val up = targetState >= initialState
                                            (slideInVertically(animationSpec = tween(180)) { h -> if (up) h / 2 else -h / 2 } +
                                                fadeIn(animationSpec = tween(160))) togetherWith
                                                (slideOutVertically(animationSpec = tween(140)) { h -> if (up) -h / 2 else h / 2 } +
                                                    fadeOut(animationSpec = tween(120)))
                                        },
                                        label = "hero_photo_counter_number"
                                    ) { pageNum ->
                                        Text(
                                            text = "$pageNum",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp,
                                            letterSpacing = 0.sp,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = " / ${imageList.size} Foto",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        letterSpacing = 0.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassTopActionButton(
                                icon = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Simpan",
                                tint = if (isBookmarked) StatusWarningOrange else Color.White,
                                isHighlighted = isBookmarked,
                                highlightColor = StatusWarningOrange,
                                animateIconChange = true,
                                hazeState = detailHazeState,
                                onClick = { isBookmarked = !isBookmarked }
                            )

                            GlassTopActionButton(
                                icon = Icons.Default.Share,
                                contentDescription = "Bagikan",
                                tint = Color.White,
                                hazeState = detailHazeState,
                                onClick = {
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Yuk daki ${mountain.name} (${formatHeroMdpl(mountain.elevationMeters)}) di GoSummit! https://gosummit.id/mountain/${mountain.id}"
                                        )
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Bagikan Info Gunung"))
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Lightbox Fullscreen Image Dialog
    GoSummitModalItem(lightboxImageUrl) { retainedImageUrl ->
        GoSummitDialog(
            onDismissRequest = { lightboxImageUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            edgeToEdge = true
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AsyncImage(
                    model = retainedImageUrl,
                    contentDescription = "Foto Penuh",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )

                IconButton(
                    onClick = { lightboxImageUrl = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 12.dp, end = 18.dp)
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0F172A).copy(alpha = 0.72f))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup",
                        tint = Color.White
                    )
                }
            }
        }
    }

    // Reviews Modal Bottom Sheet (Popup)
    if (showReviewsBottomSheet && uiState.mountainResult is Resource.Success) {
        val mountain = (uiState.mountainResult as Resource.Success<Mountain>).data
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { showReviewsBottomSheet = false },
            sheetState = sheetState,
            containerColor = colors.surface,
            contentColor = colors.textPrimary
        ) {
        GoSummitNotificationLayer()
            MountainReviewsBottomSheetContent(
                mountainName = mountain.name,
                averageRating = uiState.averageRating,
                totalReviews = uiState.totalReviews,
                satisfactionPercent = uiState.satisfactionPercent,
                reviews = uiState.reviews,
                onDismiss = { showReviewsBottomSheet = false }
            )
        }
    }
}

@Composable
private fun GlassTopActionButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    isHighlighted: Boolean = false,
    highlightColor: Color = StatusWarningOrange,
    animateIconChange: Boolean = false,
    hazeState: HazeState? = null
) {
    val actionInteraction = remember { MutableInteractionSource() }
    val animatedTint by animateColorAsState(
        targetValue = tint,
        animationSpec = tween(durationMillis = 200),
        label = "glass_btn_tint"
    )
    val animatedBgColor by animateColorAsState(
        targetValue = if (isHighlighted) highlightColor.copy(alpha = 0.28f) else Color(0xFF0F172A).copy(alpha = 0.54f),
        animationSpec = tween(durationMillis = 220),
        label = "glass_btn_bg"
    )
    val animatedBorderColor by animateColorAsState(
        targetValue = if (isHighlighted) highlightColor.copy(alpha = 0.68f) else Color.White.copy(alpha = 0.28f),
        animationSpec = tween(durationMillis = 220),
        label = "glass_btn_border"
    )
    val bumpScale = remember { Animatable(1f) }
    var prevHighlighted by remember { mutableStateOf(isHighlighted) }
    LaunchedEffect(isHighlighted) {
        if (isHighlighted && !prevHighlighted) {
            bumpScale.animateTo(
                targetValue = 1.24f,
                animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessHigh)
            )
            bumpScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)
            )
        }
        prevHighlighted = isHighlighted
    }

    val btnShape = RoundedCornerShape(12.dp)
    Surface(
        onClick = onClick,
        interactionSource = actionInteraction,
        modifier = Modifier
            .size(40.dp)
            .pressScale(interactionSource = actionInteraction, pressedScale = 0.92f)
            .liquidGlass(
                shape = btnShape,
                tier = LiquidGlassTier.FloatingChrome,
                enableLiveBlur = hazeState != null,
                hazeState = hazeState,
                tintOverride = animatedBgColor,
                borderOverride = animatedBorderColor,
                elevationOverride = 4.dp
            ),
        shape = btnShape,
        color = Color.Transparent
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.graphicsLayer {
                val b = bumpScale.value
                scaleX = b
                scaleY = b
            }
        ) {
            if (animateIconChange) {
                AnimatedContent(
                    targetState = icon,
                    transitionSpec = {
                        (scaleIn(
                            initialScale = 0.72f,
                            animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium)
                        ) + fadeIn(animationSpec = tween(160))) togetherWith
                            (scaleOut(targetScale = 0.72f, animationSpec = tween(110)) +
                                fadeOut(animationSpec = tween(110)))
                    },
                    label = "glass_btn_icon_swap"
                ) { targetIcon ->
                    Icon(
                        imageVector = targetIcon,
                        contentDescription = contentDescription,
                        tint = animatedTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = animatedTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun BoxlessQuickStatItem(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    valueColor: Color,
    useMonoValue: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.sp,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            fontFamily = if (useMonoValue) JetBrainsMonoFontFamily else PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            lineHeight = 17.sp,
            letterSpacing = 0.sp,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AnimatedDetailTabSwitcher(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    val switcherShape = RoundedCornerShape(16.dp)
    Surface(
        modifier = modifier.liquidGlass(shape = switcherShape, tier = LiquidGlassTier.Pill),
        shape = switcherShape,
        color = Color.Transparent
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            val tabCount = tabs.size.coerceAtLeast(1)
            val tabWidth = maxWidth / tabCount
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                label = "SlidingTabPillOffset"
            )

            // Sliding Blue Pill Indicator (#2563EB)
            Box(
                modifier = Modifier
                    .offset { IntOffset(x = indicatorOffset.roundToPx(), y = 0) }
                    .width(tabWidth)
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.primarySolid)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedIndex == index
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) Color.White else colors.textSecondary,
                        animationSpec = tween(durationMillis = 200),
                        label = "TabLabelColor"
                    )
                    val interactionSource = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) { onTabSelected(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            letterSpacing = 0.sp,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MountainReviewsBottomSheetContent(
    mountainName: String,
    averageRating: Double,
    totalReviews: Int,
    satisfactionPercent: Int,
    reviews: List<CommunityReview>,
    onDismiss: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 36.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Rating & Ulasan Pendaki",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    letterSpacing = 0.sp,
                    color = colors.textPrimary
                )
                Text(
                    text = mountainName,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    letterSpacing = 0.sp,
                    color = colors.textSecondary
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Tutup", tint = colors.textPrimary)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceInset),
            border = BorderStroke(1.dp, colors.border),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = if (averageRating > 0) String.format(Locale.US, "%.1f", averageRating) else "-",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.sp,
                            color = colors.textPrimary
                        )
                        Text(
                            text = " / 5.0",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.sp,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val roundedRating = averageRating.toInt().coerceIn(0, 5)
                        repeat(5) { index ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (index < roundedRating) StatusWarningOrange else colors.textMuted.copy(alpha = 0.4f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.emeraldBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$satisfactionPercent% Pendaki Puas",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.sp,
                            color = colors.emeraldText
                        )
                    }
                    Text(
                        text = "$totalReviews Ulasan Resmi",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        letterSpacing = 0.sp,
                        color = colors.textSecondary
                    )
                }
            }
        }

        HorizontalDivider(color = colors.border)

        if (reviews.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 36.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Terrain,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Belum Ada Ulasan",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 0.sp,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Jadilah pendaki pertama yang mendaki $mountainName dan membagikan ulasan setelah pendakian selesai!",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        letterSpacing = 0.sp,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                reviews.forEach { rev ->
                    MountainReviewItemCard(review = rev)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White)
        ) {
            Text(
                text = "Tutup",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp
            )
        }
    }
}

@Composable
private fun MountainReviewItemCard(review: CommunityReview) {
    val colors = GoSummitThemeColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceInset),
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.infoBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = review.userName.firstOrNull()?.uppercase() ?: "P",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = colors.infoText,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = review.userName,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                letterSpacing = 0.sp,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = colors.emeraldText,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Terverifikasi",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.sp,
                                    color = colors.emeraldText
                                )
                            }
                        }
                        Text(
                            text = "Jadwal: ${review.climbingDate}",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            letterSpacing = 0.sp,
                            color = colors.textSecondary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(review.rating.coerceIn(1, 5)) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = StatusWarningOrange,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Text(
                text = "\"${review.storyText}\"",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                letterSpacing = 0.sp,
                color = colors.textPrimary
            )

            if (review.photoUrls.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    items(review.photoUrls) { photoUrl ->
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Foto Ulasan",
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// TAB 0: INTERACTIVE CALENDAR BOOKING & SCHEDULE DETAILS (Tanpa Pilihan Jalur)
// -------------------------------------------------------------------------------------------------

@Composable
fun CalendarBookingTabContent(
    schedules: List<Schedule>,
    selectedSchedule: Schedule?,
    mountain: Mountain,
    onScheduleSelected: (Schedule) -> Unit
) {
    val colors = GoSummitThemeColors.current
    val initialOffset = remember(selectedSchedule, schedules) {
        val target = (selectedSchedule ?: schedules.firstOrNull())?.let { parseScheduleDate(it.startDate) }
        if (target != null) {
            val now = Calendar.getInstance()
            val diffYear = target.get(Calendar.YEAR) - now.get(Calendar.YEAR)
            val diffMonth = target.get(Calendar.MONTH) - now.get(Calendar.MONTH)
            (diffYear * 12) + diffMonth
        } else 0
    }

    var calendarMonthOffset by remember(initialOffset) { mutableIntStateOf(initialOffset) }

    val displayCalendar = remember(calendarMonthOffset) {
        Calendar.getInstance().apply {
            add(Calendar.MONTH, calendarMonthOffset)
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }

    val monthName = remember(displayCalendar) {
        SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("id-ID")).format(displayCalendar.time)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.forLanguageTag("id-ID")) else it.toString() }
    }

    val daysInMonth = remember(displayCalendar) {
        displayCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    val firstDayOfWeek = remember(displayCalendar) {
        displayCalendar.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sunday .. 6=Saturday
    }

    val currentYear = displayCalendar.get(Calendar.YEAR)
    val currentMonth = displayCalendar.get(Calendar.MONTH)

    val isMountainActive = mountain.status.equals("active", ignoreCase = true)
    val today = LocalDate.now()

    var selectedDayNumber by remember(displayCalendar, selectedSchedule) {
        val targetDate = selectedSchedule?.let { parseScheduleDate(it.startDate) }
        val isTargetValid = selectedSchedule != null && !selectedSchedule.isPast(today) && isMountainActive
        if (isTargetValid && targetDate != null && targetDate.get(Calendar.YEAR) == currentYear && targetDate.get(Calendar.MONTH) == currentMonth) {
            mutableIntStateOf(targetDate.get(Calendar.DAY_OF_MONTH))
        } else if (isMountainActive) {
            val firstFutureInMonth = schedules.firstOrNull { sched ->
                val cal = parseScheduleDate(sched.startDate)
                cal != null && cal.get(Calendar.YEAR) == currentYear && cal.get(Calendar.MONTH) == currentMonth && !sched.isPast(today)
            }?.let { parseScheduleDate(it.startDate) }

            if (firstFutureInMonth != null) {
                mutableIntStateOf(firstFutureInMonth.get(Calendar.DAY_OF_MONTH))
            } else {
                mutableIntStateOf(-1)
            }
        } else {
            mutableIntStateOf(-1)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!isMountainActive) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.dangerBg),
                border = BorderStroke(1.dp, colors.dangerBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.dangerText.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = null,
                            tint = colors.dangerText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Jalur Pendakian Ditutup",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = colors.dangerText,
                            fontSize = 13.5.sp,
                            letterSpacing = 0.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Jalur pendakian ${mountain.name} saat ini sedang ditutup oleh pihak pengelola. Pemesanan tiket tidak dapat dilakukan.",
                            fontFamily = PlusJakartaSansFontFamily,
                            color = colors.textSecondary,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            letterSpacing = 0.sp
                        )
                    }
                }
            }
        }

        // Interactive Departure Calendar Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(20.dp), tier = LiquidGlassTier.Card),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { calendarMonthOffset-- },
                        modifier = Modifier.size(36.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = colors.surfaceElevated,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "Bulan Lalu",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = monthName,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            letterSpacing = 0.sp
                        )
                        Text(
                            text = "Pilih tanggal keberangkatan",
                            fontFamily = PlusJakartaSansFontFamily,
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            letterSpacing = 0.sp
                        )
                    }

                    Surface(
                        onClick = { calendarMonthOffset++ },
                        modifier = Modifier.size(36.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = colors.surfaceElevated,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Bulan Berikutnya",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    val dayNames = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
                    dayNames.forEachIndexed { idx, name ->
                        Text(
                            text = name,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (idx == 0) colors.dangerText else colors.textSecondary,
                            fontSize = 11.sp,
                            letterSpacing = 0.sp,
                            modifier = Modifier.width(38.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = colors.border)
                Spacer(modifier = Modifier.height(8.dp))

                val totalCells = firstDayOfWeek + daysInMonth
                val totalRows = (totalCells + 6) / 7

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (row in 0 until totalRows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            for (col in 0 until 7) {
                                val cellIndex = (row * 7) + col
                                val dayNumber = cellIndex - firstDayOfWeek + 1

                                if (dayNumber in 1..daysInMonth) {
                                    val cellDate = runCatching { LocalDate.of(currentYear, currentMonth + 1, dayNumber) }.getOrNull()
                                    val isDatePassed = cellDate != null && cellDate.isBefore(today)

                                    val matchedSched = schedules.firstOrNull { sched ->
                                        isDateMatchingSchedule(currentYear, currentMonth, dayNumber, sched)
                                    }

                                    val isSelected = selectedDayNumber == dayNumber && selectedDayNumber > 0
                                    val hasActiveMarker = matchedSched != null && !isDatePassed && isMountainActive
                                    val dotColor = when {
                                        isSelected -> Color.White
                                        matchedSched == null -> Color.Transparent
                                        !matchedSched.isAvailable || matchedSched.availableQuota <= 0 -> colors.dangerText
                                        matchedSched.availableQuota <= 5 -> Color(0xFFFBBF24)
                                        else -> colors.emerald
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSelected -> colors.primarySolid
                                                    hasActiveMarker -> if (colors.isDark) colors.surfaceElevated.copy(alpha = 0.72f) else colors.infoBg
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .border(
                                                width = if (isSelected) 1.5.dp else if (hasActiveMarker) 1.dp else 0.dp,
                                                color = when {
                                                    isSelected -> AlpineSkyAccent
                                                    hasActiveMarker -> colors.border
                                                    else -> Color.Transparent
                                                },
                                                shape = CircleShape
                                            )
                                            .clickable(enabled = !isDatePassed && isMountainActive) {
                                                selectedDayNumber = dayNumber
                                                if (matchedSched != null && !matchedSched.isPast(today)) {
                                                    onScheduleSelected(matchedSched)
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "$dayNumber",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = if (isSelected || hasActiveMarker) FontWeight.Bold else FontWeight.Normal,
                                                color = when {
                                                    isDatePassed -> colors.textMuted.copy(alpha = 0.45f)
                                                    !isMountainActive -> colors.textMuted
                                                    isSelected -> Color.White
                                                    matchedSched != null -> colors.textPrimary
                                                    col == 0 -> colors.dangerText.copy(alpha = 0.8f)
                                                    else -> colors.textSecondary
                                                },
                                                fontSize = 12.sp,
                                                lineHeight = 14.sp,
                                                letterSpacing = 0.sp
                                            )

                                            if (hasActiveMarker) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.5.dp)
                                                        .clip(CircleShape)
                                                        .background(dotColor)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.size(38.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(color = colors.emerald, label = "Tersedia")
                    Spacer(modifier = Modifier.width(18.dp))
                    LegendItem(color = Color(0xFFFBBF24), label = "Sisa Dikit")
                    Spacer(modifier = Modifier.width(18.dp))
                    LegendItem(color = colors.dangerText, label = "Penuh")
                }
            }
        }

        val currentMatchingSchedule = if (selectedDayNumber > 0) {
            schedules.firstOrNull { sched ->
                isDateMatchingSchedule(currentYear, currentMonth, selectedDayNumber, sched)
            }
        } else {
            null
        } ?: if (selectedSchedule != null && parseScheduleDate(selectedSchedule.startDate)?.get(Calendar.MONTH) == currentMonth) selectedSchedule else null

        if (currentMatchingSchedule != null) {
            ScheduleDetailCard(
                schedule = currentMatchingSchedule,
                mountain = mountain
            )
        } else {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(shape = RoundedCornerShape(18.dp), tier = LiquidGlassTier.Card),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.EventBusy,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tidak Ada Kuota Pendakian",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        letterSpacing = 0.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Jalur pendakian ditutup atau tidak ada kuota pada tanggal ini. Silakan ketuk tanggal yang bertanda hijau pada kalender.",
                        fontFamily = PlusJakartaSansFontFamily,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        letterSpacing = 0.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ScheduleDetailCard(
    schedule: Schedule,
    mountain: Mountain
) {
    val colors = GoSummitThemeColors.current
    val formattedPrice = remember(schedule.price) { formatRupiahAmount(schedule.price, includeDecimals = true) }

    val isFull = !schedule.isAvailable || schedule.availableQuota <= 0
    val isLowStock = schedule.availableQuota in 1..5

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing))
            .liquidGlass(shape = RoundedCornerShape(20.dp), tier = LiquidGlassTier.Card),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isMountainActive = mountain.status.equals("active", ignoreCase = true)
                val isSchedulePast = schedule.isPast()
                val statusDotColor = when {
                    !isMountainActive -> colors.dangerText
                    isSchedulePast -> colors.dangerText
                    isFull -> colors.dangerText
                    isLowStock -> colors.warningText
                    else -> colors.emeraldText
                }
                val statusBadgeText = when {
                    !isMountainActive -> "Jalur Ditutup"
                    isSchedulePast -> "Jadwal Terlewat"
                    isFull -> "Kuota Penuh"
                    isLowStock -> "Hampir Penuh (Sisa ${schedule.availableQuota})"
                    else -> "Kuota Tersedia"
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusDotColor.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(statusDotColor)
                        )
                        Text(
                            text = statusBadgeText,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = statusDotColor,
                            fontSize = 11.sp,
                            letterSpacing = 0.sp
                        )
                    }
                }

                Text(
                    text = "$formattedPrice / orang",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.skyAccent,
                    fontSize = 13.5.sp,
                    letterSpacing = 0.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = colors.skyAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Tanggal Keberangkatan:",
                        fontFamily = PlusJakartaSansFontFamily,
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        letterSpacing = 0.sp
                    )
                    Text(
                        text = formatFullIndonesianDate(schedule.startDate),
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 14.5.sp,
                        lineHeight = 20.sp,
                        letterSpacing = 0.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val bookedCount = (schedule.capacity - schedule.availableQuota).coerceAtLeast(0)
            val fillFraction = if (schedule.capacity > 0) (bookedCount.toFloat() / schedule.capacity).coerceIn(0f, 1f) else 0f
            val animatedFillFraction by animateFloatAsState(
                targetValue = fillFraction,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                label = "schedule_quota_fill_fraction"
            )
            val quotaBarColor by animateColorAsState(
                targetValue = if (isFull) colors.dangerText else colors.emerald,
                animationSpec = tween(durationMillis = 240),
                label = "schedule_quota_fill_color"
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kapasitas Kuota",
                        fontFamily = PlusJakartaSansFontFamily,
                        color = colors.textSecondary,
                        fontSize = 11.5.sp,
                        letterSpacing = 0.sp
                    )
                    Text(
                        text = "$bookedCount / ${schedule.capacity} Terisi (Sisa ${schedule.availableQuota})",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (isFull) colors.dangerText else colors.emeraldText,
                        fontSize = 11.5.sp,
                        letterSpacing = 0.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.surfaceElevated)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFillFraction)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(quotaBarColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val timezoneCode = remember(mountain.province, mountain.location) {
                resolveIndonesianTimezone(mountain.province.ifBlank { mountain.location })
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceInset)
                    .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Batas Booking: ${formatFullIndonesianDate(schedule.bookingDeadline.ifBlank { schedule.startDate })}",
                        fontFamily = PlusJakartaSansFontFamily,
                        color = colors.textPrimary,
                        fontSize = 12.sp,
                        letterSpacing = 0.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Titik Kumpul: Basecamp ${mountain.location} pukul 07:00 $timezoneCode",
                        fontFamily = PlusJakartaSansFontFamily,
                        color = colors.textPrimary,
                        fontSize = 12.sp,
                        letterSpacing = 0.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = colors.emeraldText,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Termasuk SIMAKSI & Asuransi Jiwa Pendakian",
                        fontFamily = PlusJakartaSansFontFamily,
                        color = colors.emeraldText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        letterSpacing = 0.sp
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// TAB 1: TENTANG (Pertahankan Struktur Dinamis Dashboard Admin)
// -------------------------------------------------------------------------------------------------

@Composable
fun AboutTabContent(
    mountain: Mountain,
    imageList: List<String>,
    currentPageIndex: Int = 0,
    onThumbnailClicked: (Int, String) -> Unit,
    onViewGalleryClicked: () -> Unit = {}
) {
    val colors = GoSummitThemeColors.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // a. Kartu Tentang (Dinamis dari Dashboard Admin)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(18.dp), tier = LiquidGlassTier.Card),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Tentang ${mountain.name}",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    letterSpacing = 0.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = mountain.description.ifBlank {
                        "Gunung ini merupakan salah satu destinasi pendakian favorit dengan pemandangan alam memukau."
                    },
                    fontFamily = PlusJakartaSansFontFamily,
                    color = colors.textSecondary,
                    lineHeight = 22.sp,
                    fontSize = 13.5.sp,
                    letterSpacing = 0.sp
                )
            }
        }

        // b. Kartu Daya Tarik Utama (centang biru)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(18.dp), tier = LiquidGlassTier.Card),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Daya Tarik Utama",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 15.5.sp,
                        lineHeight = 20.sp,
                        letterSpacing = 0.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                val highlights = listOf(
                    "Panorama Sabana & Hutan Tropis Asri",
                    "Pemandangan Samudra di Atas Awan saat Sunrise",
                    "Titik Camp & Peristirahatan Luas",
                    "Sumber Air Bersih Alami di Jalur Tertentu"
                )

                highlights.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = colors.primarySolid,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item,
                            fontFamily = PlusJakartaSansFontFamily,
                            color = colors.textPrimary,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            letterSpacing = 0.sp
                        )
                    }
                }
            }
        }

        // c. Kartu Galeri Foto Jalur (tinggi 112.dp, rounded-xl 12.dp, tombol Ketuk untuk lihat)
        if (imageList.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(shape = RoundedCornerShape(18.dp), tier = LiquidGlassTier.Card),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Galeri Foto Jalur (${imageList.size})",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 15.5.sp,
                            letterSpacing = 0.sp
                        )
                        Text(
                            text = "Ketuk untuk lihat",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.skyAccent,
                            fontSize = 12.sp,
                            letterSpacing = 0.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onViewGalleryClicked() }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (imageList.size == 1) {
                        val url = imageList.first()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                .clickable { onThumbnailClicked(0, url) }
                        ) {
                            AsyncImage(
                                model = url,
                                contentDescription = "Galeri Foto 1",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            itemsIndexed(imageList) { index, url ->
                                val isCurrent = index == currentPageIndex
                                Box(
                                    modifier = Modifier
                                        .width(172.dp)
                                        .height(112.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = if (isCurrent) 2.dp else 1.dp,
                                            color = if (isCurrent) colors.primarySolid else colors.border,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { onThumbnailClicked(index, url) }
                                ) {
                                    AsyncImage(
                                        model = url,
                                        contentDescription = "Foto ${index + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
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

// -------------------------------------------------------------------------------------------------
// TAB 2: SOP & SYARAT PENDAKIAN
// -------------------------------------------------------------------------------------------------

@Composable
fun SopAndSafetyTabContent(mountain: Mountain) {
    val colors = GoSummitThemeColors.current
    val context = LocalContext.current
    val notifications = LocalGoSummitNotifications.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // a. Dokumen & Perlengkapan Wajib (bernomor 1-3+)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(18.dp), tier = LiquidGlassTier.Card),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = colors.skyAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Dokumen & Perlengkapan Wajib",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 15.5.sp,
                        letterSpacing = 0.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                val requirements = resolveMountainRequirements(mountain.requirements)

                requirements.forEachIndexed { index, req ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(colors.infoBg)
                                .border(1.dp, colors.infoBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                fontFamily = JetBrainsMonoFontFamily,
                                color = colors.infoText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 0.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = req,
                            fontFamily = PlusJakartaSansFontFamily,
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            letterSpacing = 0.sp
                        )
                    }
                }
            }
        }

        // b. Larangan Keras Konservasi & Adat (Red Card)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = colors.dangerBg),
            border = BorderStroke(1.dp, colors.dangerBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = colors.dangerText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Larangan Keras Konservasi & Adat",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = colors.dangerText,
                        fontSize = 15.sp,
                        letterSpacing = 0.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                val rules = listOf(
                    "Dilarang membuang sampah sembarangan (denda & sanksi adat/hukum).",
                    "Dilarang membawa speaker portabel musik keras di area camp.",
                    "Dilarang memetik flora/Edelweiss, merusak situs sakral, dan mencemari sumber air."
                )

                rules.forEach { rule ->
                    Text(
                        text = "• $rule",
                        fontFamily = PlusJakartaSansFontFamily,
                        color = if (colors.isDark) colors.textPrimary else Color(0xFF7F1D1D),
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        letterSpacing = 0.sp,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }

        // c. Kartu Interaktif Posko Terpadu & Tim SAR (+ Nomor Posko + Tombol Hubungi)
        val sarPhoneDisplay = remember(mountain.name, mountain.safetyInformation) {
            resolveEmergencySarPhone(mountain.name, mountain.safetyInformation)
        }
        val dialablePhone = remember(sarPhoneDisplay) { toDialablePhoneNumber(sarPhoneDisplay) }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = colors.infoBg),
            border = BorderStroke(1.dp, colors.infoBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = colors.infoText,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Posko Terpadu & Tim SAR",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = colors.infoText,
                            fontSize = 14.5.sp,
                            letterSpacing = 0.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = mountain.safetyInformation.ifBlank {
                                "Posko siaga evakuasi medis & koordinasi SAR terpadu siaga 24 jam untuk keselamatan seluruh pendaki ${mountain.name}."
                            },
                            fontFamily = PlusJakartaSansFontFamily,
                            color = if (colors.isDark) colors.textPrimary else Color(0xFF1E3A8A),
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            letterSpacing = 0.sp
                        )
                    }
                }

                // Interactive Hotline Action Bar
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surface.copy(alpha = if (colors.isDark) 0.72f else 0.92f),
                    border = BorderStroke(1.dp, colors.infoBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "Hotline Posko Darurat",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 10.5.sp,
                                color = colors.textSecondary,
                                letterSpacing = 0.sp
                            )
                            Text(
                                text = sarPhoneDisplay,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = colors.textPrimary,
                                letterSpacing = 0.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dialablePhone"))
                                try {
                                    context.startActivity(dialIntent)
                                } catch (_: Exception) {
                                    notifications.show("Hotline SAR Posko: $sarPhoneDisplay")
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primarySolid,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Hubungi",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 0.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// STICKY BOTTOM BOOKING BAR
// -------------------------------------------------------------------------------------------------

@Composable
fun StickyBottomBookingBar(
    mountain: Mountain,
    selectedSchedule: Schedule?,
    onBookingClicked: () -> Unit,
    hazeState: HazeState? = null
) {
    val colors = GoSummitThemeColors.current
    val formattedPrice = remember(selectedSchedule?.price) {
        formatRupiahAmount(selectedSchedule?.price ?: 40000.0, includeDecimals = true)
    }

    val isMountainActive = mountain.status.equals("active", ignoreCase = true)
    val isSchedulePast = selectedSchedule?.isPast() ?: false
    val isScheduleAvailable = selectedSchedule != null && selectedSchedule.isAvailable && !isSchedulePast
    val canBook = isMountainActive && isScheduleAvailable

    val barShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = barShape,
                tier = LiquidGlassTier.FloatingChrome,
                enableLiveBlur = hazeState != null,
                hazeState = hazeState
            ),
        shape = barShape,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary
                            )
                        ) {
                            append("Harga Tiket SIMAKSI: ")
                        }
                        withStyle(
                            SpanStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                        ) {
                            append(formattedPrice)
                        }
                    },
                    lineHeight = 20.sp,
                    letterSpacing = 0.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = when {
                        !isMountainActive -> "Jalur pendakian sedang ditutup"
                        selectedSchedule == null -> "Pilih tanggal di kalender"
                        isSchedulePast -> "Tanggal keberangkatan telah berlalu"
                        selectedSchedule.isAvailable -> "${formatFullIndonesianDate(selectedSchedule.startDate)} (${selectedSchedule.availableQuota} Kuota)"
                        else -> "${formatFullIndonesianDate(selectedSchedule.startDate)} (Kuota Habis)"
                    },
                    fontFamily = PlusJakartaSansFontFamily,
                    color = when {
                        !isMountainActive -> colors.dangerText
                        isSchedulePast -> colors.dangerText
                        canBook -> colors.emeraldText
                        else -> colors.dangerText
                    },
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    letterSpacing = 0.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val bookBtnInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = onBookingClicked,
                enabled = canBook,
                interactionSource = bookBtnInteraction,
                modifier = Modifier.pressScale(interactionSource = bookBtnInteraction, enabled = canBook),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primarySolid,
                    disabledContainerColor = colors.textMuted.copy(alpha = 0.45f)
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = when {
                            !isMountainActive -> "Jalur Ditutup"
                            selectedSchedule == null -> "Pilih Jadwal"
                            isSchedulePast -> "Tanggal Terlewat"
                            !selectedSchedule.isAvailable -> "Kuota Penuh"
                            else -> "Booking Sekarang"
                        },
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 12.5.sp,
                        letterSpacing = 0.sp
                    )
                    if (canBook) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// SUPPORTING COMPONENTS & PURE HELPERS
// -------------------------------------------------------------------------------------------------

@Composable
private fun DetailHeroPhotoItem(
    imageUrl: String,
    contentDescription: String,
    heroKey: String?,
    isFirstPageWithHeroSnapshot: Boolean,
    isSharedElementEnabled: Boolean,
    heroWidthPx: Int,
    heroHeightPx: Int,
    sharedHeroController: GoSummitSharedHeroController?,
    scrollOffsetPxProvider: () -> Int = { 0 },
    maxParallaxPx: Float = 0f,
    isHeroTransitionActiveProvider: () -> Boolean = { false },
    onPhotoClick: () -> Unit
) {
    val photoModel = rememberHeroImageRequest(
        imageUrl = imageUrl,
        isHeroActive = isFirstPageWithHeroSnapshot,
        targetWidthPx = heroWidthPx,
        targetHeightPx = heroHeightPx
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onPhotoClick)
    ) {
        AsyncImage(
            model = photoModel,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            onSuccess = { state ->
                sharedHeroController?.recordImageCacheKey(imageUrl, state.result.memoryCacheKey)
            },
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isSharedElementEnabled) {
                        Modifier.mountainHeroSharedElement(
                            heroKey = heroKey,
                            cornerRadius = 0.dp,
                            enabled = true
                        )
                    } else {
                        Modifier
                    }
                )
                .graphicsLayer {
                    translationY = computeHeroParallaxOffsetPx(
                        scrollPx = scrollOffsetPxProvider(),
                        maxOffsetPx = maxParallaxPx,
                        isHeroTransitionActive = isHeroTransitionActiveProvider()
                    )
                }
        )
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    val colors = GoSummitThemeColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            color = colors.textSecondary,
            fontSize = 11.sp,
            letterSpacing = 0.sp
        )
    }
}

internal data class ReviewSummaryDisplay(
    val ratingText: String,
    val countText: String,
    val satisfactionText: String
)

internal fun buildReviewSummaryLabels(
    totalReviews: Int,
    averageRating: Double,
    satisfactionPercent: Int
): ReviewSummaryDisplay {
    return if (totalReviews > 0) {
        ReviewSummaryDisplay(
            ratingText = String.format(Locale.US, "%.1f", averageRating),
            countText = "($totalReviews Ulasan)",
            satisfactionText = "$satisfactionPercent% Puas"
        )
    } else {
        ReviewSummaryDisplay(
            ratingText = "Baru",
            countText = "(Belum Ada Ulasan)",
            satisfactionText = "Jadilah Pertama"
        )
    }
}

internal fun resolveMountainDisplayLocation(location: String, province: String): String {
    val loc = location.trim()
    val prov = province.trim()
    return when {
        loc.isBlank() && prov.isNotBlank() -> prov
        prov.isNotBlank() && !loc.contains(prov, ignoreCase = true) -> "$loc, $prov"
        else -> loc.ifBlank { "Indonesia" }
    }
}

internal fun formatHeroMdpl(elevationMeters: Int): String {
    val symbols = DecimalFormatSymbols(Locale.forLanguageTag("id-ID")).apply {
        groupingSeparator = '.'
    }
    val formatter = DecimalFormat("#,###", symbols)
    return "${formatter.format(elevationMeters.coerceAtLeast(0))} mdpl"
}

internal fun formatStatMeters(elevationMeters: Int): String = "${elevationMeters.coerceAtLeast(0)} m"

internal fun formatRupiahAmount(amount: Double, includeDecimals: Boolean = true): String {
    val symbols = DecimalFormatSymbols(Locale.forLanguageTag("id-ID")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    val pattern = if (includeDecimals) "#,##0.00" else "#,##0"
    val formatter = DecimalFormat(pattern, symbols)
    return "Rp ${formatter.format(amount.coerceAtLeast(0.0))}"
}

internal fun formatFullIndonesianDate(dateStr: String): String {
    val parsed = parseScheduleDate(dateStr) ?: return dateStr
    return SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("id-ID")).format(parsed.time)
}

internal fun resolveMountainRequirements(requirements: List<String>): List<String> {
    return if (requirements.isNotEmpty()) {
        requirements
    } else {
        listOf(
            "Surat Keterangan Sehat dari Dokter (maks. H-3)",
            "Kartu Identitas Asli (KTP / SIM / Paspor)",
            "Peralatan Tenda Double Layer, Sleeping Bag & Trash Bag Wajib"
        )
    }
}

internal fun resolveIndonesianTimezone(regionText: String): String {
    val lower = regionText.lowercase(Locale.ROOT)
    return when {
        listOf("bali", "ntb", "nusa tenggara", "lombok", "sulawesi", "kalimantan", "makassar")
            .any { lower.contains(it) } -> "WITA"
        listOf("papua", "maluku", "ternate", "ambon", "jayapura")
            .any { lower.contains(it) } -> "WIT"
        else -> "WIB"
    }
}

internal fun resolveEmergencySarPhone(mountainName: String, safetyInformation: String): String {
    val phoneRegex = Regex(
        """(\+?62(?:[\s-]?\d){8,12}|\(\d{3,4}\)[\s-]?\d{4,8}(?:[\s-]?\d{2,4})?|0\d{2,4}(?:[\s-]?\d{2,5}){1,3})"""
    )
    val match = phoneRegex.find(safetyInformation)
    if (match != null) {
        return match.value.trim()
    }

    val normalizedName = mountainName.lowercase(Locale.ROOT)
    val basecampMatch = STATIC_BASECAMP_CONTACTS.firstOrNull { contact ->
        val simpleMountain = contact.mountainName.removePrefix("Gunung ").trim().lowercase(Locale.ROOT)
        normalizedName.contains(simpleMountain)
    }
    if (basecampMatch != null) {
        return basecampMatch.phoneNumber
    }

    return when {
        normalizedName.contains("agung") -> "(0363) 21113"
        normalizedName.contains("batur") -> "(0366) 51042"
        normalizedName.contains("bromo") -> "(0335) 541018"
        normalizedName.contains("slamet") -> "(0281) 681345"
        normalizedName.contains("sindoro") -> "(0286) 321890"
        normalizedName.contains("arjuno") || normalizedName.contains("welirang") -> "(0343) 680115"
        normalizedName.contains("lawu") -> "(0271) 495011"
        normalizedName.contains("kerinci") -> "(0748) 357011"
        else -> "+62 811-115-115 (Basarnas)"
    }
}

internal fun toDialablePhoneNumber(rawPhone: String): String {
    val cleaned = rawPhone.replace(Regex("""[^\d+]"""), "")
    return cleaned.ifBlank { "115" }
}

/**
 * Parses user or database formatted dates into a Java Calendar object.
 */
private fun parseScheduleDate(dateStr: String): Calendar? {
    if (dateStr.isBlank()) return null
    val formats = listOf(
        SimpleDateFormat("dd MMMM yyyy", Locale.forLanguageTag("id-ID")),
        SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("id-ID")),
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")),
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()),
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    )
    for (sdf in formats) {
        try {
            val date = sdf.parse(dateStr.trim())
            if (date != null) {
                return Calendar.getInstance().apply { time = date }
            }
        } catch (_: Exception) {}
    }
    return null
}

/**
 * Returns true if the target day matches the departure start date of the schedule.
 */
private fun isDateMatchingSchedule(
    year: Int,
    month: Int,
    day: Int,
    schedule: Schedule
): Boolean {
    val startCal = parseScheduleDate(schedule.startDate) ?: return false
    return startCal.get(Calendar.YEAR) == year &&
           startCal.get(Calendar.MONTH) == month &&
           startCal.get(Calendar.DAY_OF_MONTH) == day
}
