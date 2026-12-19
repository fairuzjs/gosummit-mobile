package com.example.gosummit.feature.admin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContactEmergency
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitDismissButton
import com.example.gosummit.core.common.GoSummitModalItem
import com.example.gosummit.core.common.GoSummitNotificationLayer
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.UserProfile
import com.example.gosummit.feature.admin.viewmodel.AdminUserDetailUiState
import com.example.gosummit.feature.admin.viewmodel.AdminUserViewModel
import com.example.gosummit.ui.theme.AlpineEmeraldDark
import com.example.gosummit.ui.theme.GoSummitThemeColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUserDetailScreen(
    userId: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminUserViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val state by viewModel.detailState.collectAsState()
    val notifications = LocalGoSummitNotifications.current

    var banReasonInput by remember { mutableStateOf("") }
    var unbanReasonInput by remember { mutableStateOf("Ban dicabut oleh administrator") }
    var deleteReasonInput by remember { mutableStateOf("") }
    var confirmCancelActiveBookings by remember { mutableStateOf(false) }

    LaunchedEffect(userId) {
        viewModel.loadUserDetail(userId)
    }

    LaunchedEffect(state.errorMessage, state.successMessage) {
        val msg = state.successMessage ?: state.errorMessage
        if (msg != null) {
            notifications.showSnackbar(
                message = msg,
                status = if (state.successMessage != null) NotificationStatus.Success else NotificationStatus.Error
            )
            viewModel.clearDetailFeedback()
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
                            text = "Detail Akun Pengguna",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.headerContent
                        )
                        state.user?.let { u ->
                            Text(
                                text = u.email.ifBlank { u.uid },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.headerSubtitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.headerBg)
            )
        }
    ) { innerPadding ->
        val user = state.user
        if (state.isLoadingUser && user == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.skyAccent)
            }
        } else if (user == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = state.errorMessage ?: "Data akun pengguna tidak ditemukan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(onClick = onNavigateBack) {
                        Text("Kembali")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    UserIdentityCard(user = user, isSelf = state.isSelfAccount)
                }

                item {
                    UserRoleAssignmentCard(
                        user = user,
                        mountains = state.availableMountains,
                        isSelf = state.isSelfAccount,
                        isActionLoading = state.isActionLoading,
                        onConfigureRoleClick = viewModel::openRoleAssignSheet
                    )
                }

                item {
                    UserModerationActionsCard(
                        user = user,
                        state = state,
                        onBanClick = {
                            banReasonInput = "Aktivitas akun tidak sesuai ketentuan GoSummit"
                            viewModel.promptBanUser(user)
                        },
                        onUnbanClick = {
                            unbanReasonInput = "Ban dicabut oleh administrator"
                            viewModel.promptUnbanUser(user)
                        },
                        onDeleteClick = {
                            deleteReasonInput = "Permintaan penghapusan / penutupan akun"
                            confirmCancelActiveBookings = false
                            viewModel.promptDeleteUser(user)
                        }
                    )
                }

                item {
                    UserBookingSummaryCard(state = state)
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Riwayat & Detail Booking",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${state.userBookings.size} transaksi",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }

                if (state.isLoadingBookings && state.userBookings.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = colors.skyAccent, modifier = Modifier.size(26.dp))
                        }
                    }
                } else if (state.userBookings.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ConfirmationNumber,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Pengguna ini belum memiliki riwayat booking.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(state.userBookings, key = { it.id }) { booking ->
                        UserBookingHistoryItemCard(
                            booking = booking,
                            onClick = { viewModel.selectBookingDetail(booking) }
                        )
                    }
                }
            }
        }
    }

    // Booking Detail Modal Bottom Sheet from User History
    if (state.selectedBookingDetail != null) {
        val booking = state.selectedBookingDetail!!
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissBookingDetail,
            sheetState = sheetState,
            containerColor = colors.surface
        ) {
            GoSummitNotificationLayer()
            UserBookingDetailBottomSheet(
                booking = booking,
                onDismiss = viewModel::dismissBookingDetail
            )
        }
    }

    // Role & Basecamp Mountain Assignment Bottom Sheet
    if (state.showRoleAssignSheet && state.user != null) {
        val targetUser = state.user!!
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { if (!state.isActionLoading) viewModel.dismissRoleAssignSheet() },
            sheetState = sheetState,
            containerColor = colors.surface
        ) {
            GoSummitNotificationLayer()
            BasecampRoleAssignmentSheetContent(
                user = targetUser,
                mountains = state.availableMountains,
                isSaving = state.isActionLoading,
                onDismiss = viewModel::dismissRoleAssignSheet,
                onSave = { newRole, selectedMountainIds, reason ->
                    viewModel.executeAssignRole(newRole, selectedMountainIds, reason)
                }
            )
        }
    }

    // Ban User Confirmation Modal
    GoSummitModalItem(state.userToBan) { target ->
        GoSummitConfirmationDialog(
            onDismissRequest = { if (!state.isActionLoading) viewModel.dismissBanDialog() },
            containerColor = colors.surface,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.Block,
                    tint = colors.dangerText,
                    containerColor = colors.dangerBg,
                    borderColor = colors.dangerBorder
                )
            },
            title = {
                Text(
                    text = "Ban Akun Pengguna?",
                    color = colors.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Akun ${target.fullName.ifBlank { target.email }} akan langsung diblokir dari login maupun seluruh fitur yang membutuhkan akun aktif hingga Anda mencabut ban.",
                        color = colors.textSecondary,
                        fontSize = 13.sp
                    )
                    AdminReasonTextField(
                        value = banReasonInput,
                        onValueChange = { banReasonInput = it },
                        label = "Alasan Ban Akun",
                        placeholder = "Contoh: Pelanggaran tata tertib jalur / spam booking"
                    )
                }
            },
            confirmButton = {
                GoSummitConfirmButton(
                    onClick = { viewModel.executeBanUser(banReasonInput) },
                    enabled = !state.isActionLoading && banReasonInput.isNotBlank(),
                    destructive = true
                ) {
                    if (state.isActionLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = colors.dangerText)
                    } else {
                        Text("Ya, Ban Akun", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                GoSummitDismissButton(
                    onClick = viewModel::dismissBanDialog,
                    enabled = !state.isActionLoading
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // Unban User Confirmation Modal
    GoSummitModalItem(state.userToUnban) { target ->
        GoSummitConfirmationDialog(
            onDismissRequest = { if (!state.isActionLoading) viewModel.dismissUnbanDialog() },
            containerColor = colors.surface,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.LockOpen,
                    tint = colors.emeraldText,
                    containerColor = colors.emeraldBg,
                    borderColor = colors.emeraldBorder
                )
            },
            title = {
                Text(
                    text = "Cabut Ban Akun?",
                    color = colors.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Akses login dan fitur pemesanan untuk ${target.fullName.ifBlank { target.email }} akan dipulihkan menjadi Aktif.",
                        color = colors.textSecondary,
                        fontSize = 13.sp
                    )
                    AdminReasonTextField(
                        value = unbanReasonInput,
                        onValueChange = { unbanReasonInput = it },
                        label = "Catatan Pemulihan",
                        placeholder = "Contoh: Verifikasi identitas selesai"
                    )
                }
            },
            confirmButton = {
                GoSummitConfirmButton(
                    onClick = { viewModel.executeUnbanUser(unbanReasonInput) },
                    enabled = !state.isActionLoading
                ) {
                    if (state.isActionLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Text("Ya, Pulihkan Akun", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                GoSummitDismissButton(
                    onClick = viewModel::dismissUnbanDialog,
                    enabled = !state.isActionLoading
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // Safe Delete User Confirmation Modal
    GoSummitModalItem(state.userToDelete) { target ->
        val impact = state.userDeleteImpact
        val hasActive = (impact?.activeBookingsCount ?: 0) > 0
        val canProceed = !state.isActionLoading &&
            !state.isInspectingDelete &&
            deleteReasonInput.isNotBlank() &&
            (!hasActive || confirmCancelActiveBookings)

        GoSummitConfirmationDialog(
            onDismissRequest = { if (!state.isActionLoading) viewModel.dismissDeleteDialog() },
            containerColor = colors.surface,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.DeleteForever,
                    tint = colors.dangerText,
                    containerColor = colors.dangerBg,
                    borderColor = colors.dangerBorder
                )
            },
            title = {
                Text(
                    text = "Hapus Akun Secara Aman?",
                    color = colors.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Akun ${target.fullName.ifBlank { target.email }} akan dinonaktifkan permanen (soft delete tombstone) dan dicatat di audit log.",
                        color = colors.textSecondary,
                        fontSize = 13.sp
                    )

                    if (state.isInspectingDelete) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = colors.skyAccent)
                            Text(
                                text = "Memeriksa relasi booking pengguna...",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    } else if (impact != null) {
                        val lines = buildList {
                            add("${impact.totalBookings} total riwayat booking ditemukan")
                            if (impact.activeBookingsCount > 0) {
                                add("${impact.activePendingCount} menunggu bayar & ${impact.activeConfirmedCount} terkonfirmasi akan dibatalkan + ${impact.totalQuotaToRelease} kuota dikembalikan")
                            } else {
                                add("Tidak ada booking aktif yang sedang berjalan")
                            }
                            if (impact.completedCount + impact.cancelledOrExpiredCount > 0) {
                                add("${impact.completedCount + impact.cancelledOrExpiredCount} riwayat historis dipertahankan untuk integritas arsip & audit")
                            }
                        }
                        AdminImpactBox(
                            icon = if (hasActive) Icons.Default.WarningAmber else Icons.Default.Info,
                            title = "Dampak Penghapusan Akun",
                            lines = lines,
                            isBlockedOrDanger = hasActive,
                            isWarning = !hasActive
                        )

                        if (hasActive) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.surfaceInset,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { confirmCancelActiveBookings = !confirmCancelActiveBookings }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = confirmCancelActiveBookings,
                                        onCheckedChange = { confirmCancelActiveBookings = it },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = colors.dangerText,
                                            checkmarkColor = Color.White
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Saya menyetujui pembatalan ${impact.activeBookingsCount} booking aktif & pengembalian ${impact.totalQuotaToRelease} kuota jadwal.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textPrimary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    AdminReasonTextField(
                        value = deleteReasonInput,
                        onValueChange = { deleteReasonInput = it },
                        label = "Alasan Penghapusan Akun",
                        placeholder = "Contoh: Permintaan pemilik akun / penyalahgunaan"
                    )
                }
            },
            confirmButton = {
                GoSummitConfirmButton(
                    onClick = { viewModel.executeDeleteUser(confirmCancelActiveBookings, deleteReasonInput) },
                    enabled = canProceed,
                    destructive = true
                ) {
                    if (state.isActionLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = colors.dangerText)
                    } else {
                        Text("Ya, Hapus Akun Aman", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                GoSummitDismissButton(
                    onClick = viewModel::dismissDeleteDialog,
                    enabled = !state.isActionLoading
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun UserIdentityCard(
    user: UserProfile,
    isSelf: Boolean
) {
    val colors = GoSummitThemeColors.current
    val displayName = user.fullName.ifBlank { "Pendaki GoSummit" }
    val initials = displayName.split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }.ifBlank { "GS" }
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID")) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(if (user.isAccountBanned) colors.dangerBg else colors.infoBg),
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
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (user.isAccountBanned) colors.dangerText else colors.skyAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AdminUserStatusPill(user = user)
                        AdminRoleBadge(
                            isAdmin = user.isAdmin,
                            isSelf = isSelf,
                            isBasecampManager = user.isBasecampManager
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.border)

            IdentityRow(icon = Icons.Default.Email, label = "Email", value = user.email.ifBlank { "-" })
            IdentityRow(icon = Icons.Default.Phone, label = "No. WhatsApp / HP", value = user.phoneNumber.ifBlank { "-" })
            IdentityRow(icon = Icons.Default.Badge, label = "User ID", value = user.uid)
            if (user.createdAt > 0L) {
                IdentityRow(
                    icon = Icons.Default.CalendarMonth,
                    label = "Terdaftar Sejak",
                    value = dateFmt.format(Date(user.createdAt))
                )
            }

            if (user.isAccountDeleted) {
                AdminImpactBox(
                    icon = Icons.Default.DeleteForever,
                    title = "Status: Akun Dihapus",
                    lines = listOfNotNull(
                        user.deletionReason.takeIf { it.isNotBlank() }?.let { "Alasan: $it" },
                        user.deletedAt.takeIf { it > 0L }?.let { "Dihapus pada: ${dateFmt.format(Date(it))}" }
                    ),
                    isBlockedOrDanger = true
                )
            } else if (user.isAccountBanned) {
                AdminImpactBox(
                    icon = Icons.Default.Block,
                    title = "Status: Akun Dibanned",
                    lines = listOfNotNull(
                        user.banReason.takeIf { it.isNotBlank() }?.let { "Alasan: $it" },
                        user.bannedAt.takeIf { it > 0L }?.let { "Dibanned pada: ${dateFmt.format(Date(it))}" }
                    ),
                    isBlockedOrDanger = true
                )
            }
        }
    }
}

@Composable
private fun IdentityRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    val colors = GoSummitThemeColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun UserModerationActionsCard(
    user: UserProfile,
    state: AdminUserDetailUiState,
    onBanClick: () -> Unit,
    onUnbanClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = colors.skyAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Kontrol Akses & Moderasi Akun",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            if (state.isSelfAccount) {
                AdminImpactBox(
                    icon = Icons.Default.Info,
                    title = "Proteksi Akun Sendiri",
                    lines = listOf("Demi keamanan sistem, Anda tidak dapat membanned atau menghapus akun admin yang sedang Anda gunakan."),
                    isWarning = true
                )
            } else if (user.isAccountDeleted) {
                Text(
                    text = "Akun ini telah dihapus secara permanen dan tidak memiliki akses ke fitur aplikasi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (user.isAccountBanned) {
                        Button(
                            onClick = onUnbanClick,
                            enabled = !state.isActionLoading,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AlpineEmeraldDark,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(imageVector = Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cabut Ban", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onBanClick,
                            enabled = !state.isActionLoading,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = colors.warningBg,
                                contentColor = colors.warningText
                            ),
                            border = BorderStroke(1.dp, colors.warningBorder)
                        ) {
                            Icon(imageVector = Icons.Default.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ban Akun", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }
                    }

                    Button(
                        onClick = onDeleteClick,
                        enabled = !state.isActionLoading,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.dangerBg,
                            contentColor = colors.dangerText
                        ),
                        border = BorderStroke(1.dp, colors.dangerBorder)
                    ) {
                        Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hapus Akun", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun UserBookingSummaryCard(state: AdminUserDetailUiState) {
    val colors = GoSummitThemeColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Ringkasan Aktivitas Booking",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryStatChip(
                    label = "Total",
                    value = "${state.totalBookings}",
                    tint = colors.skyAccent,
                    bg = colors.infoBg,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatChip(
                    label = "Aktif",
                    value = "${state.activeBookingsCount}",
                    tint = colors.warningText,
                    bg = colors.warningBg,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatChip(
                    label = "Selesai",
                    value = "${state.completedBookingsCount}",
                    tint = colors.emeraldText,
                    bg = colors.emeraldBg,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Transaksi Terkonfirmasi/Selesai",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                Text(
                    text = formatAdminCurrency(state.totalSpent),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.skyAccent
                )
            }
        }
    }
}

@Composable
private fun SummaryStatChip(
    label: String,
    value: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = tint
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun UserBookingHistoryItemCard(
    booking: Booking,
    onClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val eff = booking.resolveEffectiveStatus(System.currentTimeMillis())
    val (bg, textColor, label) = when (eff) {
        "completed" -> Triple(colors.infoBg, colors.infoText, "Selesai")
        "confirmed" -> Triple(colors.emeraldBg, colors.emeraldText, "Terkonfirmasi")
        "pending_payment" -> Triple(colors.warningBg, colors.warningText, "Menunggu Bayar")
        "cancelled" -> Triple(colors.dangerBg, colors.dangerText, "Dibatalkan")
        else -> Triple(colors.surfaceSubtle, colors.textMuted, "Kedaluwarsa")
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "#${booking.id.takeLast(8).uppercase()}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.skyAccent
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(bg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        fontSize = 10.5.sp
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Terrain,
                    contentDescription = null,
                    tint = colors.skyAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = booking.mountainName.ifBlank { booking.mountainId },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${booking.climbingDate} · ${booking.ticketQuantity} Pendaki",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = formatAdminCurrency(booking.totalAmount),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary
                )
            }
        }
    }
}

@Composable
private fun UserBookingDetailBottomSheet(
    booking: Booking,
    onDismiss: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID")) }
    val eff = booking.resolveEffectiveStatus(System.currentTimeMillis())
    val statusText = when (eff) {
        "completed" -> "Pendakian Selesai"
        "confirmed" -> "Terkonfirmasi (Lunas)"
        "pending_payment" -> "Menunggu Pembayaran"
        "cancelled" -> "Dibatalkan"
        else -> "Kedaluwarsa"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Detail Booking Pengguna",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "ID: #${booking.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text("Tutup", fontSize = 12.sp)
            }
        }

        HorizontalDivider(color = colors.border)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceInset,
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IdentityRow(Icons.Default.CheckCircle, "Status", statusText)
                IdentityRow(Icons.Default.Terrain, "Gunung", booking.mountainName.ifBlank { booking.mountainId })
                IdentityRow(Icons.Default.CalendarMonth, "Tanggal Pendakian", booking.climbingDate)
                if (booking.originPostName.isNotBlank()) {
                    IdentityRow(Icons.Default.Info, "Posko Awal", "${booking.originPostName} ${booking.originGate}".trim())
                }
                IdentityRow(Icons.Default.Groups, "Jumlah Tiket", "${booking.ticketQuantity} Orang")
                IdentityRow(Icons.Default.ConfirmationNumber, "Total Pembayaran", formatAdminCurrency(booking.totalAmount))
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceInset,
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Data Rombongan & Darurat",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                HorizontalDivider(color = colors.border)
                IdentityRow(Icons.Default.Person, "Ketua Rombongan", booking.hikerName.ifBlank { "-" })
                IdentityRow(Icons.Default.Badge, "NIK KTP", booking.hikerIdNumber.ifBlank { "-" })
                IdentityRow(Icons.Default.Phone, "No. HP", booking.hikerPhone.ifBlank { "-" })
                IdentityRow(Icons.Default.Email, "Email", booking.hikerEmail.ifBlank { "-" })
                IdentityRow(
                    Icons.Default.ContactEmergency,
                    "Kontak Darurat",
                    listOf(booking.emergencyContactName, booking.emergencyContactPhone)
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                        .ifBlank { "-" }
                )
                if (booking.members.isNotEmpty()) {
                    HorizontalDivider(color = colors.border)
                    Text(
                        text = "Anggota Rombongan (${booking.members.size})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )
                    booking.members.forEachIndexed { idx, member ->
                        Text(
                            text = "${idx + 1}. ${member.name} (${member.idNumber.ifBlank { "-" }})",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceInset,
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IdentityRow(Icons.Default.CalendarMonth, "Dibuat Pada", dateFmt.format(Date(booking.createdAt)))
                if (booking.cancellationReason.isNotBlank()) {
                    IdentityRow(Icons.Default.Block, "Alasan Batal", booking.cancellationReason)
                }
            }
        }
    }
}

@Composable
private fun UserRoleAssignmentCard(
    user: UserProfile,
    mountains: List<Mountain>,
    isSelf: Boolean,
    isActionLoading: Boolean,
    onConfigureRoleClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val mountainNameMap = remember(mountains) { mountains.associate { it.id to it.name } }
    val assignedNames = remember(user.managedMountainIds, mountainNameMap) {
        user.managedMountainIds.map { id -> mountainNameMap[id] ?: id }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Terrain,
                    contentDescription = null,
                    tint = colors.emeraldText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Peran & Penugasan Basecamp",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            val roleText = when {
                user.isAdmin -> "Administrator Pusat (Akses penuh seluruh sistem)"
                user.isBasecampManager -> "Pengelola Basecamp (${assignedNames.size} gunung ditugaskan)"
                else -> "Pendaki (Pengguna reguler)"
            }
            Text(
                text = roleText,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )

            if (user.isBasecampManager) {
                if (assignedNames.isEmpty()) {
                    AdminImpactBox(
                        icon = Icons.Default.WarningAmber,
                        title = "Belum Ada Gunung Ditugaskan",
                        lines = listOf("Tugaskan minimal satu gunung agar akun ini dapat mengelola booking, kuota, harga, dan scan QR."),
                        isWarning = true
                    )
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.emeraldBg.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, colors.emeraldBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Wilayah Gunung Kelolaan",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.emeraldText
                            )
                            assignedNames.forEach { name ->
                                Text(
                                    text = "• $name",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textPrimary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            if (!isSelf && !user.isAdmin && user.isAccountActive) {
                OutlinedButton(
                    onClick = onConfigureRoleClick,
                    enabled = !isActionLoading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.emeraldBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.emeraldBg.copy(alpha = 0.5f),
                        contentColor = colors.emeraldText
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Terrain,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (user.isBasecampManager) "Ubah Peran / Gunung Basecamp" else "Jadikan Pengelola Basecamp",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun BasecampRoleAssignmentSheetContent(
    user: UserProfile,
    mountains: List<Mountain>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, List<String>, String) -> Unit
) {
    val colors = GoSummitThemeColors.current
    var selectedRole by remember(user.uid, user.role) {
        mutableStateOf(if (user.isBasecampManager) "basecamp_manager" else "user")
    }
    var selectedMountainIds by remember(user.uid, user.managedMountainIds) {
        mutableStateOf(user.managedMountainIds.toSet())
    }
    var reasonInput by remember(user.uid) { mutableStateOf("") }

    val canSave = !isSaving && (selectedRole == "user" || selectedMountainIds.isNotEmpty())

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Atur Peran & Wilayah Basecamp",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Text(
                text = "${user.fullName.ifBlank { user.email }} · Perubahan tersinkron langsung dan tercatat di Audit Log.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                fontSize = 12.sp
            )
        }

        HorizontalDivider(color = colors.border)

        Text(
            text = "Pilih Peran Akun",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RoleOptionChip(
                title = "Pendaki",
                subtitle = "Akses pengguna biasa",
                selected = selectedRole == "user",
                onClick = { selectedRole = "user" },
                modifier = Modifier.weight(1f)
            )
            RoleOptionChip(
                title = "Pengelola Basecamp",
                subtitle = "Kuota, booking & QR",
                selected = selectedRole == "basecamp_manager",
                onClick = { selectedRole = "basecamp_manager" },
                modifier = Modifier.weight(1f)
            )
        }

        if (selectedRole == "basecamp_manager") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Pilih Gunung yang Dikelola (${selectedMountainIds.size} dipilih)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                if (mountains.isEmpty()) {
                    Text(
                        text = "Belum ada data gunung tersedia.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                } else {
                    mountains.forEach { mountain ->
                        val isChecked = mountain.id in selectedMountainIds
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedMountainIds = if (isChecked) {
                                        selectedMountainIds - mountain.id
                                    } else {
                                        selectedMountainIds + mountain.id
                                    }
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isChecked) colors.emeraldBg.copy(alpha = 0.55f) else colors.surfaceInset,
                            border = BorderStroke(
                                1.dp,
                                if (isChecked) colors.emeraldBorder else colors.border
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        selectedMountainIds = if (checked) {
                                            selectedMountainIds + mountain.id
                                        } else {
                                            selectedMountainIds - mountain.id
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = AlpineEmeraldDark,
                                        checkmarkColor = Color.White
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mountain.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = mountain.location.ifBlank { mountain.province },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        AdminReasonTextField(
            value = reasonInput,
            onValueChange = { reasonInput = it },
            label = "Catatan Penugasan (Opsional)",
            placeholder = "Contoh: Koordinator Basecamp Gunung Sumbing"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isSaving,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colors.border)
            ) {
                Text("Batal", color = colors.textPrimary)
            }
            Button(
                onClick = { onSave(selectedRole, selectedMountainIds.toList(), reasonInput) },
                enabled = canSave,
                modifier = Modifier.weight(1.4f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AlpineEmeraldDark,
                    contentColor = Color.White
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text("Simpan Peran", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RoleOptionChip(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.emeraldBg else colors.surfaceInset,
        border = BorderStroke(1.5.dp, if (selected) colors.emeraldBorder else colors.border)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) colors.emeraldText else colors.textPrimary,
                fontSize = 13.sp
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                fontSize = 11.sp
            )
        }
    }
}

