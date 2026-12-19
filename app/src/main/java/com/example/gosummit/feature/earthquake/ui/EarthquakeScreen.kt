package com.example.gosummit.feature.earthquake.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.gosummit.core.common.Formatters
import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitModalItem
import com.example.gosummit.domain.model.Earthquake
import com.example.gosummit.domain.model.EarthquakeFeedTab
import com.example.gosummit.domain.model.EarthquakeSeverity
import com.example.gosummit.domain.model.FeltArea
import com.example.gosummit.domain.model.NearbyMountainDistance
import com.example.gosummit.domain.model.TsunamiStatus
import com.example.gosummit.domain.model.formatEarthquakeShareText
import com.example.gosummit.domain.model.formatRelativeTimeIndonesian
import com.example.gosummit.feature.earthquake.viewmodel.EarthquakeUiState
import com.example.gosummit.feature.earthquake.viewmodel.EarthquakeViewModel
import com.example.gosummit.feature.earthquake.viewmodel.TabFeedState
import com.example.gosummit.ui.theme.AlpineBorder
import com.example.gosummit.ui.theme.AlpineCardInset
import com.example.gosummit.ui.theme.AlpineCardSurface
import com.example.gosummit.ui.theme.GoSummitColors
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.ambientAlpineBackdrop
import com.example.gosummit.ui.theme.liquidGlass
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val BMKG_USER_AGENT = "GoSummit-Android/1.0"
private const val MMI_GUIDE_TEXT =
    "Skala MMI (Modified Mercalli Intensity) menggambarkan dampak guncangan yang dirasakan:\n\n" +
        "• I–II MMI: Tidak dirasakan atau hanya dirasakan sebagian orang saat diam.\n" +
        "• III–IV MMI: Terasa nyata di dalam rumah seperti truk melintas; jendela/pintu berderik.\n" +
        "• V–VI MMI: Terasa hampir semua orang, benda ringan bergeser atau jatuh; potensi batu kecil gugur di tebing.\n" +
        "• VII–VIII MMI: Sulit berdiri, kerusakan sedang pada bangunan, risiko tinggi longsor di lereng gunung.\n" +
        "• IX–XII MMI: Kerusakan berat hingga sangat berat dan perubahan bentuk permukaan tanah."

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EarthquakeScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMountainDetail: (String) -> Unit = {},
    onNavigateToBasecampContact: () -> Unit = {},
    viewModel: EarthquakeViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val context = LocalContext.current

    var animated by rememberSaveable { mutableStateOf(true) }
    var explanation by remember { mutableStateOf<Pair<String, String>?>(null) }
    var zoomedShakemapUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                viewModel.refreshActiveTab(onlyIfStale = true)
                delay(5 * 60_000L)
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Informasi Gempa BMKG",
                            fontWeight = FontWeight.Bold,
                            color = colors.headerContent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = state.selectedTab.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.headerSubtitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = colors.headerContent
                        )
                    }
                },
                actions = {
                    if (state.selectedTab == EarthquakeFeedTab.LATEST && state.latest.data != null) {
                        IconButton(onClick = { shareEarthquake(context, state.latest.data!!) }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Bagikan info gempa",
                                tint = colors.headerContent
                            )
                        }
                    }
                    IconButton(
                        onClick = { viewModel.refreshActiveTab(onlyIfStale = false) },
                        enabled = !state.currentLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Perbarui data gempa",
                            tint = colors.skyAccent
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Segmented Tab Row pinned below TopAppBar
            EarthquakeTabSelector(
                selectedTab = state.selectedTab,
                onSelectTab = viewModel::selectTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            )

            PullToRefreshBox(
                isRefreshing = state.currentLoading,
                onRefresh = { viewModel.refreshActiveTab(onlyIfStale = false) },
                modifier = Modifier.fillMaxSize()
            ) {
                when (state.selectedTab) {
                    EarthquakeFeedTab.LATEST -> LatestEarthquakeContent(
                        feed = state.latest,
                        state = state,
                        animated = animated,
                        onToggleAnimated = { animated = !animated },
                        onRetry = { viewModel.refreshActiveTab(onlyIfStale = false) },
                        onExplain = { title, text -> explanation = title to text },
                        onZoomShakemap = { url -> zoomedShakemapUrl = url },
                        onOpenMap = { eq -> openEarthquakeInMaps(context, eq) },
                        onShare = { eq -> shareEarthquake(context, eq) },
                        onNavigateToMountainDetail = onNavigateToMountainDetail,
                        onNavigateToBasecampContact = onNavigateToBasecampContact
                    )

                    EarthquakeFeedTab.MAGNITUDE_5_PLUS -> EarthquakeListContent(
                        tab = EarthquakeFeedTab.MAGNITUDE_5_PLUS,
                        feed = state.magnitude5Plus,
                        state = state,
                        onRetry = { viewModel.refreshActiveTab(onlyIfStale = false) },
                        onItemClick = viewModel::openDetail
                    )

                    EarthquakeFeedTab.FELT -> EarthquakeListContent(
                        tab = EarthquakeFeedTab.FELT,
                        feed = state.felt,
                        state = state,
                        onRetry = { viewModel.refreshActiveTab(onlyIfStale = false) },
                        onItemClick = viewModel::openDetail
                    )
                }
            }
        }
    }

    // Detail Bottom Sheet when tapping an item in M 5.0+ or Dirasakan tab
    state.selectedDetail?.let { detailEarthquake ->
        EarthquakeDetailBottomSheet(
            earthquake = detailEarthquake,
            nearbyMountains = state.nearestMountainsFor(detailEarthquake),
            onDismiss = viewModel::closeDetail,
            onOpenMap = { openEarthquakeInMaps(context, detailEarthquake) },
            onShare = { shareEarthquake(context, detailEarthquake) },
            onShowMmiGuide = { explanation = "Skala Intensitas MMI" to MMI_GUIDE_TEXT },
            onNavigateToMountainDetail = { mountainId ->
                viewModel.closeDetail()
                onNavigateToMountainDetail(mountainId)
            }
        )
    }

    // Full-screen pinch-to-zoom Shakemap Dialog
    zoomedShakemapUrl?.let { url ->
        ShakemapZoomDialog(
            imageUrl = url,
            onDismiss = { zoomedShakemapUrl = null }
        )
    }

    // Parameter / MMI explanation modal matching WeatherScreen pattern
    GoSummitModalItem(explanation) { (title, text) ->
        GoSummitConfirmationDialog(
            onDismissRequest = { explanation = null },
            containerColor = colors.surface,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.Info,
                    tint = colors.infoText,
                    containerColor = colors.infoBg,
                    borderColor = colors.infoBorder
                )
            },
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text(title, color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(text, color = colors.textSecondary) },
            confirmButton = {
                GoSummitConfirmButton(onClick = { explanation = null }) {
                    Text("Mengerti")
                }
            }
        )
    }
}

