package com.example.gosummit.feature.news.ui

import com.example.gosummit.core.common.LocalGoSummitNotifications
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.gosummit.domain.model.MountainNews
import com.example.gosummit.domain.model.STATIC_MOUNTAIN_NEWS
import com.example.gosummit.feature.news.NewsBookmarkManager
import com.example.gosummit.ui.theme.*
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

private val ForestEmerald = Color(0xFF059669)
private val ForestEmeraldDark = Color(0xFF047857)
private val ForestEmeraldLight = Color(0xFFECFDF5)
private val AlertAmberBg = Color(0xFFFEF3C7)
private val AlertAmberBorder = Color(0xFFFDE68A)
private val AlertAmberText = Color(0xFF92400E)
private val AlertAmberIcon = Color(0xFFD97706)

private fun getCategoryBadgeColors(category: String, colors: GoSummitColors): Pair<Color, Color> {
    return when (category.lowercase()) {
        "regulasi" -> Pair(colors.purpleBg, colors.purpleText)
        "info jalur" -> Pair(colors.emeraldBg, colors.emeraldText)
        "cuaca" -> Pair(colors.infoBg, colors.infoText)
        "tips & gear" -> Pair(colors.warningBg, colors.warningText)
        else -> Pair(colors.surfaceInset, colors.textSecondary)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsFeedScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (String) -> Unit
) {
    val colors = GoSummitThemeColors.current
    val context = LocalContext.current
    val notifications = LocalGoSummitNotifications.current
    LaunchedEffect(Unit) {
        NewsBookmarkManager.init(context)
    }

    val bookmarkedIds by NewsBookmarkManager.bookmarksFlow.collectAsState()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategoryFilter by rememberSaveable { mutableStateOf("Semua") }
    var showBookmarksOnly by rememberSaveable { mutableStateOf(false) }

    val filterCategories = listOf("Semua", "🚧 Info Jalur", "🌧️ Cuaca", "📋 Regulasi", "⛺ Tips & Gear")

    val filteredNews = remember(searchQuery, selectedCategoryFilter, showBookmarksOnly, bookmarkedIds) {
        STATIC_MOUNTAIN_NEWS.filter { news ->
            val matchesBookmark = !showBookmarksOnly || bookmarkedIds.contains(news.id)

            val matchesCategory = when (selectedCategoryFilter) {
                "Semua" -> true
                "🚧 Info Jalur" -> news.category.equals("Info Jalur", ignoreCase = true)
                "🌧️ Cuaca" -> news.category.equals("Cuaca", ignoreCase = true)
                "📋 Regulasi" -> news.category.equals("Regulasi", ignoreCase = true)
                "⛺ Tips & Gear" -> news.category.equals("Tips & Gear", ignoreCase = true)
                else -> news.category.contains(selectedCategoryFilter, ignoreCase = true)
            }

            val query = searchQuery.trim().lowercase()
            val matchesSearch = query.isEmpty() ||
                    news.title.lowercase().contains(query) ||
                    news.mountainName.lowercase().contains(query) ||
                    news.category.lowercase().contains(query) ||
                    news.verifiedSource.lowercase().contains(query)

            matchesBookmark && matchesCategory && matchesSearch
        }
    }

    val isDefaultView = searchQuery.isBlank() && selectedCategoryFilter == "Semua" && !showBookmarksOnly
    val headlineItem = if (isDefaultView) filteredNews.firstOrNull { it.isHeadline } ?: filteredNews.firstOrNull() else null
    val compactListItems = if (isDefaultView && headlineItem != null) {
        filteredNews.filter { it.id != headlineItem.id }
    } else {
        filteredNews
    }

    val newsHazeState = rememberHazeState()
    val headerShape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(),
        containerColor = Color.Transparent,
        topBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(
                        shape = headerShape,
                        tier = LiquidGlassTier.FloatingChrome,
                        enableLiveBlur = true,
                        hazeState = newsHazeState,
                        elevationOverride = 8.dp
                    ),
                shape = headerShape,
                color = Color.Transparent
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    // Header Bar with Back Button, Title, LIVE Badge, and Bookmark Filter Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onNavigateBack,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = colors.headerContent
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Kabar Gunung",
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.headerContent
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    // LIVE Badge
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.emeraldBg,
                                        border = BorderStroke(0.5.dp, colors.emeraldBorder)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.emerald)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "LIVE",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.emeraldText
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "Informasi resmi & kondisi terkini jalur pendakian",
                                    fontSize = 11.sp,
                                    color = colors.headerSubtitle
                                )
                            }
                        }

                        // Bookmark Filter Icon Button
                        FilledTonalIconButton(
                            onClick = {
                                showBookmarksOnly = !showBookmarksOnly
                                val message = if (showBookmarksOnly) "Menampilkan berita tersimpan" else "Menampilkan semua berita"
                                notifications.show(message)
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (showBookmarksOnly) colors.emeraldBg else colors.surfaceInset,
                                contentColor = if (showBookmarksOnly) colors.emeraldText else colors.textSecondary
                            ),
                            modifier = Modifier
                                .size(40.dp)
                                .border(
                                    width = 1.dp,
                                    color = if (showBookmarksOnly) colors.emeraldBorder else colors.border,
                                    shape = RoundedCornerShape(10.dp)
                                )
                        ) {
                            Icon(
                                imageVector = if (showBookmarksOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Tersimpan",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        placeholder = {
                            Text(
                                text = "Cari info Sumbing, Merbabu, cuaca...",
                                color = colors.textMuted,
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Hapus pencarian",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.surfaceElevated,
                            unfocusedContainerColor = colors.surfaceInset,
                            focusedBorderColor = colors.emerald,
                            unfocusedBorderColor = colors.border,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            cursorColor = colors.emerald
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Horizontal Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filterCategories.forEach { category ->
                            val isSelected = selectedCategoryFilter == category
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategoryFilter = category },
                                label = {
                                    Text(
                                        text = category,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                shape = RoundedCornerShape(20.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AlpineEmeraldDark,
                                    selectedLabelColor = Color.White,
                                    containerColor = colors.surface,
                                    labelColor = colors.textPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = colors.border,
                                    selectedBorderColor = AlpineEmeraldDark
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = newsHazeState)
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Flash Alert Banner
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.warningBg,
                    border = BorderStroke(1.dp, colors.warningBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Peringatan",
                            tint = colors.warningText,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "PERINGATAN CUACA GUNUNG: Potensi angin kencang di puncak G. Sumbing & Sindoro sore ini",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.warningText,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Headline Card (Sorotan Utama)
            if (headlineItem != null) {
                item {
                    val isBookmarked = bookmarkedIds.contains(headlineItem.id)
                    HeadlineNewsCard(
                        news = headlineItem,
                        isBookmarked = isBookmarked,
                        onToggleBookmark = {
                            val saved = NewsBookmarkManager.toggleBookmark(context, headlineItem.id)
                            notifications.show(if (saved) "Kabar disimpan ke bookmark" else "Dihapus dari bookmark")
                        },
                        onClick = { onNavigateToDetail(headlineItem.id) }
                    )
                }
            }

            // Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val headerTitle = when {
                        showBookmarksOnly -> "BERITA TERSIMPAN"
                        searchQuery.isNotBlank() -> "HASIL PENCARIAN"
                        selectedCategoryFilter != "Semua" -> "KATEGORI: ${selectedCategoryFilter.replace(Regex("[^A-Za-z &]"), "").trim().uppercase()}"
                        else -> "TERBARU HARI INI"
                    }
                    Text(
                        text = headerTitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textSecondary,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "${compactListItems.size + (if (headlineItem != null) 1 else 0)} Berita",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.emeraldText
                    )
                }
            }

            // Compact Cards List
            if (compactListItems.isEmpty() && headlineItem == null) {
                item {
                    EmptyNewsState(
                        isBookmarkOnly = showBookmarksOnly,
                        onResetFilters = {
                            searchQuery = ""
                            selectedCategoryFilter = "Semua"
                            showBookmarksOnly = false
                        }
                    )
                }
            } else {
                items(compactListItems, key = { it.id }) { news ->
                    val isBookmarked = bookmarkedIds.contains(news.id)
                    CompactNewsCard(
                        news = news,
                        isBookmarked = isBookmarked,
                        onToggleBookmark = {
                            val saved = NewsBookmarkManager.toggleBookmark(context, news.id)
                            notifications.show(if (saved) "Kabar disimpan ke bookmark" else "Dihapus dari bookmark")
                        },
                        onClick = { onNavigateToDetail(news.id) }
                    )
                }
            }
        }
    }
}

/**
 * Headline News Card (Sorotan Utama)
 * Requirements:
 * - 144dp banner image height with overlay badges: "SOROTAN UTAMA", bookmark button, mountain name, & read duration.
 * - Lower body: Category badge, release time, 2-line title (max 2 lines, no description), verified source with green checkmark, and "Baca →".
 */
@Composable
private fun HeadlineNewsCard(
    news: MountainNews,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val (badgeBg, badgeTextColor) = getCategoryBadgeColors(news.category, colors)

    val cardShape = RoundedCornerShape(16.dp)
    Surface(
        shape = cardShape,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = cardShape, tier = LiquidGlassTier.Card)
            .clickable(onClick = onClick)
    ) {
        Column {
            // Banner Image with Overlays
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
            ) {
                AsyncImage(
                    model = news.imageUrl,
                    contentDescription = news.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Top Gradient Scrim
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent)
                            )
                        )
                )

                // Bottom Gradient Scrim for text readability
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                            )
                        )
                )

                // Top Row: "SOROTAN UTAMA" badge & Bookmark button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = AlpineEmeraldDark
                    ) {
                        Text(
                            text = "SOROTAN UTAMA",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            letterSpacing = 0.5.sp
                        )
                    }

                    // Bookmark Button
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.45f),
                        modifier = Modifier
                            .size(32.dp)
                            .clickable(onClick = onToggleBookmark)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Simpan",
                                tint = if (isBookmarked) Color(0xFF34D399) else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Bottom Row over image: Mountain Name & Read Duration
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Terrain,
                            contentDescription = null,
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = news.mountainName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }

                    Text(
                        text = "${news.readTimeMinutes} mnt baca",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            // Lower Card Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // Category & Release Time Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeBg
                    ) {
                        Text(
                            text = news.category,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeTextColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = news.releaseTime,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = colors.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Title: Bold, strictly 2 lines max, without narrative description
                Text(
                    text = news.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 21.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Row: Verified Official Source + "Baca →"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.emeraldBg,
                            modifier = Modifier.size(17.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Terverifikasi",
                                    tint = colors.emeraldText,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = news.verifiedSource,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = "Baca →",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.emeraldText
                    )
                }
            }
        }
    }
}

