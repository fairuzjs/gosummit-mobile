package com.example.gosummit.feature.admin.ui

import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitModalItem
import com.example.gosummit.core.common.GoSummitDismissButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.LocalGoSummitNotifications
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.feature.admin.viewmodel.AdminMountainUiState
import com.example.gosummit.feature.admin.viewmodel.AdminMountainViewModel
import com.example.gosummit.ui.theme.AlpineEmeraldDark
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.MountainBlueDark
import com.example.gosummit.ui.theme.MountainBluePrimary
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMountainListScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAddMountain: () -> Unit,
    onNavigateToEditMountain: (String) -> Unit,
    onNavigateToMountainSchedules: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminMountainViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = LocalGoSummitNotifications.current
    var deleteReasonInput by remember { mutableStateOf("") }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        val msg = uiState.successMessage ?: uiState.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg, status = if (uiState.successMessage != null) NotificationStatus.Success else NotificationStatus.Error)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Kelola Gunung",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.headerContent,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "${uiState.filteredMountains.size} dari ${uiState.mountains.size} gunung terdaftar",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.headerSubtitle,
                            fontSize = 11.5.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Surface(
                            modifier = Modifier.size(36.dp),
                            shape = CircleShape,
                            color = colors.surfaceElevated,
                            border = BorderStroke(1.dp, colors.border)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = colors.headerContent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                },
                actions = {
                    if (uiState.mountains.isNotEmpty()) {
                        TextButton(
                            onClick = { viewModel.toggleSelectionMode() },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = if (uiState.isSelectionMode) colors.dangerText else colors.skyAccent
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Checklist,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (uiState.isSelectionMode) "Batal" else "Pilih",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    IconButton(
                        onClick = viewModel::loadMountains,
                        enabled = !uiState.isLoading
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = colors.skyAccent,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Muat ulang",
                                tint = colors.headerContent
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.headerBg)
            )
        },
        floatingActionButton = {
            if (!uiState.isSelectionMode) {
                ExtendedFloatingActionButton(
                    onClick = onNavigateToAddMountain,
                    containerColor = colors.primarySolid,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(24.dp),
                    elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 2.dp
                    ),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    text = {
                        Text(
                            text = "Tambah Gunung",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }
                )
            }
        },
        bottomBar = {
            AdminSelectiveBottomBar(
                visible = uiState.isSelectionMode,
                selectedCount = uiState.selectedMountainIds.size,
                itemLabel = "gunung",
                isDeleting = uiState.isDeleting,
                onClearSelection = viewModel::clearSelection,
                onDeleteSelected = {
                    deleteReasonInput = "Penghapusan data gunung terpilih oleh admin"
                    viewModel.confirmDeleteSelectedMountains()
                }
            )
        },
        containerColor = colors.bg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 18.dp,
                    end = 18.dp,
                    top = 12.dp,
                    bottom = 96.dp // Prevents cards from being obscured by FAB
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Operational Summary Metric Banner
                item {
                    MountainStatsBanner(uiState = uiState)
                }

                // 2. Search Bar Pill
                item {
                    MountainSearchPill(
                        query = uiState.searchQuery,
                        onQueryChanged = viewModel::onSearchQueryChanged
                    )
                }

                // 3. Status Filter Tabs (Pill style)
                item {
                    MountainStatusFilterTabs(
                        selectedStatus = uiState.selectedStatus,
                        totalCount = uiState.totalCount,
                        activeCount = uiState.activeCount,
                        inactiveCount = uiState.inactiveCount,
                        onSelectStatus = viewModel::onStatusFilterChanged
                    )
                }

                // 4. Loading or Empty State
                if (uiState.isLoading && uiState.mountains.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = colors.skyAccent)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Memuat data gunung...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                } else if (uiState.filteredMountains.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border)
                        ) {
                            Column(
                                modifier = Modifier.padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .background(colors.infoBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Terrain,
                                        contentDescription = null,
                                        tint = colors.skyAccent,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Tidak Ada Gunung Ditemukan",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (uiState.searchQuery.isNotBlank())
                                        "Tidak ada hasil untuk \"${uiState.searchQuery}\"."
                                    else
                                        "Belum ada gunung yang sesuai filter yang dipilih.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                } else {
                    // 5. Mountain Cards List
                    items(uiState.filteredMountains, key = { it.id }) { mountain ->
                        val activeScheduleCount = uiState.getActiveScheduleCount(mountain)
                        val startingPrice = uiState.getStartingPrice(mountain)

                        AdminMountainCardElevated(
                            mountain = mountain,
                            activeScheduleCount = activeScheduleCount,
                            startingPrice = startingPrice,
                            isSelectionMode = uiState.isSelectionMode,
                            isSelected = mountain.id in uiState.selectedMountainIds,
                            onToggleSelect = { viewModel.toggleMountainSelection(mountain.id) },
                            onEditClick = { onNavigateToEditMountain(mountain.id) },
                            onSchedulesClick = { onNavigateToMountainSchedules(mountain.id) },
                            onToggleStatus = { viewModel.toggleMountainStatus(mountain) },
                            onDeleteClick = {
                                deleteReasonInput = "Dihapus oleh administrator"
                                viewModel.confirmDeleteMountain(mountain)
                            }
                        )
                    }
                }
            }
        }
    }

    // Confirmation Dialog for Selective Mountain Deletion (Single or Selected Items)
    GoSummitModalItem(uiState.mountainsPendingDelete) { targets ->
        val isSingle = targets.size == 1
        val titleText = if (isSingle) {
            "Hapus Gunung ${targets.first().name}?"
        } else {
            "Hapus ${targets.size} Gunung Terpilih?"
        }
        val canConfirm = !uiState.isDeleting && !uiState.isInspectingDelete && !uiState.isDeleteBlocked

        GoSummitConfirmationDialog(
            onDismissRequest = { if (!uiState.isDeleting) viewModel.dismissDeleteDialog() },
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.Delete,
                    tint = colors.dangerText,
                    containerColor = colors.dangerBg,
                    borderColor = colors.dangerBorder
                )
            },
            title = {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isSingle) {
                            "Data gunung yang dipilih akan dinonaktifkan secara aman (soft delete) dan dicatat dalam audit log."
                        } else {
                            "Hanya ${targets.size} gunung yang Anda pilih berikut yang akan dihapus secara aman:"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        fontSize = 13.sp
                    )
                    if (!isSingle) {
                        Text(
                            text = targets.joinToString(", ") { it.name },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                    }
                    if (uiState.isInspectingDelete) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = colors.skyAccent)
                            Text(
                                text = "Memeriksa keterkaitan jadwal & booking...",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    } else {
                        val lines = buildList {
                            add("${uiState.totalAffectedSchedules} jadwal terkait akan ikut ditutup")
                            if (uiState.isDeleteBlocked) {
                                add("${uiState.totalActiveBookingsBlocking} booking aktif masih berjalan pada: ${uiState.blockedMountainNames.joinToString(", ")}")
                                add("Penghapusan diblokir demi integritas data. Batalkan atau selesaikan booking aktif terlebih dahulu.")
                            } else {
                                add("Tidak ada booking aktif yang terganggu")
                                if (uiState.totalPreservedHistoryBookings > 0) {
                                    add("${uiState.totalPreservedHistoryBookings} riwayat booking lama tetap dipertahankan")
                                }
                            }
                        }
                        AdminImpactBox(
                            icon = if (uiState.isDeleteBlocked) Icons.Default.WarningAmber else Icons.Default.Info,
                            title = if (uiState.isDeleteBlocked) "Penghapusan Diblokir" else "Analisis Dampak Penghapusan",
                            lines = lines,
                            isBlockedOrDanger = uiState.isDeleteBlocked,
                            isWarning = !uiState.isDeleteBlocked
                        )
                    }
                    if (!uiState.isDeleteBlocked) {
                        AdminReasonTextField(
                            value = deleteReasonInput,
                            onValueChange = { deleteReasonInput = it },
                            label = "Alasan Penghapusan",
                            placeholder = "Contoh: Jalur ditutup permanen / data duplikat"
                        )
                    }
                }
            },
            confirmButton = {
                GoSummitConfirmButton(
                    onClick = { viewModel.executeDeleteMountain(deleteReasonInput) },
                    enabled = canConfirm,
                    destructive = true
                ) {
                    if (uiState.isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = colors.dangerText
                        )
                    } else {
                        Text(
                            text = if (uiState.isDeleteBlocked) "Tidak Dapat Dihapus" else "Ya, Hapus Data",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            dismissButton = {
                GoSummitDismissButton(
                    onClick = { viewModel.dismissDeleteDialog() },
                    enabled = !uiState.isDeleting
                ) {
                    Text(if (uiState.isDeleteBlocked) "Tutup" else "Batal")
                }
            },
            containerColor = colors.surface
        )
    }
}

