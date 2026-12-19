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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.domain.model.AppNotification
import com.example.gosummit.feature.admin.viewmodel.AdminNotificationViewModel
import com.example.gosummit.ui.theme.AlpineEmeraldDark
import com.example.gosummit.ui.theme.GoSummitThemeColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminNotificationScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminNotificationViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = LocalGoSummitNotifications.current
    var notificationToDelete by remember { mutableStateOf<AppNotification?>(null) }

    val dateFormat = remember {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        val msg = uiState.successMessage ?: uiState.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg, status = if (uiState.successMessage != null) NotificationStatus.Success else NotificationStatus.Error)
            viewModel.dismissMessages()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.bg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Kelola Notifikasi & Siaran",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.headerContent
                    )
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.headerBg
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ==========================================
            // SECTION 1: FORM SIARAN NOTIFIKASI MANUAL
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.border),
                elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colors.infoBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                tint = colors.skyAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Kirim Siaran Notifikasi",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Kirim pesan siaran langsung ke seluruh pendaki",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Category Chips
                    Text(
                        text = "Kategori Notifikasi",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val categories = listOf(
                        Triple("promo", "Promosi & Diskon", Icons.Default.LocalOffer),
                        Triple("announcement", "Pemberitahuan", Icons.Default.Campaign),
                        Triple("weather", "Info Cuaca", Icons.Default.WbSunny),
                        Triple("mountain", "Info Jalur", Icons.Default.Explore)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { (catKey, catLabel, catIcon) ->
                            val isSelected = uiState.category == catKey
                            val chipBg = if (isSelected) colors.primarySolid else colors.surfaceSubtle
                            val chipContentColor = if (isSelected) Color.White else colors.textPrimary

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(chipBg)
                                    .border(
                                        1.dp,
                                        if (isSelected) colors.primarySolid else colors.border,
                                        RoundedCornerShape(20.dp)
                                    )
                                    .clickable { viewModel.onCategoryChange(catKey) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = catIcon,
                                    contentDescription = null,
                                    tint = chipContentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = catLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = chipContentColor,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    AdminInputField(
                        label = "Judul Notifikasi",
                        value = uiState.title,
                        onValueChange = { viewModel.onTitleChange(it) },
                        isRequired = true,
                        placeholder = "Contoh: Promo Spesial Weekend Pendakian",
                        leadingIcon = Icons.Default.Notifications
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    AdminInputField(
                        label = "Isi Pesan Notifikasi",
                        value = uiState.message,
                        onValueChange = { viewModel.onMessageChange(it) },
                        isRequired = true,
                        placeholder = "Tuliskan detail pengumuman atau promosi untuk pendaki...",
                        singleLine = false,
                        minLines = 3,
                        maxLines = 5
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.sendBroadcast() },
                        enabled = !uiState.isSending,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid)
                    ) {
                        if (uiState.isSending) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Mengirim...", color = Color.White)
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Kirim Notifikasi ke Semua Pendaki",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // ==========================================
            // SECTION 2: PENGATURAN NOTIFIKASI OTOMATIS
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.border),
                elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colors.emeraldBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = colors.emeraldText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Pemicu Notifikasi Otomatis",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Otomatis kirim notifikasi saat admin memperbarui data",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = colors.border)
                    Spacer(modifier = Modifier.height(6.dp))

                    // Switch 1: Gunung Baru
                    AutoNotifySwitchRow(
                        icon = Icons.Default.Terrain,
                        iconTint = colors.skyAccent,
                        title = "Destinasi Gunung Baru",
                        description = "Kirim notifikasi otomatis ke semua pendaki saat gunung baru berhasil disimpan",
                        checked = uiState.settings.autoNotifyNewMountain,
                        onCheckedChange = { viewModel.updateSetting(autoNotifyNewMountain = it) }
                    )

                    HorizontalDivider(color = colors.border.copy(alpha = 0.6f))

                    // Switch 2: Kuota & Jadwal
                    AutoNotifySwitchRow(
                        icon = Icons.Default.Schedule,
                        iconTint = colors.emeraldText,
                        title = "Pembukaan Jadwal & Kuota",
                        description = "Kirim notifikasi otomatis saat jadwal atau kuota pendakian baru dibuka",
                        checked = uiState.settings.autoNotifyNewSchedule,
                        onCheckedChange = { viewModel.updateSetting(autoNotifyNewSchedule = it) }
                    )

                    HorizontalDivider(color = colors.border.copy(alpha = 0.6f))

                    // Switch 3: Perubahan Harga
                    AutoNotifySwitchRow(
                        icon = Icons.Default.LocalOffer,
                        iconTint = colors.warningText,
                        title = "Pembaruan Tarif Tiket",
                        description = "Kirim notifikasi ke pendaki saat tarif tiket pendakian diperbarui",
                        checked = uiState.settings.autoNotifyPriceChange,
                        onCheckedChange = { viewModel.updateSetting(autoNotifyPriceChange = it) }
                    )

                    HorizontalDivider(color = colors.border.copy(alpha = 0.6f))

                    // Switch 4: Tiket Konfirmasi
                    AutoNotifySwitchRow(
                        icon = Icons.Default.ConfirmationNumber,
                        iconTint = colors.emeraldText,
                        title = "Konfirmasi Tiket Pendaki",
                        description = "Kirim notifikasi personal ke akun pendaki saat booking mereka dikonfirmasi",
                        checked = uiState.settings.autoNotifyTicketConfirmed,
                        onCheckedChange = { viewModel.updateSetting(autoNotifyTicketConfirmed = it) }
                    )
                }
            }

            // ==========================================
            // SECTION 3: RIWAYAT NOTIFIKASI TERKIRIM
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.border),
                elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Riwayat Notifikasi Terkirim",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.surfaceSubtle)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${uiState.notifications.size} Total",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (uiState.notifications.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Belum ada notifikasi terkirim",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            uiState.notifications.forEach { notif ->
                                val (badgeLabel, badgeColor, badgeBg) = when (notif.type) {
                                    "promo" -> Triple("Promosi", colors.warningText, colors.warningBg)
                                    "weather" -> Triple("Cuaca", colors.infoText, colors.infoBg)
                                    "mountain" -> Triple("Jalur/Gunung", colors.emeraldText, colors.emeraldBg)
                                    "ticket" -> Triple("Tiket", colors.emeraldText, colors.emeraldBg)
                                    else -> Triple("Siaran", colors.purpleText, colors.purpleBg)
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.surfaceInset)
                                        .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(badgeBg)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = badgeLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = badgeColor,
                                                    fontSize = 10.sp
                                                )
                                            }
                                            Text(
                                                text = dateFormat.format(Date(notif.createdAt)),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.textSecondary,
                                                fontSize = 11.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = notif.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary,
                                            fontSize = 13.5.sp
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = notif.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary,
                                            fontSize = 12.sp,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    IconButton(
                                        onClick = { notificationToDelete = notif },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Hapus",
                                            tint = colors.dangerText,
                                            modifier = Modifier.size(18.dp)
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

    // Confirmation Dialog for Deleting Notification
    GoSummitModalItem(notificationToDelete) { target ->
        GoSummitConfirmationDialog(
            onDismissRequest = { notificationToDelete = null },
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.DeleteOutline,
                    tint = colors.dangerText,
                    containerColor = colors.dangerBg,
                    borderColor = colors.dangerBorder
                )
            },
            title = {
                Text(
                    text = "Hapus Notifikasi?",
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin menghapus notifikasi \"${target.title}\"? Notifikasi ini akan dihapus dari sistem pendaki.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                GoSummitConfirmButton(
                    onClick = {
                        viewModel.deleteNotification(target.id)
                        notificationToDelete = null
                    },
                    destructive = true
                ) {
                    Text(
                        text = "Hapus",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                GoSummitDismissButton(onClick = { notificationToDelete = null }) {
                    Text(text = "Batal")
                }
            },
            containerColor = colors.surface
        )
    }
}

@Composable
private fun AutoNotifySwitchRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = GoSummitThemeColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = if (colors.isDark) 0.16f else 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                fontSize = 13.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                fontSize = 11.5.sp,
                lineHeight = 15.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AlpineEmeraldDark,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = colors.border
            )
        )
    }
}
