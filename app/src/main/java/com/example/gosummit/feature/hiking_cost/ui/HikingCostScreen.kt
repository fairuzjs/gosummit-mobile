package com.example.gosummit.feature.hiking_cost.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.Formatters
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.domain.model.GasCanisterType
import com.example.gosummit.domain.model.TrailClimateCondition
import com.example.gosummit.domain.model.formatHikingLogisticsShareText
import com.example.gosummit.feature.hiking_cost.viewmodel.HikingCostUiState
import com.example.gosummit.feature.hiking_cost.viewmodel.HikingCostViewModel
import com.example.gosummit.ui.theme.AlpineCardSurface
import com.example.gosummit.ui.theme.AlpineEmeraldDark
import com.example.gosummit.ui.theme.ForestGreenLight
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.MountainBlueDark
import com.example.gosummit.ui.theme.ambientAlpineBackdrop
import com.example.gosummit.ui.theme.liquidGlass
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HikingCostScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMountainDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HikingCostViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val notifications = LocalGoSummitNotifications.current
    val colors = GoSummitThemeColors.current

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Biaya & Logistik Pendakian",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (uiState.selectedTab == 0) {
                                "Estimasi modal, patungan & tiket resmi"
                            } else {
                                "Kebutuhan air, kalori & tabung gas rombongan"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = colors.textSecondary,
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
                            tint = colors.textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Segmented Tab Switcher: Biaya | Air, Kalori & Gas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .liquidGlass(shape = RoundedCornerShape(14.dp), tier = LiquidGlassTier.Pill)
                    .padding(4.dp)
            ) {
                TabPillButton(
                    icon = Icons.Default.AccountBalanceWallet,
                    label = "Estimasi Biaya",
                    selected = uiState.selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    modifier = Modifier.weight(1f)
                )
                TabPillButton(
                    icon = Icons.Default.Restaurant,
                    label = "Air, Kalori & Gas",
                    selected = uiState.selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = colors.border)

            if (uiState.selectedTab == 0) {
                HikingCostTabContent(
                    uiState = uiState,
                    viewModel = viewModel,
                    onBookingClick = onNavigateToMountainDetail,
                    onCopyShare = { text ->
                        copyToClipboard(context, "Estimasi Biaya GoSummit", text)
                        notifications.show("Rincian biaya disalin ke clipboard", NotificationStatus.Success)
                    }
                )
            } else {
                HikingLogisticsTabContent(
                    uiState = uiState,
                    viewModel = viewModel,
                    onCopyShare = { text ->
                        copyToClipboard(context, "Rencana Logistik GoSummit", text)
                        notifications.show("Rencana logistik disalin ke clipboard", NotificationStatus.Success)
                    }
                )
            }
        }
    }
}