@Composable
private fun EarthquakeTabSelector(
    selectedTab: EarthquakeFeedTab,
    onSelectTab: (EarthquakeFeedTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = colors.primarySolid,
        selectedLabelColor = Color.White,
        selectedLeadingIconColor = Color.White,
        containerColor = colors.surface,
        labelColor = colors.textPrimary,
        iconColor = colors.textSecondary
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EarthquakeFeedTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            val icon = when (tab) {
                EarthquakeFeedTab.LATEST -> Icons.Default.Sensors
                EarthquakeFeedTab.MAGNITUDE_5_PLUS -> Icons.Default.Warning
                EarthquakeFeedTab.FELT -> Icons.Default.NotificationsActive
            }
            FilterChip(
                selected = isSelected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.weight(1f),
                label = {
                    Text(
                        text = tab.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                },
                colors = chipColors,
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = colors.border,
                    selectedBorderColor = colors.primarySolid
                )
            )
        }
    }
}

@Composable
private fun LatestEarthquakeContent(
    feed: TabFeedState<Earthquake>,
    state: EarthquakeUiState,
    animated: Boolean,
    onToggleAnimated: () -> Unit,
    onRetry: () -> Unit,
    onExplain: (String, String) -> Unit,
    onZoomShakemap: (String) -> Unit,
    onOpenMap: (Earthquake) -> Unit,
    onShare: (Earthquake) -> Unit,
    onNavigateToMountainDetail: (String) -> Unit,
    onNavigateToBasecampContact: () -> Unit
) {
    val colors = GoSummitThemeColors.current

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("earthquake-latest-content")
    ) {
        if (feed.error != null || feed.cached) {
            item(key = "latest_status_banner") {
                EarthquakeStatusBanner(
                    cached = feed.cached,
                    error = feed.error,
                    loading = feed.loading,
                    onRetry = onRetry
                )
            }
        }

        if (feed.loading && feed.data == null) {
            item(key = "latest_loading") {
                EarthquakeLoadingPanel("Mengambil informasi gempa terbaru dari BMKG…")
            }
        }

        feed.data?.let { eq ->
            item(key = "hero_${eq.id}") {
                EarthquakeHeroCard(
                    earthquake = eq,
                    animated = animated,
                    cached = feed.cached,
                    onToggleAnimated = onToggleAnimated
                )
            }

            if (!eq.potensi.isNullOrBlank()) {
                item(key = "tsunami_banner") {
                    TsunamiPotentialBanner(
                        status = eq.tsunamiStatus,
                        potensiText = eq.potensi
                    )
                }
            }

            eq.shakemapUrl?.let { url ->
                item(key = "shakemap_card") {
                    ShakemapCard(
                        imageUrl = url,
                        onZoomClick = { onZoomShakemap(url) }
                    )
                }
            }

            item(key = "parameter_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EarthquakeSectionTitle("Parameter Gempa")
                    Text(
                        text = "Ketuk setiap kartu untuk melihat penjelasan singkat parameter seismik.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(2.dp))
                    EarthquakeParameterGrid(earthquake = eq, onExplain = onExplain)
                }
            }

            if (eq.feltAreas.isNotEmpty() || !eq.dirasakanRaw.isNullOrBlank()) {
                item(key = "felt_areas_card") {
                    FeltAreasCard(
                        feltAreas = eq.feltAreas,
                        rawText = eq.dirasakanRaw,
                        onShowMmiGuide = { onExplain("Skala Intensitas MMI", MMI_GUIDE_TEXT) }
                    )
                }
            }

            item(key = "quick_actions") {
                EarthquakeActionButtons(
                    hasCoordinates = eq.hasValidCoordinates,
                    onOpenMap = { onOpenMap(eq) },
                    onShare = { onShare(eq) }
                )
            }

            val nearbyMountains = state.nearestMountainsFor(eq)
            if (nearbyMountains.isNotEmpty()) {
                item(key = "nearby_mountains") {
                    NearbyMountainsCard(
                        mountains = nearbyMountains,
                        onMountainClick = onNavigateToMountainDetail
                    )
                }
            }

            item(key = "hiking_safety") {
                HikingEarthquakeSafetyCard(
                    onNavigateToBasecampContact = onNavigateToBasecampContact
                )
            }

            item(key = "bmkg_attribution") {
                BmkgAttributionCard(fetchedAt = eq.fetchedAt)
            }
        }
    }
}

