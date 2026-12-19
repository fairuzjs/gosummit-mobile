package com.example.gosummit.feature.home.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gosummit.core.common.DEFAULT_PINNED_UTILITIES
import com.example.gosummit.core.common.MAX_HOME_PINNED_UTILITIES
import com.example.gosummit.core.common.UtilityFeatureId
import com.example.gosummit.core.common.addPinnedUtility
import com.example.gosummit.core.common.movePinnedUtility
import com.example.gosummit.core.common.pressScale
import com.example.gosummit.core.common.removePinnedUtility
import com.example.gosummit.ui.theme.AlpineBorder
import com.example.gosummit.ui.theme.AlpineCardElevated
import com.example.gosummit.ui.theme.AlpineCardInset
import com.example.gosummit.ui.theme.AlpineCardSurface
import com.example.gosummit.ui.theme.GoSummitColors
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily

enum class UtilityCategory(val title: String) {
    SAFETY_MONITORING("Pemantauan & Keselamatan"),
    PLANNING_INFO("Perencanaan & Hitungan")
}

@Immutable
data class UtilityFeatureItem(
    val id: UtilityFeatureId,
    val label: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val category: UtilityCategory,
    val badgeText: String? = null
)

fun buildUtilityCatalog(colors: GoSummitColors): List<UtilityFeatureItem> = listOf(
    UtilityFeatureItem(
        id = UtilityFeatureId.EARTHQUAKE,
        label = "Info Gempa",
        subtitle = "Data BMKG TEWS",
        icon = Icons.Default.Sensors,
        accentColor = if (colors.isDark) Color(0xFFF87171) else Color(0xFFDC2626),
        category = UtilityCategory.SAFETY_MONITORING,
        badgeText = "BARU"
    ),
    UtilityFeatureItem(
        id = UtilityFeatureId.WEATHER,
        label = "Cuaca",
        subtitle = "Prakiraan wilayah",
        icon = Icons.Default.WbSunny,
        accentColor = if (colors.isDark) Color(0xFFF59E0B) else Color(0xFFD97706),
        category = UtilityCategory.SAFETY_MONITORING
    ),
    UtilityFeatureItem(
        id = UtilityFeatureId.THERMAL_SAFETY,
        label = "Suhu Puncak",
        subtitle = "Wind chill & hipotermia",
        icon = Icons.Default.Thermostat,
        accentColor = if (colors.isDark) Color(0xFF22D3EE) else Color(0xFF0891B2),
        category = UtilityCategory.SAFETY_MONITORING,
        badgeText = "BARU"
    ),
    UtilityFeatureItem(
        id = UtilityFeatureId.BASECAMP_CONTACT,
        label = "Kontak",
        subtitle = "Posko & Basecamp",
        icon = Icons.Default.Phone,
        accentColor = if (colors.isDark) Color(0xFFF43F5E) else Color(0xFFE11D48),
        category = UtilityCategory.SAFETY_MONITORING
    ),
    UtilityFeatureItem(
        id = UtilityFeatureId.HIKING_COST,
        label = "Biaya & Logistik",
        subtitle = "Biaya, air, kalori & gas",
        icon = Icons.Default.AccountBalanceWallet,
        accentColor = if (colors.isDark) Color(0xFF34D399) else Color(0xFF059669),
        category = UtilityCategory.PLANNING_INFO,
        badgeText = "BARU"
    ),
    UtilityFeatureItem(
        id = UtilityFeatureId.HIKING_TIME,
        label = "Waktu Tempuh",
        subtitle = "Naismith & Tobler",
        icon = Icons.Default.Timer,
        accentColor = if (colors.isDark) Color(0xFFFB923C) else Color(0xFFEA580C),
        category = UtilityCategory.PLANNING_INFO,
        badgeText = "BARU"
    ),
    UtilityFeatureItem(
        id = UtilityFeatureId.NEWS,
        label = "Berita",
        subtitle = "Info jalur terkini",
        icon = Icons.Default.Campaign,
        accentColor = colors.emerald,
        category = UtilityCategory.PLANNING_INFO
    ),
    UtilityFeatureItem(
        id = UtilityFeatureId.CALCULATOR,
        label = "Kalkulator",
        subtitle = "Kalkulator standar",
        icon = Icons.Default.Calculate,
        accentColor = colors.skyAccent,
        category = UtilityCategory.PLANNING_INFO
    )
)