/**
 * 1. Operational Summary Banner:
 * High-contrast blue gradient displaying total, active, and inactive counts.
 */
@Composable
private fun MountainStatsBanner(uiState: AdminMountainUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(MountainBlueDark, MountainBluePrimary)))
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Column 1: Total
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${uiState.totalCount}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "Total Gunung",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFBFDBFE),
                        fontSize = 11.sp
                    )
                }

                // Vertical Divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(Color.White.copy(alpha = 0.2f))
                )

                // Column 2: Jalur Buka
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF6EE7B7))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${uiState.activeCount}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF6EE7B7),
                            fontSize = 20.sp
                        )
                    }
                    Text(
                        text = "Jalur Terbuka",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFBFDBFE),
                        fontSize = 11.sp
                    )
                }

                // Vertical Divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(Color.White.copy(alpha = 0.2f))
                )

                // Column 3: Jalur Tutup
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFCA5A5))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${uiState.inactiveCount}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFCA5A5),
                            fontSize = 20.sp
                        )
                    }
                    Text(
                        text = "Jalur Ditutup",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFBFDBFE),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

/**
 * 2. Search Pill:
 * Sleek modern search pill matching the user's dashboard standards.
 */
@Composable
private fun MountainSearchPill(
    query: String,
    onQueryChanged: (String) -> Unit
) {
    val colors = GoSummitThemeColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChanged,
            placeholder = {
                Text(
                    text = "Cari nama gunung, lokasi, provinsi...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMuted,
                    fontSize = 13.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(19.dp)
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChanged("") },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Hapus",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                cursorColor = colors.skyAccent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        )
    }
}