@Composable
private fun TabPillButton(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) AlpineEmeraldDark else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Color.White else colors.textSecondary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 12.5.sp,
            color = if (selected) Color.White else colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SharedDestinationPeopleCard(
    uiState: HikingCostUiState,
    viewModel: HikingCostViewModel
) {
    val colors = GoSummitThemeColors.current
    var isDropdownExpanded by remember { mutableStateOf(false) }
    val rupiahFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply { maximumFractionDigits = 0 }
    }
    val currentMountain = uiState.currentMountain

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = RoundedCornerShape(16.dp), tier = LiquidGlassTier.Card),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "1. Destinasi & Rombongan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                currentMountain?.let {
                    Text(
                        text = "${Formatters.formatIntegerId(it.elevationMeters)} mdpl",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.skyAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Box {
                OutlinedTextField(
                    value = if (currentMountain != null) {
                        "${currentMountain.name} (${rupiahFormat.format(currentMountain.ticketPrice)}/org)"
                    } else "Pilih Gunung",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pilih Gunung Tujuan") },
                    trailingIcon = {
                        IconButton(onClick = { isDropdownExpanded = !isDropdownExpanded }) {
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isDropdownExpanded = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.emerald,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    )
                )

                DropdownMenu(
                    expanded = isDropdownExpanded,
                    onDismissRequest = { isDropdownExpanded = false },
                    containerColor = if (colors.isDark) AlpineCardSurface else Color.White
                ) {
                    uiState.mountainOptions.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "${option.name} (${Formatters.formatIntegerId(option.elevationMeters)} mdpl) — ${rupiahFormat.format(option.ticketPrice)}",
                                    color = colors.textPrimary
                                )
                            },
                            onClick = {
                                viewModel.selectMountain(option.id)
                                isDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StepperField(
                    label = "Jumlah Pendaki",
                    valueText = "${uiState.peopleCount} Orang",
                    onDecrement = { viewModel.adjustPeople(-1) },
                    onIncrement = { viewModel.adjustPeople(1) },
                    modifier = Modifier.weight(1f)
                )
                StepperField(
                    label = "Durasi Hari",
                    valueText = "${uiState.daysCount} Hari",
                    onDecrement = { viewModel.adjustDays(-1) },
                    onIncrement = { viewModel.adjustDays(1) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HikingCostTabContent(
    uiState: HikingCostUiState,
    viewModel: HikingCostViewModel,
    onBookingClick: (String) -> Unit,
    onCopyShare: (String) -> Unit
) {
    val rupiahFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply { maximumFractionDigits = 0 }
    }
    val colors = GoSummitThemeColors.current
    val currentMountain = uiState.currentMountain
    val result = uiState.costResult
    val logistics = uiState.logisticsResult

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SharedDestinationPeopleCard(uiState = uiState, viewModel = viewModel)

            // Section 2: Transportasi PP
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(shape = RoundedCornerShape(16.dp), tier = LiquidGlassTier.Card),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "2. Transportasi PP (Rombongan)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TransportModePill(
                            icon = Icons.Default.TwoWheeler,
                            title = "Motor",
                            price = "Rp 100rb",
                            isSelected = uiState.transportMode == 0,
                            onClick = { viewModel.selectTransportMode(0) },
                            modifier = Modifier.weight(1f)
                        )
                        TransportModePill(
                            icon = Icons.Default.DirectionsCar,
                            title = "Mobil",
                            price = "Rp 450rb",
                            isSelected = uiState.transportMode == 1,
                            onClick = { viewModel.selectTransportMode(1) },
                            modifier = Modifier.weight(1f)
                        )
                        TransportModePill(
                            icon = Icons.Default.DirectionsBus,
                            title = "Elf/Bus",
                            price = "Rp 1,2jt",
                            isSelected = uiState.transportMode == 2,
                            onClick = { viewModel.selectTransportMode(2) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = uiState.extraTransportText,
                        onValueChange = viewModel::onExtraTransportChange,
                        label = { Text("Parkir & Ojek Basecamp (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.emerald,
                            unfocusedBorderColor = colors.border,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary
                        )
                    )
                }
            }

            // Section 3: Konsumsi & Logistik
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(shape = RoundedCornerShape(16.dp), tier = LiquidGlassTier.Card),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "3. Konsumsi & Logistik",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    OutlinedTextField(
                        value = uiState.foodCostPerDayText,
                        onValueChange = viewModel::onFoodCostChange,
                        label = { Text("Biaya Makan & Logistik / Orang / Hari (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.emerald,
                            unfocusedBorderColor = colors.border,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary
                        )
                    )
                }
            }

            // Section 4: Sewa Alat, Gas & Porter
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(shape = RoundedCornerShape(16.dp), tier = LiquidGlassTier.Card),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "4. Bahan Bakar, Sewa Alat & Porter",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    CheckboxRow(
                        label = "Gas Masak (${logistics.gasCanistersNeeded}× ${uiState.gasCanisterType.label})",
                        price = rupiahFormat.format(logistics.estimatedGasCostRupiah),
                        checked = uiState.includeEstimatedGas,
                        onCheckedChange = viewModel::toggleIncludeEstimatedGas
                    )
                    CheckboxRow(
                        label = "Sewa Tenda Kapasitas 4",
                        price = "Rp 80.000",
                        checked = uiState.rentTent,
                        onCheckedChange = viewModel::toggleRentTent
                    )
                    CheckboxRow(
                        label = "Cooking Set & Nesting",
                        price = "Rp 30.000",
                        checked = uiState.rentCooking,
                        onCheckedChange = viewModel::toggleRentCooking
                    )
                    CheckboxRow(
                        label = "Jasa Porter Gunung",
                        price = "Rp 350.000",
                        checked = uiState.rentPorter,
                        onCheckedChange = viewModel::toggleRentPorter
                    )
                }
            }
        }

        // Bottom Sticky Cost Result Bar
        val resultBarShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = resultBarShape, tier = LiquidGlassTier.FloatingChrome, elevationOverride = 12.dp),
            shape = resultBarShape,
            color = Color.Transparent
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (colors.isDark) Color(0xFF0F2244) else MountainBlueDark
                    ),
                    border = BorderStroke(1.dp, colors.emeraldBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PATUNGAN PER ORANG",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ForestGreenLight,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = rupiahFormat.format(result.costPerPerson),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Total ${rupiahFormat.format(result.grandTotal)} ÷ ${uiState.peopleCount} orang",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Total Ekspedisi",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                            Text(
                                text = rupiahFormat.format(result.grandTotal),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreenLight
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val shareMessage = buildString {
                                appendLine("Estimasi Biaya Pendakian GoSummit")
                                appendLine("Destinasi: ${currentMountain?.name ?: "-"}")
                                appendLine("Rombongan: ${uiState.peopleCount} Orang (${uiState.daysCount} Hari)")
                                appendLine("---------------------------------")
                                appendLine("• Tiket SIMAKSI: ${rupiahFormat.format(result.totalTickets)} (${uiState.peopleCount} pax)")
                                appendLine("• Transportasi PP: ${rupiahFormat.format(result.totalTransport)}")
                                appendLine("• Konsumsi & Makan: ${rupiahFormat.format(result.totalFood)}")
                                if (result.totalExtras > 0) {
                                    appendLine("• Gas, Sewa Alat & Jasa: ${rupiahFormat.format(result.totalExtras)}")
                                }
                                appendLine("---------------------------------")
                                appendLine("Total Estimasi: ${rupiahFormat.format(result.grandTotal)}")
                                appendLine("PATUNGAN PER ORANG: ${rupiahFormat.format(result.costPerPerson)}")
                                appendLine()
                                appendLine(formatHikingLogisticsShareText(uiState.logisticsInput, logistics))
                            }
                            onCopyShare(shareMessage)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.surfaceElevated,
                            contentColor = colors.textPrimary
                        ),
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Salin Rincian", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            if (currentMountain != null) {
                                onBookingClick(currentMountain.id)
                            }
                        },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AlpineEmeraldDark,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Booking Tiket", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun HikingLogisticsTabContent(
    uiState: HikingCostUiState,
    viewModel: HikingCostViewModel,
    onCopyShare: (String) -> Unit
) {
    val colors = GoSummitThemeColors.current
    val idLocale = remember { Locale.forLanguageTag("id-ID") }
    val rupiahFormat = remember {
        NumberFormat.getCurrencyInstance(idLocale).apply { maximumFractionDigits = 0 }
    }
    val res = uiState.logisticsResult

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = AlpineEmeraldDark,
        selectedLabelColor = Color.White,
        containerColor = colors.surfaceInset,
        labelColor = colors.textPrimary
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SharedDestinationPeopleCard(uiState = uiState, viewModel = viewModel)

        // Hero 3-Metric Summary Cards: Air, Kalori, Gas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LogisticsHeroTile(
                icon = Icons.Default.WaterDrop,
                accent = colors.skyAccent,
                title = "Air / Org / Hari",
                value = "${String.format(idLocale, "%.1f", res.waterLitersPerPersonPerDay)} L",
                subtitle = "~${res.waterBottles1500mlPerPersonPerDay} botol 1,5L",
                modifier = Modifier.weight(1f)
            )
            LogisticsHeroTile(
                icon = Icons.Default.LocalFireDepartment,
                accent = if (colors.isDark) Color(0xFFFB923C) else Color(0xFFEA580C),
                title = "Kalori / Org",
                value = "${Formatters.formatIntegerId(res.caloriesPerPersonPerDay)}",
                subtitle = "kkal / hari",
                modifier = Modifier.weight(1f)
            )
            LogisticsHeroTile(
                icon = Icons.Default.LocalGasStation,
                accent = colors.emerald,
                title = "Tabung Gas",
                value = "${res.gasCanistersNeeded} Tbg",
                subtitle = "${Formatters.formatIntegerId(res.totalGasGrams)} g total",
                modifier = Modifier.weight(1f)
            )
        }

        // Physical & Trail Profile Controls
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(16.dp), tier = LiquidGlassTier.Card),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "2. Profil Fisik & Aktivitas Pendakian",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StepperField(
                        label = "Berat Badan Rata2",
                        valueText = "${uiState.averageBodyWeightKg} kg",
                        onDecrement = { viewModel.adjustBodyWeight(-5) },
                        onIncrement = { viewModel.adjustBodyWeight(5) },
                        modifier = Modifier.weight(1f)
                    )
                    StepperField(
                        label = "Jalan / Hari",
                        valueText = "${uiState.hikingHoursPerDay} jam",
                        onDecrement = { viewModel.adjustHikingHours(-1) },
                        onIncrement = { viewModel.adjustHikingHours(1) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StepperField(
                        label = "Beban Carrier",
                        valueText = "${uiState.packWeightKg} kg",
                        onDecrement = { viewModel.adjustPackWeight(-1) },
                        onIncrement = { viewModel.adjustPackWeight(1) },
                        modifier = Modifier.weight(1f)
                    )
                    StepperField(
                        label = "Masak / Hari",
                        valueText = "${uiState.cookingSessionsPerDay}× sesi",
                        onDecrement = { viewModel.selectCookingSessions(uiState.cookingSessionsPerDay - 1) },
                        onIncrement = { viewModel.selectCookingSessions(uiState.cookingSessionsPerDay + 1) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Kondisi Cuaca Jalur",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TrailClimateCondition.entries.forEach { climate ->
                            FilterChip(
                                selected = uiState.climate == climate,
                                onClick = { viewModel.selectClimate(climate) },
                                label = {
                                    Text(
                                        climate.label.substringBefore(" /"),
                                        fontSize = 11.5.sp,
                                        maxLines = 1
                                    )
                                },
                                colors = chipColors,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Jenis Tabung Gas",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GasCanisterType.entries.forEach { canister ->
                            FilterChip(
                                selected = uiState.gasCanisterType == canister,
                                onClick = { viewModel.selectGasType(canister) },
                                label = { Text(canister.label, fontSize = 12.sp, maxLines = 1) },
                                colors = chipColors,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Detailed Breakdown Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(16.dp), tier = LiquidGlassTier.Card),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rincian Kebutuhan Rombongan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    if (res.highAltitudeBoostApplied) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.infoBg,
                            border = BorderStroke(1.dp, colors.infoBorder)
                        ) {
                            Text(
                                text = "Koreksi >2.500 mdpl",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.infoText,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                BreakdownRow(
                    label = "Total Air Tim (${uiState.peopleCount} org × ${uiState.daysCount} hr)",
                    value = "${String.format(idLocale, "%.1f", res.totalTeamWaterLiters)} L (${String.format(idLocale, "%.1f", res.totalWaterWeightKg)} kg)"
                )
                BreakdownRow(
                    label = "Intensitas Mendaki (MET Efektif)",
                    value = "${String.format(idLocale, "%.2f", res.effectiveMet)} MET"
                )
                BreakdownRow(
                    label = "Total Energi Rombongan",
                    value = "${Formatters.formatIntegerId(res.totalTeamCalories)} kkal"
                )
                BreakdownRow(
                    label = "Estimasi Biaya Gas (${res.gasCanistersNeeded} tabung)",
                    value = rupiahFormat.format(res.estimatedGasCostRupiah)
                )

                HorizontalDivider(color = colors.border)

                Text(
                    text = "Target Nutrisi Harian / Pendaki (55% Karbo · 25% Lemak · 20% Protein)",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MacroPill("Karbohidrat", "${res.carbsGramsPerPersonPerDay} g", colors.infoBg, colors.infoText, Modifier.weight(1f))
                    MacroPill("Lemak Sehat", "${res.fatGramsPerPersonPerDay} g", colors.warningBg, colors.warningText, Modifier.weight(1f))
                    MacroPill("Protein", "${res.proteinGramsPerPersonPerDay} g", colors.emeraldBg, colors.emeraldText, Modifier.weight(1f))
                }

                Text(
                    text = "Tips: Bawa cadangan air minimal 15% (sudah termasuk), kombinasikan karbohidrat kompleks (beras/oat/roti) dengan camilan cepat serap (madu, cokelat, kurma, kacang) selama perjalanan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }

        Button(
            onClick = { onCopyShare(formatHikingLogisticsShareText(uiState.logisticsInput, res)) },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AlpineEmeraldDark,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(vertical = 13.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Salin Daftar Logistik Air, Kalori & Gas", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun LogisticsHeroTile(
    icon: ImageVector,
    accent: Color,
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    val shape = RoundedCornerShape(18.dp)
    Surface(
        shape = shape,
        color = Color.Transparent,
        modifier = modifier.liquidGlass(shape = shape, tier = LiquidGlassTier.Card)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.5.sp,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = colors.textPrimary,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String) {
    val colors = GoSummitThemeColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
    }
}

@Composable
private fun MacroPill(
    label: String,
    value: String,
    bg: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = textColor)
            Text(label, fontSize = 10.sp, color = textColor.copy(alpha = 0.85f), maxLines = 1)
        }
    }
}

@Composable
private fun StepperField(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary, maxLines = 1)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                .background(colors.surfaceInset)
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDecrement, modifier = Modifier.size(28.dp)) {
                Text("−", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.textPrimary)
            }
            Text(valueText, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.textPrimary, maxLines = 1)
            IconButton(onClick = onIncrement, modifier = Modifier.size(28.dp)) {
                Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.emeraldText)
            }
        }
    }
}

@Composable
private fun TransportModePill(
    icon: ImageVector,
    title: String,
    price: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) colors.emeraldBg else colors.surfaceInset,
        border = BorderStroke(1.dp, if (isSelected) colors.emerald else colors.border)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) colors.emeraldText else colors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp,
                color = if (isSelected) colors.emeraldText else colors.textPrimary
            )
            Text(text = price, fontSize = 9.sp, color = colors.textSecondary)
        }
    }
}

@Composable
private fun CheckboxRow(
    label: String,
    price: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = GoSummitThemeColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = colors.emerald,
                    checkmarkColor = Color.White,
                    uncheckedColor = colors.textMuted
                )
            )
            Text(text = label, fontSize = 12.sp, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(
            text = "+$price",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textSecondary
        )
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}
