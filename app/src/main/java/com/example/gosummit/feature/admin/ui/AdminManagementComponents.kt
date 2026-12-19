package com.example.gosummit.feature.admin.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gosummit.domain.model.AdminAuditLog
import com.example.gosummit.domain.model.UserProfile
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminSelectiveBottomBar(
    visible: Boolean,
    selectedCount: Int,
    itemLabel: String,
    isDeleting: Boolean,
    onClearSelection: () -> Unit,
    onDeleteSelected: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            shape = RoundedCornerShape(18.dp),
            color = colors.surfaceElevated,
            border = BorderStroke(1.dp, colors.border),
            shadowElevation = if (colors.isDark) 8.dp else 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onClearSelection,
                        enabled = !isDeleting,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Batal pilih",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "$selectedCount $itemLabel dipilih",
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Penghapusan hanya pada item terpilih",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Button(
                    onClick = onDeleteSelected,
                    enabled = selectedCount > 0 && !isDeleting,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.dangerBg,
                        contentColor = colors.dangerText,
                        disabledContainerColor = colors.surfaceInset,
                        disabledContentColor = colors.textMuted
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (selectedCount > 0) colors.dangerBorder else colors.border
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = colors.dangerText
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Hapus Terpilih",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminReasonTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.5.sp) },
        placeholder = { Text(placeholder, color = colors.textMuted, fontSize = 12.5.sp) },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        maxLines = 3,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = colors.textPrimary,
            fontSize = 13.sp
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
            focusedContainerColor = colors.surfaceInset,
            unfocusedContainerColor = colors.surfaceInset,
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.border,
            focusedLabelColor = colors.skyAccent,
            unfocusedLabelColor = colors.textSecondary
        )
    )
}

@Composable
fun AdminImpactBox(
    icon: ImageVector,
    title: String,
    lines: List<String>,
    isBlockedOrDanger: Boolean = false,
    isWarning: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    val (bg, border, accent) = when {
        isBlockedOrDanger -> Triple(colors.dangerBg, colors.dangerBorder, colors.dangerText)
        isWarning -> Triple(colors.warningBg, colors.warningBorder, colors.warningText)
        else -> Triple(colors.infoBg, colors.infoBorder, colors.infoText)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
            lines.filter { it.isNotBlank() }.forEach { line ->
                Text(
                    text = "• $line",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
fun AdminUserStatusPill(
    user: UserProfile,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    val (bg, border, textColor, icon, label) = when {
        user.isAccountDeleted -> Quintuple(
            colors.surfaceSubtle, colors.border, colors.textMuted,
            Icons.Default.DeleteForever, "Dihapus"
        )
        user.isAccountBanned -> Quintuple(
            colors.dangerBg, colors.dangerBorder, colors.dangerText,
            Icons.Default.Block, "Dibanned"
        )
        else -> Quintuple(
            colors.emeraldBg, colors.emeraldBorder, colors.emeraldText,
            Icons.Default.CheckCircle, "Aktif"
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(9.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = textColor,
                fontSize = 10.5.sp
            )
        }
    }
}

@Composable
fun AdminRoleBadge(
    isAdmin: Boolean,
    isSelf: Boolean = false,
    isBasecampManager: Boolean = false
) {
    val colors = GoSummitThemeColors.current
    val label = buildString {
        append(
            when {
                isAdmin -> "Admin"
                isBasecampManager -> "Basecamp"
                else -> "Pendaki"
            }
        )
        if (isSelf) append(" (Anda)")
    }
    val (bg, border, fg) = when {
        isAdmin -> Triple(colors.infoBg, colors.infoBorder, colors.skyAccent)
        isBasecampManager -> Triple(colors.emeraldBg, colors.emeraldBorder, colors.emeraldText)
        else -> Triple(colors.surfaceInset, colors.border, colors.textSecondary)
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isAdmin || isBasecampManager) {
                Icon(
                    imageVector = if (isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.Terrain,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                fontSize = 10.5.sp
            )
        }
    }
}

@Composable
fun AdminAuditLogSheetContent(
    logs: List<AdminAuditLog>,
    isLoading: Boolean,
    onDismiss: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID")) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.infoBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = colors.skyAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Audit Log Administrator",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Jejak tindakan sensitif & penghapusan data",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            }
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                border = BorderStroke(1.dp, colors.border)
            ) {
                Text("Tutup", fontSize = 12.sp, color = colors.textPrimary)
            }
        }

        HorizontalDivider(color = colors.border)

        if (isLoading && logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.skyAccent)
            }
        } else if (logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 36.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada aktivitas sensitif yang tercatat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(logs, key = { it.id }) { entry ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceInset,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (entry.action.contains("DELETE") || entry.action.contains("BAN")) {
                                        colors.dangerBg
                                    } else {
                                        colors.infoBg
                                    }
                                ) {
                                    Text(
                                        text = formatAuditActionLabel(entry.action),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (entry.action.contains("DELETE") || entry.action.contains("BAN")) {
                                            colors.dangerText
                                        } else {
                                            colors.skyAccent
                                        },
                                        fontSize = 10.5.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = dateFmt.format(Date(entry.createdAt)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted,
                                    fontSize = 10.5.sp
                                )
                            }
                            Text(
                                text = entry.targetLabel.ifBlank { entry.targetId },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (entry.reason.isNotBlank()) {
                                Text(
                                    text = "Alasan: ${entry.reason}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    fontSize = 11.5.sp
                                )
                            }
                            val roleLabel = if (entry.actorRole.equals("basecamp_manager", ignoreCase = true)) {
                                "Pengelola Basecamp"
                            } else {
                                "Admin"
                            }
                            Text(
                                text = "Oleh: ${entry.actorName.ifBlank { entry.actorEmail }} ($roleLabel)",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatAuditActionLabel(action: String): String = when (action) {
    "DELETE_BOOKING" -> "Hapus Booking"
    "DELETE_BOOKINGS_SELECTIVE" -> "Hapus Booking Selektif"
    "DELETE_MOUNTAIN" -> "Hapus Gunung"
    "DELETE_MOUNTAINS_SELECTIVE" -> "Hapus Gunung Selektif"
    "DELETE_SCHEDULE" -> "Hapus Kuota Jadwal"
    "DELETE_SCHEDULES_SELECTIVE" -> "Hapus Kuota Selektif"
    "BAN_USER" -> "Ban Pengguna"
    "UNBAN_USER" -> "Cabut Ban"
    "DELETE_USER" -> "Hapus Akun Aman"
    "CONFIRM_BOOKING" -> "Konfirmasi Booking"
    "CANCEL_BOOKING" -> "Batalkan Booking"
    "COMPLETE_BOOKING" -> "Selesaikan Pendakian"
    "CHECKIN_TICKET" -> "Check-in QR"
    "CHECKOUT_TICKET" -> "Check-out QR"
    "CREATE_SCHEDULE" -> "Tambah Jadwal"
    "UPDATE_SCHEDULE" -> "Ubah Jadwal & Harga"
    "CREATE_BATCH_SCHEDULES" -> "Tambah Jadwal Batch"
    "ASSIGN_BASECAMP_ROLE" -> "Tugaskan Basecamp"
    "REVOKE_BASECAMP_ROLE" -> "Cabut Peran Basecamp"
    else -> action
}

internal fun formatAdminCurrency(amount: Double): String {
    val fmt = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    fmt.maximumFractionDigits = 0
    return fmt.format(amount)
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