/**
 * 3. Status Filter Tabs:
 * Circular capsule pill tabs with item counts.
 */
@Composable
private fun MountainStatusFilterTabs(
    selectedStatus: String,
    totalCount: Int,
    activeCount: Int,
    inactiveCount: Int,
    onSelectStatus: (String) -> Unit
) {
    val colors = GoSummitThemeColors.current
    val items = listOf(
        Triple("Semua", "Semua ($totalCount)", null),
        Triple("active", "Buka ($activeCount)", colors.emerald),
        Triple("inactive", "Tutup ($inactiveCount)", colors.dangerText)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (key, label, dotColor) ->
            val isSelected = selectedStatus == key
            Surface(
                shape = CircleShape,
                color = if (isSelected) colors.primarySolid else colors.surface,
                border = BorderStroke(1.dp, if (isSelected) colors.primarySolid else colors.border),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSelectStatus(key) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (dotColor != null && !isSelected) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else colors.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/**
 * 4. Redesigned Administrative Mountain Card:
 * Premium aesthetic with photo thumbnail, live status pill, schedule count, and separated action buttons.
 */
@Composable
private fun AdminMountainCardElevated(
    mountain: Mountain,
    activeScheduleCount: Int,
    startingPrice: Double?,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onEditClick: () -> Unit,
    onSchedulesClick: () -> Unit,
    onToggleStatus: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val isActive = mountain.status == "active"
    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isSelectionMode) {
                    Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onToggleSelect)
                } else Modifier
            ),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(
            width = if (isSelected) 1.8.dp else 1.dp,
            color = if (isSelected) colors.skyAccent else colors.border
        ),
        shadowElevation = if (colors.isDark) 0.dp else 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Section: Thumbnail + Mountain Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (isSelectionMode) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onToggleSelect() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = colors.skyAccent,
                            checkmarkColor = Color.White
                        ),
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
                // Photo Thumbnail with Difficulty Overlay Badge
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceInset)
                ) {
                    val imageUrl = mountain.images.firstOrNull().orEmpty()
                    if (imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = mountain.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Terrain,
                                contentDescription = null,
                                tint = colors.skyAccent,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    // Difficulty Badge Overlay at bottom-left of image
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF0F172A).copy(alpha = 0.78f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = mountain.difficulty,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Info Column
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    // Row 1: Title + Recommended Star + Live Status Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = mountain.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (mountain.isRecommended || mountain.isPopular) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Rekomendasi",
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        // Live Status Pill
                        val pillBg = if (isActive) colors.emeraldBg else colors.dangerBg
                        val pillColor = if (isActive) colors.emeraldText else colors.dangerText
                        val pillDot = if (isActive) colors.emerald else colors.dangerText
                        val pillText = if (isActive) "Jalur Buka" else "Jalur Tutup"

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = pillBg,
                            modifier = Modifier.padding(start = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(pillDot)
                                )
                                Text(
                                    text = pillText,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = pillColor
                                )
                            }
                        }
                    }

                    // Row 2: Location & Elevation
                    Text(
                        text = "📍 ${mountain.province.ifBlank { mountain.location }} · ${mountain.elevationMeters} mdpl",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    // Row 3: Operational Tags (Active Schedules & Starting Price)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Schedules Tag
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (activeScheduleCount > 0) colors.infoBg else colors.surfaceSubtle,
                            modifier = if (!isSelectionMode) {
                                Modifier.clickable { onSchedulesClick() }
                            } else {
                                Modifier
                            }
                        ) {
                            Text(
                                text = if (activeScheduleCount > 0) "📅 $activeScheduleCount Jadwal" else "📅 0 Jadwal",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (activeScheduleCount > 0) colors.skyAccent else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }

                        // Starting Price Tag (if available)
                        if (startingPrice != null && startingPrice > 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.surfaceInset,
                                border = BorderStroke(1.dp, colors.border)
                            ) {
                                Text(
                                    text = currencyFormatter.format(startingPrice),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Divider
            HorizontalDivider(color = colors.border)

            // Bottom Section: Quick Status Toggle + Action Buttons Group
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceInset)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Quick Toggle Switch
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Switch(
                        checked = isActive,
                        onCheckedChange = { onToggleStatus() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AlpineEmeraldDark,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = colors.border
                        ),
                        modifier = Modifier.size(width = 38.dp, height = 24.dp)
                    )
                    Text(
                        text = if (isActive) "Buka Jalur" else "Tutup Jalur",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isActive) colors.emeraldText else colors.dangerText,
                        fontSize = 11.5.sp
                    )
                }

                // Right: Action Buttons Group (Jadwal Pill, Edit, Delete)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Tombol Jadwal (Pill with label)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.infoBg,
                        border = BorderStroke(1.dp, colors.infoBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSchedulesClick() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = colors.skyAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Jadwal",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.skyAccent
                            )
                        }
                    }

                    // Tombol Edit (Neutral surface)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.surfaceElevated,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onEditClick() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Gunung",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // Tombol Hapus (Soft Red surface)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.dangerBg,
                        border = BorderStroke(1.dp, colors.dangerBorder),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onDeleteClick() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Gunung",
                                tint = colors.dangerText,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