@Composable
private fun EarthquakeListContent(
    tab: EarthquakeFeedTab,
    feed: TabFeedState<List<Earthquake>>,
    state: EarthquakeUiState,
    onRetry: () -> Unit,
    onItemClick: (Earthquake) -> Unit
) {
    val colors = GoSummitThemeColors.current
    val list = feed.data.orEmpty()

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("earthquake-list-${tab.name}")
    ) {
        if (feed.error != null || feed.cached) {
            item(key = "list_status_banner") {
                EarthquakeStatusBanner(
                    cached = feed.cached,
                    error = feed.error,
                    loading = feed.loading,
                    onRetry = onRetry
                )
            }
        }

        if (feed.loading && list.isEmpty()) {
            item(key = "list_loading") {
                EarthquakeLoadingPanel(
                    if (tab == EarthquakeFeedTab.MAGNITUDE_5_PLUS) {
                        "Mengambil daftar 15 gempa M 5.0+ dari BMKG…"
                    } else {
                        "Mengambil daftar 15 gempa dirasakan dari BMKG…"
                    }
                )
            }
        }

        if (list.isNotEmpty()) {
            item(key = "list_summary") {
                EarthquakeNotice(
                    if (tab == EarthquakeFeedTab.MAGNITUDE_5_PLUS) {
                        "Menampilkan ${list.size} gempa bumi terkini dengan magnitudo ≥ 5,0. Ketuk salah satu item untuk detail & jarak ke gunung terdekat."
                    } else {
                        "Menampilkan ${list.size} gempa bumi terbaru yang dirasakan masyarakat beserta skala MMI. Ketuk item untuk detail & peta episentrum."
                    }
                )
            }

            items(items = list, key = { it.id }) { earthquake ->
                val nearest = state.nearestMountainsFor(earthquake, limit = 1).firstOrNull()
                EarthquakeListItemCard(
                    earthquake = earthquake,
                    showFeltMmi = tab == EarthquakeFeedTab.FELT,
                    nearestMountain = nearest,
                    onClick = { onItemClick(earthquake) }
                )
            }

            item(key = "list_attribution") {
                BmkgAttributionCard(fetchedAt = feed.fetchedAt.takeIf { it > 0L } ?: list.first().fetchedAt)
            }
        } else if (!feed.loading && feed.error == null) {
            item(key = "list_empty") {
                EarthquakePanel {
                    Text(
                        text = "Belum ada data gempa untuk kategori ini.",
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Tarik ke bawah atau tekan tombol muat ulang untuk memperbarui data dari BMKG.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun EarthquakeHeroCard(
    earthquake: Earthquake,
    animated: Boolean,
    cached: Boolean,
    onToggleAnimated: () -> Unit
) {
    val heroHazeState = rememberHazeState()
    val heroShape = RoundedCornerShape(28.dp)
    val accent = severityAccentColor(earthquake.severity, earthquake.tsunamiStatus)
    val relativeTime = remember(earthquake.occurredAtEpochMillis) {
        formatRelativeTimeIndonesian(earthquake.occurredAtEpochMillis)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(heroShape)
            .liquidGlass(
                shape = heroShape,
                tier = LiquidGlassTier.Card,
                tintOverride = Color.Transparent,
                borderOverride = accent.copy(alpha = 0.36f),
                elevationOverride = 8.dp
            )
    ) {
        SeismicWaveScene(
            severity = earthquake.severity,
            tsunamiStatus = earthquake.tsunamiStatus,
            animate = animated,
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .hazeSource(state = heroHazeState)
        )

        // Readability gradient overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFF07111F).copy(alpha = 0.20f),
                            0.38f to Color.Transparent,
                            0.60f to Color(0xFF07111F).copy(alpha = 0.56f),
                            0.82f to Color(0xFF07111F).copy(alpha = 0.85f),
                            1.0f to Color(0xFF07111F).copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top controls row: Status pill + Animation toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent,
                    modifier = Modifier.liquidGlass(
                        shape = RoundedCornerShape(20.dp),
                        tier = LiquidGlassTier.Pill,
                        enableLiveBlur = true,
                        hazeState = heroHazeState,
                        tintOverride = Color(0xFF0A1424).copy(alpha = 0.45f),
                        borderOverride = accent.copy(alpha = 0.40f),
                        elevationOverride = 0.dp
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        val statusPrefix = if (cached) "TERSIMPAN" else "TERKINI BMKG"
                        val statusText = if (relativeTime != null) "$statusPrefix · $relativeTime" else statusPrefix
                        Text(
                            text = statusText,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Surface(
                    onClick = onToggleAnimated,
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .size(34.dp)
                        .liquidGlass(
                            shape = CircleShape,
                            tier = LiquidGlassTier.Pill,
                            enableLiveBlur = true,
                            hazeState = heroHazeState,
                            tintOverride = Color(0xFF0A1424).copy(alpha = 0.42f),
                            borderOverride = Color.White.copy(alpha = 0.25f),
                            elevationOverride = 0.dp
                        )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (animated) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (animated) "Jeda animasi" else "Putar animasi",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Bottom main seismic metrics
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Magnitude Display
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "M",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                        modifier = Modifier.padding(bottom = 12.dp, end = 4.dp)
                    )
                    Text(
                        text = earthquake.magnitudeDisplay,
                        fontSize = 68.sp,
                        fontWeight = FontWeight.Light,
                        color = Color.White,
                        lineHeight = 70.sp
                    )
                }

                // Severity pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.50f))
                ) {
                    Text(
                        text = "${earthquake.severity.label} · ${earthquake.depthCategory.label}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = earthquake.wilayah,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(14.dp))

                // Quick stats floating glass capsule
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(
                            shape = RoundedCornerShape(16.dp),
                            tier = LiquidGlassTier.FloatingChrome,
                            enableLiveBlur = true,
                            hazeState = heroHazeState,
                            tintOverride = Color(0xFF0A1424).copy(alpha = 0.48f),
                            borderOverride = Color.White.copy(alpha = 0.24f),
                            elevationOverride = 0.dp
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeroQuickStat(
                            icon = Icons.Default.Layers,
                            value = earthquake.kedalamanRaw.ifBlank { "—" },
                            label = "Kedalaman",
                            accent = accent
                        )
                        HeroQuickStat(
                            icon = Icons.Default.Public,
                            value = earthquake.coordinateDisplay,
                            label = "Koordinat",
                            accent = accent
                        )
                        HeroQuickStat(
                            icon = Icons.Default.AccessTime,
                            value = earthquake.jam.ifBlank { "—" },
                            label = earthquake.tanggal.ifBlank { "Waktu" },
                            accent = accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroQuickStat(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(16.dp))
        Text(
            text = value,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            color = Color(0xFF94A3B8),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}

@Composable
private fun TsunamiPotentialBanner(
    status: TsunamiStatus,
    potensiText: String
) {
    val colors = GoSummitThemeColors.current
    val (bg, border, textColor, icon) = when (status) {
        TsunamiStatus.TSUNAMI_WARNING -> Quad(colors.dangerBg, colors.dangerBorder, colors.dangerText, Icons.Default.Warning)
        TsunamiStatus.NO_TSUNAMI -> Quad(colors.emeraldBg, colors.emeraldBorder, colors.emeraldText, Icons.Default.VerifiedUser)
        TsunamiStatus.FELT_INFO -> Quad(colors.warningBg, colors.warningBorder, colors.warningText, Icons.Default.NotificationsActive)
        TsunamiStatus.UNKNOWN -> Quad(colors.infoBg, colors.infoBorder, colors.infoText, Icons.Default.Info)
    }

    val shape = RoundedCornerShape(20.dp)
    Surface(
        shape = shape,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = shape,
                tier = LiquidGlassTier.Card,
                tintOverride = bg,
                borderOverride = border,
                elevationOverride = 0.dp
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = CircleShape,
                color = textColor.copy(alpha = 0.16f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = textColor, modifier = Modifier.size(20.dp))
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = status.label,
                    color = textColor,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = potensiText,
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun ShakemapCard(
    imageUrl: String,
    onZoomClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val context = LocalContext.current
    var retryKey by remember { mutableIntStateOf(0) }

    val imageRequest = remember(imageUrl, retryKey) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .addHeader("User-Agent", BMKG_USER_AGENT)
            .crossfade(true)
            .build()
    }

    EarthquakePanel {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                EarthquakeSectionTitle("Peta Guncangan (Shakemap)")
                Text(
                    text = "Distribusi intensitas MMI resmi BMKG · Ketuk untuk memperbesar",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
            Surface(
                onClick = onZoomClick,
                shape = CircleShape,
                color = colors.infoBg,
                border = BorderStroke(1.dp, colors.infoBorder),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.ZoomIn,
                        contentDescription = "Perbesar peta Shakemap",
                        tint = colors.infoText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        val frameShape = RoundedCornerShape(16.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(frameShape)
                .background(colors.surfaceInset)
                .clickable(onClick = onZoomClick),
            contentAlignment = Alignment.Center
        ) {
            SubcomposeAsyncImage(
                model = imageRequest,
                contentDescription = "Peta guncangan Shakemap BMKG",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 210.dp),
                loading = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.1f)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = colors.skyAccent,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Memuat peta Shakemap BMKG…",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                },
                error = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "Peta guncangan belum dapat dimuat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        TextButton(onClick = { retryKey++ }) {
                            Text("Muat ulang peta", color = colors.skyAccent)
                        }
                    }
                }
            )
        }
    }
}

private data class EarthquakeMetricItem(
    val title: String,
    val value: String,
    val subtitle: String,
    val icon: ImageVector,
    val explanation: String
)

@Composable
private fun EarthquakeParameterGrid(
    earthquake: Earthquake,
    onExplain: (String, String) -> Unit
) {
    val colors = GoSummitThemeColors.current
    val metrics = listOf(
        EarthquakeMetricItem(
            title = "Magnitudo",
            value = "M ${earthquake.magnitudeDisplay}",
            subtitle = earthquake.severity.label,
            icon = Icons.Default.Sensors,
            explanation = earthquake.severity.explanation
        ),
        EarthquakeMetricItem(
            title = "Kedalaman",
            value = earthquake.kedalamanRaw.ifBlank { "—" },
            subtitle = "Kategori ${earthquake.depthCategory.label}",
            icon = Icons.Default.Layers,
            explanation = earthquake.depthCategory.explanation
        ),
        EarthquakeMetricItem(
            title = "Koordinat",
            value = earthquake.lintang.ifBlank { "—" },
            subtitle = earthquake.bujur.ifBlank { earthquake.coordinatesRaw.ifBlank { "—" } },
            icon = Icons.Default.Public,
            explanation = "Titik episentrum (proyeksi pusat gempa di permukaan bumi) berdasarkan analisis jaringan seismograf BMKG. Koordinat mentah: ${earthquake.coordinatesRaw.ifBlank { "—" }}."
        ),
        EarthquakeMetricItem(
            title = "Waktu Kejadian",
            value = earthquake.jam.ifBlank { "—" },
            subtitle = earthquake.tanggal.ifBlank { "—" },
            icon = Icons.Default.AccessTime,
            explanation = "Waktu asal kejadian gempa bumi (Origin Time) yang tercatat secara resmi oleh sistem TEWS (Tsunami Early Warning System) BMKG."
        )
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        metrics.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { metric ->
                    val metricShape = RoundedCornerShape(20.dp)
                    Surface(
                        onClick = { onExplain(metric.title, metric.explanation) },
                        modifier = Modifier
                            .weight(1f)
                            .liquidGlass(shape = metricShape, tier = LiquidGlassTier.Card),
                        color = Color.Transparent,
                        shape = metricShape
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = metric.icon,
                                contentDescription = null,
                                tint = colors.skyAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = metric.title,
                                color = colors.textSecondary,
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = metric.value,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = metric.subtitle,
                                color = colors.textSecondary,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeltAreasCard(
    feltAreas: List<FeltArea>,
    rawText: String?,
    onShowMmiGuide: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    EarthquakePanel {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EarthquakeSectionTitle("Wilayah Dirasakan (MMI)")
            TextButton(onClick = onShowMmiGuide, contentPadding = PaddingValues(horizontal = 8.dp)) {
                Icon(Icons.Default.Info, null, tint = colors.skyAccent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Skala MMI", color = colors.skyAccent, style = MaterialTheme.typography.labelMedium)
            }
        }

        if (feltAreas.isEmpty()) {
            Text(
                text = rawText?.takeIf { it.isNotBlank() && it != "-" }
                    ?: "Tidak ada laporan guncangan yang dirasakan masyarakat.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                feltAreas.forEach { area ->
                    FeltAreaChip(area = area)
                }
            }
        }
    }
}

@Composable
private fun FeltAreaChip(area: FeltArea) {
    val colors = GoSummitThemeColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceInset,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (area.mmiScale.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = colors.warningBg,
                    border = BorderStroke(1.dp, colors.warningBorder)
                ) {
                    Text(
                        text = area.mmiScale,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = colors.warningText,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = area.region,
                color = colors.textPrimary,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun EarthquakeActionButtons(
    hasCoordinates: Boolean,
    onOpenMap: () -> Unit,
    onShare: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = onOpenMap,
            enabled = hasCoordinates,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primarySolid,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(vertical = 13.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Lihat di Peta", fontWeight = FontWeight.SemiBold)
        }

        OutlinedButton(
            onClick = onShare,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, colors.border),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textPrimary),
            contentPadding = PaddingValues(vertical = 13.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Default.Share, null, tint = colors.skyAccent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Bagikan Info", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun NearbyMountainsCard(
    mountains: List<NearbyMountainDistance>,
    onMountainClick: (String) -> Unit
) {
    val colors = GoSummitThemeColors.current
    val fromCatalog = mountains.any { it.isCatalogMountain }

    EarthquakePanel {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.Terrain, null, tint = colors.emerald, modifier = Modifier.size(20.dp))
            EarthquakeSectionTitle(
                if (fromCatalog) "Jarak ke Gunung di GoSummit" else "Jarak ke Gunung Populer Indonesia"
            )
        }
        Text(
            text = if (fromCatalog) {
                "Estimasi jarak garis lurus dari episentrum ke 3 gunung terdekat di katalog GoSummit."
            } else {
                "Estimasi jarak garis lurus dari episentrum ke 3 gunung pendakian terdekat di Indonesia."
            },
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            mountains.forEach { item ->
                val isClose = item.distanceKm < 100.0
                val isMedium = item.distanceKm in 100.0..250.0
                val (badgeBg, badgeBorder, badgeText) = when {
                    isClose -> Triple(colors.dangerBg, colors.dangerBorder, colors.dangerText)
                    isMedium -> Triple(colors.warningBg, colors.warningBorder, colors.warningText)
                    else -> Triple(colors.emeraldBg, colors.emeraldBorder, colors.emeraldText)
                }
                val distanceLabel = "${Formatters.formatIntegerId(item.distanceKm.roundToInt())} km"
                val subtitle = buildString {
                    append(item.province)
                    if (item.elevationMeters > 0) {
                        append(" · ${Formatters.formatIntegerId(item.elevationMeters)} mdpl")
                    }
                }
                val clickableModifier = if (item.mountainId != null) {
                    Modifier.clickable { onMountainClick(item.mountainId) }
                } else {
                    Modifier
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceInset,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .then(clickableModifier)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subtitle,
                                color = colors.textSecondary,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = badgeBg,
                            border = BorderStroke(1.dp, badgeBorder)
                        ) {
                            Text(
                                text = distanceLabel,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }

                        if (item.mountainId != null) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Lihat detail gunung",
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

@Composable
private fun HikingEarthquakeSafetyCard(
    onNavigateToBasecampContact: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    var expanded by rememberSaveable { mutableStateOf(false) }

    val tips = remember {
        listOf(
            "Menjauh segera dari tebing curam, jalur berbatu, dan lereng labil untuk menghindari guguran batu (rockfall) dan longsor.",
            "Hindari berlindung di bawah pohon besar atau lapuk serta dasar lembah sungai sempit yang rawan banjir bandang/longsor.",
            "Berhenti bergerak, rendahkan tubuh (berjongkok) di area terbuka yang stabil hingga guncangan utama dan susulan mereda.",
            "Jika berada di gunung api aktif, pantau potensi peningkatan aktivitas vulkanik, bau belerang, atau retakan tanah baru.",
            "Lakukan pengecekan anggota tim, simpan baterai perangkat, dan segera koordinasi dengan posko/basecamp resmi."
        )
    }

    EarthquakePanel {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { expanded = !expanded }
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.infoBg,
                    border = BorderStroke(1.dp, colors.infoBorder),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.HealthAndSafety,
                            contentDescription = null,
                            tint = colors.infoText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    EarthquakeSectionTitle("Keselamatan Gempa di Gunung")
                    Text(
                        text = "Panduan mitigasi cepat saat berada di jalur pendakian",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Tutup panduan" else "Buka panduan",
                tint = colors.textSecondary
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier.padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(color = colors.border)
                tips.forEachIndexed { index, tip ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.primarySolid.copy(alpha = 0.16f),
                            modifier = Modifier.size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.skyAccent
                                )
                            }
                        }
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedButton(
                    onClick = onNavigateToBasecampContact,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Phone, null, tint = colors.skyAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Lihat Kontak Basecamp & Posko Resmi", color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun EarthquakeListItemCard(
    earthquake: Earthquake,
    showFeltMmi: Boolean,
    nearestMountain: NearbyMountainDistance?,
    onClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val accent = severityAccentColor(earthquake.severity, earthquake.tsunamiStatus)
    val relativeTime = remember(earthquake.occurredAtEpochMillis) {
        formatRelativeTimeIndonesian(earthquake.occurredAtEpochMillis)
    }
    val shape = RoundedCornerShape(20.dp)

    Surface(
        onClick = onClick,
        shape = shape,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = shape, tier = LiquidGlassTier.Card)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left magnitude badge
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = accent.copy(alpha = if (colors.isDark) 0.18f else 0.12f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
                modifier = Modifier.width(66.dp)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "M ${earthquake.magnitudeDisplay}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = accent,
                        maxLines = 1
                    )
                    Text(
                        text = earthquake.severity.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Right details
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = earthquake.wilayah,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val timeSummary = buildString {
                    if (relativeTime != null) append("$relativeTime · ")
                    append("${earthquake.tanggal}, ${earthquake.jam}")
                }
                Text(
                    text = timeSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiniInfoPill(
                        text = "${earthquake.kedalamanRaw.ifBlank { "—" }} · ${earthquake.depthCategory.label}",
                        bg = colors.surfaceInset,
                        border = colors.border,
                        textColor = colors.textSecondary
                    )

                    if (!showFeltMmi && !earthquake.potensi.isNullOrBlank()) {
                        val (pBg, pBorder, pText) = when (earthquake.tsunamiStatus) {
                            TsunamiStatus.TSUNAMI_WARNING -> Triple(colors.dangerBg, colors.dangerBorder, colors.dangerText)
                            TsunamiStatus.NO_TSUNAMI -> Triple(colors.emeraldBg, colors.emeraldBorder, colors.emeraldText)
                            else -> Triple(colors.infoBg, colors.infoBorder, colors.infoText)
                        }
                        MiniInfoPill(
                            text = if (earthquake.tsunamiStatus == TsunamiStatus.TSUNAMI_WARNING) "Potensi Tsunami" else "Non-Tsunami",
                            bg = pBg,
                            border = pBorder,
                            textColor = pText
                        )
                    } else if (showFeltMmi && earthquake.feltAreas.isNotEmpty()) {
                        val firstArea = earthquake.feltAreas.first()
                        val extraCount = earthquake.feltAreas.size - 1
                        val mmiLabel = buildString {
                            if (firstArea.mmiScale.isNotBlank()) append("${firstArea.mmiScale} ")
                            append(firstArea.region)
                            if (extraCount > 0) append(" +$extraCount")
                        }
                        MiniInfoPill(
                            text = mmiLabel,
                            bg = colors.warningBg,
                            border = colors.warningBorder,
                            textColor = colors.warningText
                        )
                    }
                }

                if (nearestMountain != null && nearestMountain.distanceKm <= 350.0) {
                    Text(
                        text = "Terdekat: ${nearestMountain.name} (~${Formatters.formatIntegerId(nearestMountain.distanceKm.roundToInt())} km)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.skyAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Lihat detail",
                tint = colors.textMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun MiniInfoPill(
    text: String,
    bg: Color,
    border: Color,
    textColor: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.5.sp,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EarthquakeDetailBottomSheet(
    earthquake: Earthquake,
    nearbyMountains: List<NearbyMountainDistance>,
    onDismiss: () -> Unit,
    onOpenMap: () -> Unit,
    onShare: () -> Unit,
    onShowMmiGuide: () -> Unit,
    onNavigateToMountainDetail: (String) -> Unit
) {
    val colors = GoSummitThemeColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = severityAccentColor(earthquake.severity, earthquake.tsunamiStatus)
    val relativeTime = remember(earthquake.occurredAtEpochMillis) {
        formatRelativeTimeIndonesian(earthquake.occurredAtEpochMillis)
    }

    val sheetBg = if (colors.isDark) AlpineCardSurface else Color.White
    val solidInsetBg = if (colors.isDark) AlpineCardInset else Color(0xFFF8FAFC)
    val solidBorder = if (colors.isDark) AlpineBorder else Color(0xFFE2E8F0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
        contentColor = colors.textPrimary,
        scrimColor = Color.Black.copy(alpha = if (colors.isDark) 0.68f else 0.45f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = if (colors.isDark) Color(0xFF475569) else Color(0xFFCBD5E1)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = accent.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "M ${earthquake.magnitudeDisplay}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    Column {
                        Text(
                            text = earthquake.severity.label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = buildString {
                                if (relativeTime != null) append("$relativeTime · ")
                                append("${earthquake.tanggal}, ${earthquake.jam}")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, "Tutup", tint = colors.textSecondary)
                }
            }

            // Location & coordinates summary
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = solidInsetBg,
                border = BorderStroke(1.dp, solidBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = earthquake.wilayah,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                    HorizontalDivider(color = colors.border)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Kedalaman", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            Text(
                                "${earthquake.kedalamanRaw.ifBlank { "—" }} (${earthquake.depthCategory.label})",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Koordinat", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            Text(
                                earthquake.coordinateDisplay,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }

            if (!earthquake.potensi.isNullOrBlank()) {
                TsunamiPotentialBanner(
                    status = earthquake.tsunamiStatus,
                    potensiText = earthquake.potensi
                )
            }

            if (earthquake.feltAreas.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Wilayah Dirasakan (MMI)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        TextButton(onClick = onShowMmiGuide) {
                            Text("Skala MMI", color = colors.skyAccent)
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        earthquake.feltAreas.forEach { FeltAreaChip(it) }
                    }
                }
            }

            if (nearbyMountains.isNotEmpty()) {
                NearbyMountainsCard(
                    mountains = nearbyMountains,
                    onMountainClick = onNavigateToMountainDetail
                )
            }

            EarthquakeActionButtons(
                hasCoordinates = earthquake.hasValidCoordinates,
                onOpenMap = onOpenMap,
                onShare = onShare
            )
        }
    }
}

@Composable
private fun ShakemapZoomDialog(
    imageUrl: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    val imageRequest = remember(imageUrl) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .addHeader("User-Agent", BMKG_USER_AGENT)
            .crossfade(true)
            .build()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
        ) {
            SubcomposeAsyncImage(
                model = imageRequest,
                contentDescription = "Peta guncangan Shakemap layar penuh",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 4f)
                            scale = newScale
                            offset = if (newScale > 1f) {
                                offset + pan
                            } else {
                                Offset.Zero
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.4f
                                }
                            }
                        )
                    }
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = "Cubit atau ketuk 2× untuk zoom",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.60f))
                ) {
                    Icon(Icons.Default.Close, "Tutup peta", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun BmkgAttributionCard(fetchedAt: Long) {
    val colors = GoSummitThemeColors.current
    val uriHandler = LocalUriHandler.current
    val updatedLabel = remember(fetchedAt) {
        if (fetchedAt > 0L) {
            "${Formatters.formatShortDateId(fetchedAt)}, ${Formatters.formatTimeWib(fetchedAt)}"
        } else {
            "—"
        }
    }

    EarthquakePanel {
        EarthquakeSectionTitle("Sumber Data & Atribusi Resmi")
        Text(
            text = "Data gempabumi dan peta guncangan (Shakemap) ditarik langsung dari layanan Data Terbuka BMKG (Badan Meteorologi, Klimatologi, dan Geofisika).",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )
        Text(
            text = "Terakhir diperbarui: $updatedLabel",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted
        )
        TextButton(
            onClick = { runCatching { uriHandler.openUri("https://www.bmkg.go.id/") } },
            contentPadding = PaddingValues(horizontal = 0.dp)
        ) {
            Icon(Icons.Default.Explore, null, tint = colors.skyAccent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Portal Resmi BMKG · bmkg.go.id", color = colors.skyAccent)
        }
    }
}

@Composable
private fun EarthquakeStatusBanner(
    cached: Boolean,
    error: String?,
    loading: Boolean,
    onRetry: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    EarthquakePanel {
        Text(
            text = if (cached) "Menampilkan data tersimpan" else "Data gempa belum tersedia",
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
        Text(
            text = error ?: "Mengambil pembaruan terbaru dari BMKG…",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )
        if (!loading) {
            TextButton(onClick = onRetry, contentPadding = PaddingValues(horizontal = 0.dp)) {
                Text("Coba lagi", color = colors.skyAccent, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun EarthquakeLoadingPanel(message: String) {
    val colors = GoSummitThemeColors.current
    EarthquakePanel {
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = colors.skyAccent,
            trackColor = colors.surfaceInset
        )
        Text(message, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        repeat(3) { idx ->
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (idx == 1) 0.68f else 1f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceInset)
            )
        }
    }
}

@Composable
private fun EarthquakePanel(content: @Composable ColumnScope.() -> Unit) {
    val panelShape = RoundedCornerShape(24.dp)
    Surface(
        shape = panelShape,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = panelShape, tier = LiquidGlassTier.Card)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
private fun EarthquakeNotice(text: String) {
    val colors = GoSummitThemeColors.current
    val shape = RoundedCornerShape(16.dp)
    Surface(
        shape = shape,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = shape,
                tier = LiquidGlassTier.Card,
                tintOverride = colors.infoBg,
                borderOverride = colors.infoBorder,
                elevationOverride = 0.dp
            )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        )
    }
}

@Composable
private fun EarthquakeSectionTitle(text: String) {
    val colors = GoSummitThemeColors.current
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary
    )
}

private fun severityAccentColor(
    severity: EarthquakeSeverity,
    tsunamiStatus: TsunamiStatus
): Color = when {
    tsunamiStatus == TsunamiStatus.TSUNAMI_WARNING || severity == EarthquakeSeverity.MAJOR -> Color(0xFFEF4444)
    severity == EarthquakeSeverity.STRONG -> Color(0xFFF97316)
    severity == EarthquakeSeverity.MODERATE -> Color(0xFFF59E0B)
    severity == EarthquakeSeverity.LIGHT -> Color(0xFF38BDF8)
    else -> Color(0xFF60A5FA)
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

private fun openEarthquakeInMaps(context: Context, earthquake: Earthquake) {
    val lat = earthquake.latitude ?: return
    val lon = earthquake.longitude ?: return
    val label = Uri.encode("Episentrum Gempa M ${earthquake.magnitudeDisplay} - ${earthquake.wilayah}")
    val geoUri = Uri.parse("geo:$lat,$lon?q=$lat,$lon($label)")
    val geoIntent = Intent(Intent.ACTION_VIEW, geoUri)
    try {
        context.startActivity(geoIntent)
    } catch (_: Exception) {
        val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lon")
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
    }
}

private fun shareEarthquake(context: Context, earthquake: Earthquake) {
    val shareText = formatEarthquakeShareText(earthquake)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Info Gempa BMKG M ${earthquake.magnitudeDisplay}")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Bagikan Info Gempa"))
    }
}