/**
 * Compact News Card (Horizontal Layout)
 * Requirements:
 * - Left column: Category Badge + Dot + Mountain Name, Title (max 2 lines, no description), Verified Source + Release Time.
 * - Right column: Rounded-Square Thumbnail (74x74px, radius 16px) with bookmark icon overlay.
 */
@Composable
private fun CompactNewsCard(
    news: MountainNews,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val (badgeBg, badgeTextColor) = getCategoryBadgeColors(news.category, colors)

    val cardShape = RoundedCornerShape(16.dp)
    Surface(
        shape = cardShape,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = cardShape, tier = LiquidGlassTier.Card)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Column: Category, Mountain, Title, Source, Release Time
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                // Category + Dot + Mountain Tag
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeBg
                    ) {
                        Text(
                            text = news.category,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeTextColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                        )
                    }

                    Text(
                        text = " • ",
                        fontSize = 11.sp,
                        color = colors.textMuted,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = news.mountainName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.emeraldText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Title: strictly 2 lines max, no description
                Text(
                    text = news.title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.5.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Bottom row: Verified Check + Source Name + Release Time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Terverifikasi",
                            tint = colors.emeraldText,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = news.verifiedSource,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = news.releaseTime,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = colors.textSecondary
                    )
                }
            }

            // Right Column: Rounded Square Thumbnail 74x74dp with 16dp radius + Bookmark overlay
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                AsyncImage(
                    model = news.imageUrl,
                    contentDescription = news.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Bookmark icon overlay at top right of thumbnail
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.45f),
                    modifier = Modifier
                        .padding(4.dp)
                        .size(24.dp)
                        .align(Alignment.TopEnd)
                        .clickable(onClick = onToggleBookmark)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) Color(0xFF34D399) else Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Clean Empty State when search or filter returns no results.
 */
@Composable
private fun EmptyNewsState(
    isBookmarkOnly: Boolean,
    onResetFilters: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = colors.emeraldBg,
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isBookmarkOnly) Icons.Default.BookmarkBorder else Icons.Default.Campaign,
                    contentDescription = null,
                    tint = colors.emeraldText,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = if (isBookmarkOnly) "Belum Ada Berita Tersimpan" else "Berita Tidak Ditemukan",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isBookmarkOnly) {
                "Sentuh ikon bookmark pada kartu berita untuk menyimpannya ke daftar bacaanmu."
            } else {
                "Tidak ada kabar pendakian yang cocok dengan kata kunci atau filter saat ini."
            },
            fontSize = 12.5.sp,
            color = colors.textSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onResetFilters,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, colors.emeraldBorder)
        ) {
            Text(
                text = "Tampilkan Semua Berita",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colors.emeraldText
            )
        }
    }
}

