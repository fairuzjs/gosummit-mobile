package com.example.gosummit.feature.explore.ui

import com.example.gosummit.core.common.GoSummitNotificationLayer
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.AnimatedCounterText
import com.example.gosummit.core.common.EmptyStateView
import com.example.gosummit.core.common.ErrorStateView
import com.example.gosummit.core.common.ExploreShimmerList
import com.example.gosummit.core.common.GoSummitPrimaryButton
import com.example.gosummit.core.common.InteractiveSearchBar
import com.example.gosummit.core.common.Resource
import com.example.gosummit.core.common.pressScale
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.feature.explore.ui.components.MountainCard
import com.example.gosummit.feature.explore.ui.components.MountainHorizontalCard
import com.example.gosummit.feature.explore.viewmodel.ExploreViewModel
import com.example.gosummit.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    onNavigateToMountainDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    isSharedHeroSourceActive: Boolean = true,
    viewModel: ExploreViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val provinceRowState = rememberLazyListState()
    val cardListState = rememberLazyListState()
    val compactListState = rememberLazyListState()
    var previousCompactView by remember { mutableStateOf(uiState.isCompactView) }
    val colors = GoSummitThemeColors.current

    LaunchedEffect(uiState.isCompactView) {
        if (previousCompactView != uiState.isCompactView) {
            val targetIndex = if (uiState.isCompactView) {
                cardListState.firstVisibleItemIndex
            } else {
                compactListState.firstVisibleItemIndex
            }
            if (uiState.isCompactView) {
                compactListState.scrollToItem(targetIndex)
            } else {
                cardListState.scrollToItem(targetIndex)
            }
            previousCompactView = uiState.isCompactView
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Jelajahi Gunung",
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 20.sp
                    )
                },
                actions = {
                    // View Toggle (Card Mode vs Compact List Mode)
                    val viewToggleInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = viewModel::toggleViewMode,
                        interactionSource = viewToggleInteraction,
                        modifier = Modifier.pressScale(
                            interactionSource = viewToggleInteraction,
                            pressedScale = 0.90f
                        )
                    ) {
                        AnimatedContent(
                            targetState = uiState.isCompactView,
                            transitionSpec = {
                                (fadeIn(animationSpec = tween(durationMillis = 180)) +
                                    scaleIn(
                                        initialScale = 0.72f,
                                        animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
                                    )) togetherWith
                                    (fadeOut(animationSpec = tween(durationMillis = 140)) +
                                        scaleOut(
                                            targetScale = 0.72f,
                                            animationSpec = tween(durationMillis = 140)
                                        ))
                            },
                            label = "explore_view_toggle_icon"
                        ) { compactMode ->
                            Icon(
                                imageVector = if (compactMode) Icons.Default.ViewAgenda else Icons.AutoMirrored.Filled.ViewList,
                                contentDescription = "Ganti Tampilan",
                                tint = colors.skyAccent
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // ==========================================
            // 1. MODERN INTERACTIVE PILL SEARCH BAR
            // ==========================================
            InteractiveSearchBar(
                query = uiState.searchQuery,
                onQueryChange = viewModel::onSearchQueryChanged,
                placeholder = "Cari nama gunung, jalur, lokasi...",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(28.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                textFontFamily = null,
                textSize = 13.sp,
                unfocusedIconTint = colors.skyAccent
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ==========================================
            // 2. QUICK PROVINCE CHIPS (SINGLE HORIZONTAL ROW)
            // ==========================================
            LazyRow(
                state = provinceRowState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = viewModel.provinces,
                    key = { it },
                    contentType = { "province_chip" }
                ) { province ->
                    val isSelected = uiState.selectedProvince == province
                    val chipInteraction = remember { MutableInteractionSource() }
                    val chipBg by animateColorAsState(
                        targetValue = if (isSelected) colors.primarySolid else colors.surface,
                        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                        label = "province_chip_bg"
                    )
                    val chipBorder by animateColorAsState(
                        targetValue = if (isSelected) colors.primarySolid else colors.border,
                        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                        label = "province_chip_border"
                    )
                    val chipTextColor by animateColorAsState(
                        targetValue = if (isSelected) Color.White else colors.textSecondary,
                        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                        label = "province_chip_text"
                    )

                    Box(
                        modifier = Modifier
                            .pressScale(interactionSource = chipInteraction, pressedScale = 0.95f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(chipBg)
                            .border(
                                width = 1.dp,
                                color = chipBorder,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable(
                                interactionSource = chipInteraction,
                                indication = LocalIndication.current
                            ) { viewModel.onProvinceSelected(province) }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = province,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = chipTextColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ==========================================
            // 3. FILTER STRIP (ANIMATED COUNTER & MODAL TRIGGER)
            // ==========================================
            val currentMountainList = (uiState.mountainsResult as? Resource.Success<List<Mountain>>)?.data ?: emptyList()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedContent(
                    targetState = uiState.mountainsResult is Resource.Success,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(durationMillis = 180)) togetherWith
                            fadeOut(animationSpec = tween(durationMillis = 140))
                    },
                    label = "explore_header_count_state"
                ) { isSuccess ->
                    if (isSuccess) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Menampilkan ",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                            AnimatedCounterText(
                                count = currentMountainList.size,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.skyAccent,
                                fontSize = 12.sp,
                                label = "explore_mountain_count"
                            )
                            Text(
                                text = " Gunung",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        Text(
                            text = "Memuat destinasi...",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                // Filter & Sort Button (Opens Bottom Sheet)
                val filterBtnInteraction = remember { MutableInteractionSource() }
                val hasActiveFilters = uiState.activeFilterCount > 0
                val filterBtnBg by animateColorAsState(
                    targetValue = if (hasActiveFilters) colors.infoBg else colors.surface,
                    animationSpec = tween(durationMillis = 180),
                    label = "explore_filter_btn_bg"
                )
                val filterBtnBorderColor by animateColorAsState(
                    targetValue = if (hasActiveFilters) colors.skyAccent else colors.border,
                    animationSpec = tween(durationMillis = 180),
                    label = "explore_filter_btn_border"
                )
                val filterBtnBorderWidth by animateDpAsState(
                    targetValue = if (hasActiveFilters) 1.25.dp else 1.dp,
                    animationSpec = tween(durationMillis = 180),
                    label = "explore_filter_btn_border_width"
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = filterBtnBg,
                    border = BorderStroke(filterBtnBorderWidth, filterBtnBorderColor),
                    modifier = Modifier
                        .pressScale(interactionSource = filterBtnInteraction)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = filterBtnInteraction,
                            indication = LocalIndication.current
                        ) { viewModel.setFilterSheetVisible(true) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Filter & Urutkan",
                            tint = colors.skyAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        AnimatedContent(
                            targetState = hasActiveFilters,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(160)) togetherWith fadeOut(animationSpec = tween(120))
                            },
                            label = "explore_filter_btn_label"
                        ) { active ->
                            if (active) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Filter (",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.skyAccent,
                                        fontSize = 11.sp
                                    )
                                    AnimatedCounterText(
                                        count = uiState.activeFilterCount,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.skyAccent,
                                        fontSize = 11.sp,
                                        label = "explore_active_filter_count"
                                    )
                                    Text(
                                        text = ")",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.skyAccent,
                                        fontSize = 11.sp
                                    )
                                }
                            } else {
                                Text(
                                    text = "Filter & Urutkan",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.skyAccent,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ==========================================
            // 4. MOUNTAINS CONTENT LIST
            // ==========================================
            val res = uiState.mountainsResult
            val exploreStateKey = when (res) {
                is Resource.Loading -> "loading"
                is Resource.Success -> if (res.data.isEmpty()) "empty" else "content"
                is Resource.Error -> "error"
                else -> "idle"
            }

            AnimatedContent(
                targetState = exploreStateKey,
                transitionSpec = {
                    fadeIn(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) togetherWith
                        fadeOut(animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing))
                },
                label = "explore_content_state",
                modifier = Modifier.fillMaxSize()
            ) { stateKey ->
                when (stateKey) {
                    "loading" -> {
                        ExploreShimmerList(isCompactView = uiState.isCompactView)
                    }
                    "empty" -> {
                        EmptyStateView(
                            title = "Gunung Tidak Ditemukan",
                            message = "Tidak ada gunung yang sesuai dengan pencarian atau filter Anda. Silakan coba kata kunci lain atau reset filter.",
                            actionButtonText = "Reset Semua Filter",
                            onActionClick = viewModel::resetAllFilters
                        )
                    }
                    "content" -> {
                        val mountainList: List<Mountain> = (res as? Resource.Success<List<Mountain>>)?.data.orEmpty()
                        AnimatedContent(
                            targetState = uiState.isCompactView,
                            transitionSpec = {
                                (fadeIn(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)) +
                                    scaleIn(
                                        initialScale = 0.97f,
                                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                                    )) togetherWith
                                    (fadeOut(animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)) +
                                        scaleOut(
                                            targetScale = 0.98f,
                                            animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                                        ))
                            },
                            label = "explore_card_compact_crossfade",
                            modifier = Modifier.fillMaxSize()
                        ) { compactMode ->
                            if (compactMode) {
                                LazyColumn(
                                    state = compactListState,
                                    contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 100.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    items(
                                        items = mountainList,
                                        key = { it.id },
                                        contentType = { "mountain_horizontal_card" }
                                    ) { mountain ->
                                        MountainHorizontalCard(
                                            mountain = mountain,
                                            rating = uiState.getRatingForMountain(mountain),
                                            reviewCount = uiState.getReviewCountForMountain(mountain),
                                            price = uiState.getPriceForMountain(mountain),
                                            heroTag = "explore_compact_${mountain.id}",
                                            isSharedElementEnabled = isSharedHeroSourceActive,
                                            modifier = Modifier.animateItem(
                                                fadeInSpec = tween(durationMillis = 200),
                                                placementSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                                fadeOutSpec = tween(durationMillis = 150)
                                            ),
                                            onClick = { onNavigateToMountainDetail(mountain.id) }
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    state = cardListState,
                                    contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 100.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    items(
                                        items = mountainList,
                                        key = { it.id },
                                        contentType = { "mountain_card" }
                                    ) { mountain ->
                                        MountainCard(
                                            mountain = mountain,
                                            rating = uiState.getRatingForMountain(mountain),
                                            reviewCount = uiState.getReviewCountForMountain(mountain),
                                            price = uiState.getPriceForMountain(mountain),
                                            heroTag = "explore_card_${mountain.id}",
                                            isSharedElementEnabled = isSharedHeroSourceActive,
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
                        }
                    }
                    "error" -> {
                        val errorMessage = (res as? Resource.Error)?.message ?: "Gagal memuat data gunung."
                        ErrorStateView(
                            message = errorMessage,
                            onRetryClick = { viewModel.loadMountains() }
                        )
                    }
                }
            }
        }
    }

    // ==========================================
    // 5. MODAL BOTTOM SHEET: FILTER & URUTKAN
    // ==========================================
    if (uiState.isFilterSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.setFilterSheetVisible(false) },
            sheetState = sheetState,
            containerColor = colors.surface,
            contentColor = colors.textPrimary,
            dragHandle = { BottomSheetDefaults.DragHandle(color = colors.textMuted.copy(alpha = 0.5f)) }
        ) {
        GoSummitNotificationLayer()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Sheet
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filter & Urutkan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    TextButton(onClick = viewModel::resetAllFilters) {
                        Text(
                            text = "Reset Semua",
                            color = colors.dangerText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.border)

                // SECTION 1: URUTKAN BERDASARKAN
                Text(
                    text = "Urutkan Berdasarkan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    viewModel.sortOptions.forEach { option ->
                        val isSelected = uiState.sortBy == option
                        val sortRowBg by animateColorAsState(
                            targetValue = if (isSelected) colors.infoBg else Color.Transparent,
                            animationSpec = tween(durationMillis = 180),
                            label = "explore_sort_row_bg"
                        )
                        val sortTextColor by animateColorAsState(
                            targetValue = if (isSelected) colors.skyAccent else colors.textPrimary,
                            animationSpec = tween(durationMillis = 180),
                            label = "explore_sort_text_color"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(sortRowBg)
                                .clickable { viewModel.onSortOptionSelected(option) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = option.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = sortTextColor
                            )
                            RadioButton(
                                selected = isSelected,
                                onClick = { viewModel.onSortOptionSelected(option) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = colors.primarySolid,
                                    unselectedColor = colors.textMuted
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // SECTION 2: PROVINSI
                Text(
                    text = "Provinsi",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(
                        items = viewModel.provinces,
                        key = { it },
                        contentType = { "sheet_filter_chip" }
                    ) { prov ->
                        val isSelected = uiState.selectedProvince == prov
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.onProvinceSelected(prov) },
                            label = { Text(prov, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = colors.surfaceInset,
                                labelColor = colors.textSecondary,
                                selectedContainerColor = colors.primarySolid,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = colors.border,
                                selectedBorderColor = colors.primarySolid
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // SECTION 3: TINGKAT KESULITAN
                Text(
                    text = "Tingkat Kesulitan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(
                        items = viewModel.difficulties,
                        key = { it },
                        contentType = { "sheet_filter_chip" }
                    ) { diff ->
                        val isSelected = uiState.selectedDifficulty == diff
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.onDifficultySelected(diff) },
                            label = { Text(diff, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = colors.surfaceInset,
                                labelColor = colors.textSecondary,
                                selectedContainerColor = colors.primarySolid,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = colors.border,
                                selectedBorderColor = colors.primarySolid
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // APPLY BUTTON
                GoSummitPrimaryButton(
                    text = "Terapkan Filter",
                    onClick = { viewModel.setFilterSheetVisible(false) }
                )
            }
        }
    }
}
