package com.example.gosummit.feature.admin.ui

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
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gosummit.core.common.GoSummitNotificationLayer
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.domain.model.AdminConstants
import com.example.gosummit.domain.model.UserProfile
import com.example.gosummit.feature.admin.viewmodel.AdminUserListUiState
import com.example.gosummit.feature.admin.viewmodel.AdminUserViewModel
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.MountainBlueDark
import com.example.gosummit.ui.theme.MountainBluePrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUserListScreen(
    onNavigateBack: () -> Unit,
    onNavigateToUserDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminUserViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val state by viewModel.listState.collectAsState()
    val notifications = LocalGoSummitNotifications.current

    LaunchedEffect(state.errorMessage, state.successMessage) {
        val msg = state.successMessage ?: state.errorMessage
        if (msg != null) {
            notifications.showSnackbar(
                message = msg,
                status = if (state.successMessage != null) NotificationStatus.Success else NotificationStatus.Error
            )
            viewModel.clearListFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.bg,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Akun Pengguna",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.headerContent,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "${state.filteredUsers.size} dari ${state.users.size} akun terdaftar",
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
                    IconButton(onClick = viewModel::openAuditSheet) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Audit log admin",
                            tint = colors.headerContent
                        )
                    }
                    IconButton(
                        onClick = viewModel::loadUsers,
                        enabled = !state.isLoading
                    ) {
                        if (state.isLoading) {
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
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                UserStatsBanner(state = state)
            }

            item {
                UserSearchBar(
                    query = state.searchQuery,
                    onQueryChanged = viewModel::onSearchQueryChanged
                )
            }

            item {
                UserFilterTabs(
                    state = state,
                    onSelectFilter = viewModel::onFilterChanged
                )
            }

            if (state.isLoading && state.users.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = colors.skyAccent)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Memuat daftar akun pengguna...",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            } else if (state.errorMessage != null && state.users.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = colors.dangerText,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Gagal Memuat Akun",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = state.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = viewModel::loadUsers,
                                colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Coba Lagi", color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            } else if (state.filteredUsers.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(colors.infoBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ManageAccounts,
                                    contentDescription = null,
                                    tint = colors.skyAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Tidak Ada Akun Ditemukan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (state.searchQuery.isNotBlank()) {
                                    "Tidak ada akun yang cocok dengan \"${state.searchQuery}\"."
                                } else {
                                    "Belum ada akun pengguna untuk kategori filter ini."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(state.filteredUsers, key = { it.uid }) { user ->
                    AdminUserCard(
                        user = user,
                        isSelf = user.uid == state.currentAdminUid,
                        onClick = { onNavigateToUserDetail(user.uid) }
                    )
                }
            }
        }
    }

    if (state.isAuditSheetOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = viewModel::closeAuditSheet,
            sheetState = sheetState,
            containerColor = colors.surface
        ) {
            GoSummitNotificationLayer()
            AdminAuditLogSheetContent(
                logs = state.auditLogs,
                isLoading = state.isLoadingAudit,
                onDismiss = viewModel::closeAuditSheet
            )
        }
    }
}

@Composable
private fun UserStatsBanner(state: AdminUserListUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(MountainBlueDark, MountainBluePrimary)))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                UserMetricColumn(
                    value = "${state.totalCount}",
                    label = "Total Akun",
                    valueColor = Color.White,
                    modifier = Modifier.weight(1f)
                )
                VerticalBannerDivider()
                UserMetricColumn(
                    value = "${state.activeCount}",
                    label = "Aktif",
                    valueColor = Color(0xFF6EE7B7),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                )
                VerticalBannerDivider()
                UserMetricColumn(
                    value = "${state.bannedCount}",
                    label = "Dibanned",
                    valueColor = Color(0xFFFCA5A5),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                )
                VerticalBannerDivider()
                UserMetricColumn(
                    value = "${state.deletedCount}",
                    label = "Dihapus",
                    valueColor = Color(0xFFCBD5E1),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun UserMetricColumn(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            fontSize = 19.sp
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFBFDBFE),
            fontSize = 10.5.sp
        )
    }
}

@Composable
private fun VerticalBannerDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(28.dp)
            .background(Color.White.copy(alpha = 0.2f))
    )
}

@Composable
private fun UserSearchBar(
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
                    text = "Cari nama lengkap, email, no. HP, atau UID...",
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

@Composable
private fun UserFilterTabs(
    state: AdminUserListUiState,
    onSelectFilter: (String) -> Unit
) {
    val colors = GoSummitThemeColors.current
    val counts = mapOf(
        "all" to state.totalCount,
        "active" to state.activeCount,
        "banned" to state.bannedCount,
        "deleted" to state.deletedCount,
        "basecamp_manager" to state.basecampCount,
        "admin" to state.adminCount
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AdminConstants.USER_STATUS_FILTERS.forEach { (key, label) ->
            val isSelected = state.selectedFilter == key
            val count = counts[key] ?: 0
            Surface(
                shape = CircleShape,
                color = if (isSelected) colors.primarySolid else colors.surface,
                border = BorderStroke(1.dp, if (isSelected) colors.primarySolid else colors.border),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSelectFilter(key) }
            ) {
                Text(
                    text = "$label ($count)",
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else colors.textSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun AdminUserCard(
    user: UserProfile,
    isSelf: Boolean,
    onClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val displayName = user.fullName.ifBlank {
        user.email.substringBefore("@").ifBlank { "Pendaki GoSummit" }
    }
    val initials = displayName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "GS" }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(
            1.dp,
            if (user.isAccountBanned && !user.isAccountDeleted) colors.dangerBorder else colors.border
        ),
        shadowElevation = if (colors.isDark) 0.dp else 1.5.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            if (user.isAccountBanned) colors.dangerBg
                            else if (user.isAdmin) colors.infoBg
                            else colors.surfaceInset
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (user.photoUrl.isNotBlank()) {
                        AsyncImage(
                            model = user.photoUrl,
                            contentDescription = displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (user.isAccountBanned) colors.dangerText else colors.skyAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        AdminRoleBadge(
                            isAdmin = user.isAdmin,
                            isSelf = isSelf,
                            isBasecampManager = user.isBasecampManager
                        )
                    }

                    Text(
                        text = user.email.ifBlank { "Email tidak tercatat" },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 12.sp
                    )

                    if (user.isBasecampManager && user.managedMountainIds.isNotEmpty()) {
                        Text(
                            text = "Mengelola ${user.managedMountainIds.size} gunung",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.emeraldText,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        )
                    }

                    if (user.phoneNumber.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = user.phoneNumber,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AdminUserStatusPill(user = user)
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Detail akun",
                        tint = colors.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (user.isAccountBanned && !user.isAccountDeleted && user.banReason.isNotBlank()) {
                HorizontalDivider(color = colors.dangerBorder.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.dangerBg.copy(alpha = 0.5f))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = null,
                        tint = colors.dangerText,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Alasan ban: ${user.banReason}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.dangerText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