fun findUtilityFeature(
    id: UtilityFeatureId,
    colors: GoSummitColors
): UtilityFeatureItem = buildUtilityCatalog(colors).first { it.id == id }

@Immutable
private data class SolidSheetPalette(
    val sheetBg: Color,
    val cardBg: Color,
    val insetBg: Color,
    val border: Color,
    val dragHandle: Color,
    val scrim: Color
)

private fun resolveSolidSheetPalette(isDark: Boolean): SolidSheetPalette = if (isDark) {
    SolidSheetPalette(
        sheetBg = AlpineCardSurface,
        cardBg = AlpineCardElevated,
        insetBg = AlpineCardInset,
        border = AlpineBorder,
        dragHandle = Color(0xFF475569),
        scrim = Color.Black.copy(alpha = 0.68f)
    )
} else {
    SolidSheetPalette(
        sheetBg = Color.White,
        cardBg = Color(0xFFF1F5F9),
        insetBg = Color(0xFFF8FAFC),
        border = Color(0xFFE2E8F0),
        dragHandle = Color(0xFFCBD5E1),
        scrim = Color.Black.copy(alpha = 0.45f)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllUtilitiesBottomSheet(
    colors: GoSummitColors,
    pinnedFeatureIds: List<UtilityFeatureId>,
    onDismiss: () -> Unit,
    onFeatureSelected: (UtilityFeatureId) -> Unit,
    onSavePinnedFeatures: (List<UtilityFeatureId>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val palette = remember(colors.isDark) { resolveSolidSheetPalette(colors.isDark) }
    val catalog = remember(colors.isDark) { buildUtilityCatalog(colors) }
    val catalogById = remember(catalog) { catalog.associateBy { it.id } }

    var isEditMode by remember { mutableStateOf(false) }
    var draftPinned by remember(pinnedFeatureIds) { mutableStateOf(pinnedFeatureIds) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.sheetBg,
        contentColor = colors.textPrimary,
        scrimColor = palette.scrim,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = palette.dragHandle)
        }
    ) {
        AnimatedContent(
            targetState = isEditMode,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "all_utilities_mode"
        ) { editing ->
            if (!editing) {
                BrowseUtilitiesContent(
                    colors = colors,
                    palette = palette,
                    catalog = catalog,
                    catalogById = catalogById,
                    pinnedFeatureIds = pinnedFeatureIds,
                    onEnterEditMode = {
                        draftPinned = pinnedFeatureIds
                        isEditMode = true
                    },
                    onDismiss = onDismiss,
                    onFeatureSelected = { id ->
                        onDismiss()
                        onFeatureSelected(id)
                    }
                )
            } else {
                CustomizeUtilitiesContent(
                    colors = colors,
                    palette = palette,
                    catalog = catalog,
                    catalogById = catalogById,
                    draftPinned = draftPinned,
                    onUpdateDraft = { draftPinned = it },
                    onResetDefault = { draftPinned = DEFAULT_PINNED_UTILITIES },
                    onCancel = {
                        draftPinned = pinnedFeatureIds
                        isEditMode = false
                    },
                    onSave = {
                        onSavePinnedFeatures(draftPinned)
                        isEditMode = false
                    }
                )
            }
        }
    }
}

@Composable
private fun BrowseUtilitiesContent(
    colors: GoSummitColors,
    palette: SolidSheetPalette,
    catalog: List<UtilityFeatureItem>,
    catalogById: Map<UtilityFeatureId, UtilityFeatureItem>,
    pinnedFeatureIds: List<UtilityFeatureId>,
    onEnterEditMode: () -> Unit,
    onDismiss: () -> Unit,
    onFeatureSelected: (UtilityFeatureId) -> Unit
) {
    val grouped = remember(catalog) { catalog.groupBy { it.category } }
    val pinnedItems = remember(pinnedFeatureIds, catalogById) {
        pinnedFeatureIds.mapNotNull { catalogById[it] }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Semua Fitur & Utilitas",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Layanan keselamatan, pemantauan alam, dan persiapan mendaki",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Tutup menu utilitas",
                    tint = colors.textSecondary
                )
            }
        }

        // Solid card showing current Home pinned shortcuts + "Atur Menu" button
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.insetBg,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pintasan di Beranda (${pinnedItems.size}/$MAX_HOME_PINNED_UTILITIES)",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Sesuaikan menu & urutannya di halaman utama",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            color = colors.textSecondary
                        )
                    }
                    Surface(
                        onClick = onEnterEditMode,
                        shape = RoundedCornerShape(10.dp),
                        color = colors.primarySolid,
                        contentColor = Color.White
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Atur Menu",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                // Compact preview of currently pinned items in exact order
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pinnedItems.forEach { item ->
                        MiniPreviewSlot(
                            label = item.label,
                            icon = item.icon,
                            accentColor = item.accentColor,
                            isDark = colors.isDark,
                            textColor = colors.textPrimary,
                            onClick = { onFeatureSelected(item.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat((MAX_HOME_PINNED_UTILITIES - pinnedItems.size).coerceAtLeast(0)) {
                        EmptyPreviewSlot(
                            border = palette.border,
                            bg = palette.cardBg,
                            textColor = colors.textMuted,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = palette.border)

        // Categorized solid grid of all utilities
        UtilityCategory.entries.forEach { category ->
            val items = grouped[category].orEmpty()
            if (items.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = category.title,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = colors.textPrimary
                    )

                    items.chunked(4).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { item ->
                                UtilitySheetTile(
                                    colors = colors,
                                    item = item,
                                    isPinned = item.id in pinnedFeatureIds,
                                    onClick = { onFeatureSelected(item.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(4 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.insetBg,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Fitur pendakian baru lainnya akan terus ditambahkan di sini dan dapat dipasang ke Beranda kapan saja.",
                fontFamily = PlusJakartaSansFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun CustomizeUtilitiesContent(
    colors: GoSummitColors,
    palette: SolidSheetPalette,
    catalog: List<UtilityFeatureItem>,
    catalogById: Map<UtilityFeatureId, UtilityFeatureItem>,
    draftPinned: List<UtilityFeatureId>,
    onUpdateDraft: (List<UtilityFeatureId>) -> Unit,
    onResetDefault: () -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    val pinnedItems = remember(draftPinned, catalogById) {
        draftPinned.mapNotNull { catalogById[it] }
    }
    val unpinnedItems = remember(catalog, draftPinned) {
        catalog.filter { it.id !in draftPinned }
    }
    val isFull = draftPinned.size >= MAX_HOME_PINNED_UTILITIES

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Edit Mode Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = onCancel) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = colors.textPrimary
                    )
                }
                Column {
                    Text(
                        text = "Atur Menu Beranda",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Pilih hingga $MAX_HOME_PINNED_UTILITIES menu & atur urutannya",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.5.sp,
                        color = colors.textSecondary
                    )
                }
            }
            TextButton(
                onClick = onResetDefault,
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = null,
                    tint = colors.skyAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Reset",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.skyAccent,
                    fontSize = 12.sp
                )
            }
        }

        // Live Home Bar Preview (4 customizable slots + fixed Lihat Semua)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.insetBg,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Pratinjau Tampilan di Beranda",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    color = colors.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    pinnedItems.forEach { item ->
                        MiniPreviewSlot(
                            label = item.label,
                            icon = item.icon,
                            accentColor = item.accentColor,
                            isDark = colors.isDark,
                            textColor = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat((MAX_HOME_PINNED_UTILITIES - pinnedItems.size).coerceAtLeast(0)) {
                        EmptyPreviewSlot(
                            border = palette.border,
                            bg = palette.cardBg,
                            textColor = colors.textMuted,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    MiniPreviewSlot(
                        label = "Lihat Semua",
                        icon = Icons.Default.GridView,
                        accentColor = if (colors.isDark) Color(0xFF818CF8) else Color(0xFF6366F1),
                        isDark = colors.isDark,
                        textColor = colors.textSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Section 1: Active pinned list with Up / Down / Remove controls
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Menu Aktif di Beranda (${pinnedItems.size}/$MAX_HOME_PINNED_UTILITIES)",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = colors.textPrimary
                )
                Text(
                    text = "Urutan kiri → kanan",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.sp,
                    color = colors.textMuted
                )
            }

            pinnedItems.forEachIndexed { index, item ->
                val canMoveUp = index > 0
                val canMoveDown = index < pinnedItems.lastIndex
                val canRemove = pinnedItems.size > 1

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Position number badge
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(colors.primarySolid.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = colors.skyAccent
                            )
                        }

                        // Icon box
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = item.accentColor.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                            border = BorderStroke(1.dp, item.accentColor.copy(alpha = 0.35f)),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = item.accentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.label,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.subtitle,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.sp,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Reorder Up / Down & Remove buttons
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onUpdateDraft(movePinnedUtility(draftPinned, index, -1)) },
                                enabled = canMoveUp,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Geser ke kiri",
                                    tint = if (canMoveUp) colors.textPrimary else colors.textMuted.copy(alpha = 0.35f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { onUpdateDraft(movePinnedUtility(draftPinned, index, +1)) },
                                enabled = canMoveDown,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Geser ke kanan",
                                    tint = if (canMoveDown) colors.textPrimary else colors.textMuted.copy(alpha = 0.35f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { onUpdateDraft(removePinnedUtility(draftPinned, item.id)) },
                                enabled = canRemove,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RemoveCircleOutline,
                                    contentDescription = "Hapus dari Beranda",
                                    tint = if (canRemove) colors.dangerText else colors.textMuted.copy(alpha = 0.35f),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Available unpinned menus to add to Home
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Menu Lainnya Tersedia",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = colors.textPrimary
            )

            if (isFull && unpinnedItems.isNotEmpty()) {
                Text(
                    text = "Slot Beranda penuh ($MAX_HOME_PINNED_UTILITIES/$MAX_HOME_PINNED_UTILITIES). Hapus salah satu menu di atas untuk menambahkan menu di bawah.",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.5.sp,
                    color = colors.warningText
                )
            }

            if (unpinnedItems.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.insetBg,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Semua menu yang tersedia saat ini sudah dipasang di Beranda.",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                unpinnedItems.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.insetBg,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = item.accentColor.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                                border = BorderStroke(1.dp, item.accentColor.copy(alpha = 0.35f)),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = item.accentColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.label,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = colors.textPrimary
                                    )
                                    item.badgeText?.let { badge ->
                                        Surface(
                                            shape = RoundedCornerShape(5.dp),
                                            color = Color(0xFFEF4444)
                                        ) {
                                            Text(
                                                text = badge,
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 8.5.sp,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = item.subtitle,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.sp,
                                    color = colors.textSecondary
                                )
                            }

                            Surface(
                                onClick = { onUpdateDraft(addPinnedUtility(draftPinned, item.id)) },
                                enabled = !isFull,
                                shape = RoundedCornerShape(10.dp),
                                color = if (!isFull) colors.primarySolid else palette.cardBg,
                                border = if (!isFull) null else BorderStroke(1.dp, palette.border)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = if (!isFull) Color.White else colors.textMuted,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Tambah",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp,
                                        color = if (!isFull) Color.White else colors.textMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(2.dp))

        // Action buttons: Batal & Simpan Susunan
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.border),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Batal",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
            }
            Button(
                onClick = onSave,
                enabled = draftPinned.isNotEmpty(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primarySolid,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier.weight(1.4f)
            ) {
                Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Simpan Susunan",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MiniPreviewSlot(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val clickMod = if (onClick != null) {
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .then(clickMod)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = accentColor.copy(alpha = if (isDark) 0.22f else 0.14f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.36f)),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 9.5.sp,
            lineHeight = 11.5.sp,
            color = textColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun EmptyPreviewSlot(
    border: Color,
    bg: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = bg,
            border = BorderStroke(1.dp, border),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Slot kosong",
                    tint = textColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Kosong",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 9.5.sp,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun UtilitySheetTile(
    colors: GoSummitColors,
    item: UtilityFeatureItem,
    isPinned: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .pressScale(interactionSource = interaction, pressedScale = 0.94f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = item.accentColor.copy(alpha = if (colors.isDark) 0.20f else 0.12f),
                border = BorderStroke(
                    width = 1.dp,
                    color = item.accentColor.copy(alpha = if (colors.isDark) 0.42f else 0.32f)
                ),
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = item.accentColor,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }

            if (item.badgeText != null) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFEF4444),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-5).dp)
                ) {
                    Text(
                        text = item.badgeText,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 8.5.sp,
                        lineHeight = 9.5.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            } else if (isPinned) {
                Surface(
                    shape = CircleShape,
                    color = colors.primarySolid,
                    border = BorderStroke(1.5.dp, if (colors.isDark) AlpineCardSurface else Color.White),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-3).dp)
                        .size(16.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Tampil di Beranda",
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = item.label,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.5.sp,
            lineHeight = 14.sp,
            color = colors.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
