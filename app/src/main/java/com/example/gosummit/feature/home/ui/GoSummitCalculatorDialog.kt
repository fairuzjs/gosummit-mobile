package com.example.gosummit.feature.home.ui

import com.example.gosummit.core.common.GoSummitDialog
import com.example.gosummit.core.common.LocalGoSummitNotifications
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.ui.theme.AlpineEmeraldDark
import com.example.gosummit.ui.theme.ForestGreenLight
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.MountainBlueDark
import java.text.NumberFormat
import java.util.Locale

/**
 * Data model for mountain option in cost calculator.
 */
data class MountainCostOption(
    val id: String,
    val name: String,
    val ticketPrice: Double
)

/**
 * Result model for hiking cost calculation.
 */
data class HikingCostCalculationResult(
    val totalTickets: Double,
    val totalTransport: Double,
    val totalFood: Double,
    val totalExtras: Double,
    val grandTotal: Double,
    val costPerPerson: Double
)

/**
 * Calculation logic for hiking cost estimator.
 */
fun calculateHikingCost(
    ticketPrice: Double,
    peopleCount: Int,
    daysCount: Int,
    transportBaseCost: Double,
    extraTransportCost: Double,
    foodCostPerDay: Double,
    tentCost: Double,
    cookingCost: Double,
    porterCost: Double
): HikingCostCalculationResult {
    val safePeople = peopleCount.coerceAtLeast(1)
    val safeDays = daysCount.coerceAtLeast(1)

    val totalTickets = ticketPrice * safePeople
    val totalTransport = transportBaseCost + extraTransportCost
    val totalFood = foodCostPerDay * safeDays * safePeople
    val totalExtras = tentCost + cookingCost + porterCost

    val grandTotal = totalTickets + totalTransport + totalFood + totalExtras
    val costPerPerson = grandTotal / safePeople

    return HikingCostCalculationResult(
        totalTickets = totalTickets,
        totalTransport = totalTransport,
        totalFood = totalFood,
        totalExtras = totalExtras,
        grandTotal = grandTotal,
        costPerPerson = costPerPerson
    )
}

/**
 * Pure arithmetic engine for standard calculator.
 */
class StandardCalculatorEngine {
    var display: String by mutableStateOf("0")
        private set
    var history: String by mutableStateOf("")
        private set
    var activeOp: String? by mutableStateOf(null)
        private set

    private var previousValue: Double? = null
    private var pendingOp: String? = null
    private var isNewInput: Boolean = true

    fun inputDigit(digit: String) {
        activeOp = null
        if (isNewInput || display == "0" || display == "Error") {
            display = digit
            isNewInput = false
        } else {
            if (display.length < 12) {
                display += digit
            }
        }
    }

    fun inputDecimal() {
        activeOp = null
        if (isNewInput || display == "Error") {
            display = "0."
            isNewInput = false
        } else if (!display.contains(".")) {
            display += "."
        }
    }

    fun toggleSign() {
        if (display == "0" || display == "Error") return
        display = if (display.startsWith("-")) {
            display.substring(1)
        } else {
            "-$display"
        }
    }

    fun clearEntry() {
        display = "0"
        isNewInput = true
    }

    fun clearAll() {
        display = "0"
        history = ""
        activeOp = null
        previousValue = null
        pendingOp = null
        isNewInput = true
    }

    fun backspace() {
        if (isNewInput || display == "Error" || display.length <= 1) {
            display = "0"
            isNewInput = true
        } else {
            display = display.dropLast(1)
            if (display == "-" || display.isEmpty()) {
                display = "0"
                isNewInput = true
            }
        }
    }

    fun inputPercentage() {
        val current = display.toDoubleOrNull() ?: return
        val result = current / 100.0
        display = formatResult(result)
        isNewInput = true
    }

    fun inputOperator(op: String) {
        val current = display.toDoubleOrNull() ?: return

        if (previousValue != null && pendingOp != null && !isNewInput) {
            calculateResult()
        }

        previousValue = display.toDoubleOrNull()
        pendingOp = op
        activeOp = op
        history = "${formatDisplay(display)} $op"
        isNewInput = true
    }

    fun calculateResult() {
        val prev = previousValue ?: return
        val op = pendingOp ?: return
        val current = display.toDoubleOrNull() ?: return

        val result = when (op) {
            "+" -> prev + current
            "−", "-" -> prev - current
            "×", "*" -> prev * current
            "÷", "/" -> {
                if (current == 0.0) {
                    display = "Error"
                    history = ""
                    previousValue = null
                    pendingOp = null
                    isNewInput = true
                    return
                }
                prev / current
            }
            else -> return
        }

        val prevFormatted = formatDisplay(formatResult(prev))
        val currentFormatted = formatDisplay(formatResult(current))
        history = "$prevFormatted $op $currentFormatted ="
        display = formatResult(result)
        activeOp = null
        previousValue = null
        pendingOp = null
        isNewInput = true
    }

    private fun formatResult(num: Double): String {
        return if (num % 1.0 == 0.0 && num < 1e12 && num > -1e12) {
            num.toLong().toString()
        } else {
            String.format(Locale.US, "%.8f", num).trimEnd('0').trimEnd('.')
        }
    }

    fun formatDisplay(numStr: String): String {
        if (numStr == "Error") return "Error"
        return try {
            val parts = numStr.split(".")
            val intPart = parts[0].toLongOrNull() ?: return numStr
            val formattedInt = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(intPart)
            if (parts.size > 1) "$formattedInt,${parts[1]}" else formattedInt
        } catch (_: Exception) {
            numStr
        }
    }
}

/**
 * Main GoSummit Dual-Tab Calculator Dialog.
 */
@Composable
fun GoSummitCalculatorDialog(
    mountains: List<Mountain>,
    onDismiss: () -> Unit,
    onNavigateToMountainDetail: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Hiking Cost, 1: Standard Calculator
    val context = LocalContext.current
    val notifications = LocalGoSummitNotifications.current
    val colors = GoSummitThemeColors.current

    // Default mountains options
    val mountainOptions = remember(mountains) {
        if (mountains.isNotEmpty()) {
            mountains.map {
                val price = when (it.id.lowercase()) {
                    "rinjani" -> 250000.0
                    "semeru" -> 180000.0
                    "merbabu" -> 175000.0
                    "prau" -> 50000.0
                    "gede" -> 60000.0
                    "sindoro" -> 75000.0
                    else -> 100000.0
                }
                MountainCostOption(it.id, it.name, price)
            }
        } else {
            listOf(
                MountainCostOption("merbabu", "Gunung Merbabu", 175000.0),
                MountainCostOption("rinjani", "Gunung Rinjani", 250000.0),
                MountainCostOption("semeru", "Gunung Semeru", 180000.0),
                MountainCostOption("prau", "Gunung Prau", 50000.0),
                MountainCostOption("gede", "Gunung Gede Pangrango", 60000.0),
                MountainCostOption("sindoro", "Gunung Sindoro", 75000.0)
            )
        }
    }

    GoSummitDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // 1. Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.emeraldBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🧮", fontSize = 20.sp)
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Kalkulator GoSummit",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "DUAL-MODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.sp,
                                    color = colors.emeraldText,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(colors.emeraldBg)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = if (selectedTab == 0) "Estimasi modal & iuran patungan" else "Kalkulator digital matematika standar",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = colors.textSecondary
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = colors.textSecondary
                        )
                    }
                }

                // 2. Segmented Dual-Tab Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                        .padding(4.dp)
                ) {
                    // Tab 0: Biaya Pendakian
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selectedTab == 0) AlpineEmeraldDark else Color.Transparent)
                            .clickable { selectedTab = 0 }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🏔️ Biaya Pendakian",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (selectedTab == 0) Color.White else colors.textSecondary
                        )
                    }

                    // Tab 1: Kalkulator Standar
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selectedTab == 1) AlpineEmeraldDark else Color.Transparent)
                            .clickable { selectedTab = 1 }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🔢 Kalkulator Standar",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (selectedTab == 1) Color.White else colors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = colors.border)

                // 3. Tab Content
                Box(modifier = Modifier.fillMaxSize()) {
                    if (selectedTab == 0) {
                        HikingCostTab(
                            mountainOptions = mountainOptions,
                            onBookingClick = { mountainId ->
                                onDismiss()
                                onNavigateToMountainDetail(mountainId)
                            },
                            onCopyShare = { shareText ->
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Estimasi Biaya GoSummit", shareText)
                                clipboard.setPrimaryClip(clip)
                                notifications.show("Rincian estimasi disalin ke clipboard!")
                            }
                        )
                    } else {
                        StandardCalculatorTab()
                    }
                }
            }
        }
    }
}

/**
 * TAB 1: Hiking Cost Estimator Component.
 */
@Composable
private fun HikingCostTab(
    mountainOptions: List<MountainCostOption>,
    onBookingClick: (String) -> Unit,
    onCopyShare: (String) -> Unit
) {
    var selectedMountainIndex by remember { mutableIntStateOf(0) }
    var isDropdownExpanded by remember { mutableStateOf(false) }

    var peopleCount by remember { mutableIntStateOf(4) }
    var daysCount by remember { mutableIntStateOf(2) }

    // Transport (0: Motor, 1: Mobil, 2: Elf)
    var transportMode by remember { mutableIntStateOf(1) }
    var extraTransportText by remember { mutableStateOf("60000") }

    // Food
    var foodPerDayText by remember { mutableStateOf("50000") }

    // Extras
    var rentTent by remember { mutableStateOf(false) }
    var rentCooking by remember { mutableStateOf(false) }
    var rentPorter by remember { mutableStateOf(false) }

    val currentMountain = mountainOptions.getOrElse(selectedMountainIndex) {
        mountainOptions.firstOrNull() ?: MountainCostOption("merbabu", "Gunung Merbabu", 175000.0)
    }

    val transportBaseCost = when (transportMode) {
        0 -> 100000.0
        1 -> 450000.0
        else -> 1200000.0
    }
    val extraTransportCost = extraTransportText.toDoubleOrNull() ?: 0.0
    val foodCostPerDay = foodPerDayText.toDoubleOrNull() ?: 0.0

    val tentCost = if (rentTent) 80000.0 else 0.0
    val cookingCost = if (rentCooking) 30000.0 else 0.0
    val porterCost = if (rentPorter) 350000.0 else 0.0

    val result = remember(
        currentMountain, peopleCount, daysCount, transportBaseCost,
        extraTransportCost, foodCostPerDay, tentCost, cookingCost, porterCost
    ) {
        calculateHikingCost(
            ticketPrice = currentMountain.ticketPrice,
            peopleCount = peopleCount,
            daysCount = daysCount,
            transportBaseCost = transportBaseCost,
            extraTransportCost = extraTransportCost,
            foodCostPerDay = foodCostPerDay,
            tentCost = tentCost,
            cookingCost = cookingCost,
            porterCost = porterCost
        )
    }

    val rupiahFormat = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply { maximumFractionDigits = 0 } }
    val colors = GoSummitThemeColors.current

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // Section 1: Destinasi & Anggota
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.surfaceInset),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, colors.border)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🏔️ 1. Destinasi & Rombongan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Tiket SIMAKSI",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.skyAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Dropdown Gunung
                    Box {
                        OutlinedTextField(
                            value = "${currentMountain.name} (${rupiahFormat.format(currentMountain.ticketPrice)}/org)",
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
                            containerColor = colors.surface
                        ) {
                            mountainOptions.forEachIndexed { index, option ->
                                DropdownMenuItem(
                                    text = { Text("${option.name} — ${rupiahFormat.format(option.ticketPrice)}", color = colors.textPrimary) },
                                    onClick = {
                                        selectedMountainIndex = index
                                        isDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Counter Orang & Durasi
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Jumlah Orang
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Jumlah Pendaki", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                    .background(colors.surface)
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { if (peopleCount > 1) peopleCount-- },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Text("−", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.textPrimary)
                                }
                                Text("$peopleCount Orang", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.textPrimary)
                                IconButton(
                                    onClick = { if (peopleCount < 20) peopleCount++ },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.emeraldText)
                                }
                            }
                        }

                        // Durasi Hari
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Durasi Hari", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                    .background(colors.surface)
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { if (daysCount > 1) daysCount-- },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Text("−", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.textPrimary)
                                }
                                Text("$daysCount Hari", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.textPrimary)
                                IconButton(
                                    onClick = { if (daysCount < 7) daysCount++ },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.emeraldText)
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Transportasi PP
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.surfaceInset),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, colors.border)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "🚐 2. Transportasi PP (Rombongan)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    // Pilihan Moda Transportasi
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TransportModePill(
                            icon = Icons.Default.TwoWheeler,
                            title = "Motor",
                            price = "Rp 100rb",
                            isSelected = transportMode == 0,
                            onClick = { transportMode = 0 },
                            modifier = Modifier.weight(1f)
                        )
                        TransportModePill(
                            icon = Icons.Default.DirectionsCar,
                            title = "Mobil",
                            price = "Rp 450rb",
                            isSelected = transportMode == 1,
                            onClick = { transportMode = 1 },
                            modifier = Modifier.weight(1f)
                        )
                        TransportModePill(
                            icon = Icons.Default.DirectionsBus,
                            title = "Elf/Bus",
                            price = "Rp 1.2jt",
                            isSelected = transportMode == 2,
                            onClick = { transportMode = 2 },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Biaya Parkir & Ojek Basecamp
                    OutlinedTextField(
                        value = extraTransportText,
                        onValueChange = { extraTransportText = it.filter { char -> char.isDigit() } },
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
                colors = CardDefaults.cardColors(containerColor = colors.surfaceInset),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, colors.border)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "🍲 3. Konsumsi & Logistik",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    OutlinedTextField(
                        value = foodPerDayText,
                        onValueChange = { foodPerDayText = it.filter { char -> char.isDigit() } },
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

            // Section 4: Sewa Alat & Jasa
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.surfaceInset),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, colors.border)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "🏕️ 4. Sewa Alat & Porter (Opsional)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    CheckboxRow(
                        label = "Sewa Tenda Kapasitas 4",
                        price = "Rp 80.000",
                        checked = rentTent,
                        onCheckedChange = { rentTent = it }
                    )
                    CheckboxRow(
                        label = "Cooking Set & Nesting",
                        price = "Rp 30.000",
                        checked = rentCooking,
                        onCheckedChange = { rentCooking = it }
                    )
                    CheckboxRow(
                        label = "Jasa Porter Gunung",
                        price = "Rp 350.000",
                        checked = rentPorter,
                        onCheckedChange = { rentPorter = it }
                    )
                }
            }
        }

        // Bottom Result Bar (Sticky)
        Surface(
            tonalElevation = if (colors.isDark) 0.dp else 6.dp,
            border = BorderStroke(1.dp, colors.border),
            color = colors.surface
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Gradient Summary Card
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
                                text = "Total ${rupiahFormat.format(result.grandTotal)} ÷ $peopleCount orang",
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

                // Action Buttons (Salin & Booking)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val shareMessage = buildString {
                                appendLine("🏔️ *Estimasi Biaya Pendakian GoSummit*")
                                appendLine("🎯 Destinasi: ${currentMountain.name}")
                                appendLine("👥 Rombongan: $peopleCount Orang ($daysCount Hari)")
                                appendLine("---------------------------------")
                                appendLine("• Tiket SIMAKSI: ${rupiahFormat.format(result.totalTickets)} ($peopleCount pax)")
                                appendLine("• Transportasi PP: ${rupiahFormat.format(result.totalTransport)}")
                                appendLine("• Konsumsi & Makan: ${rupiahFormat.format(result.totalFood)}")
                                if (result.totalExtras > 0) {
                                    appendLine("• Sewa Alat & Jasa: ${rupiahFormat.format(result.totalExtras)}")
                                }
                                appendLine("---------------------------------")
                                appendLine("💰 Total Estimasi: ${rupiahFormat.format(result.grandTotal)}")
                                appendLine("👉 *PATUNGAN PER ORANG: ${rupiahFormat.format(result.costPerPerson)}*")
                                appendLine()
                                appendLine("_Dihitung otomatis via GoSummit Hiking Calculator_")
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
                        onClick = { onBookingClick(currentMountain.id) },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AlpineEmeraldDark,
                            contentColor = Color.White
                        )
                    ) {
                        Text("🎟️ Booking Tiket", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * TAB 2: Standard Calculator Component (Windows Layout Style).
 */
@Composable
private fun StandardCalculatorTab() {
    val engine = remember { StandardCalculatorEngine() }
    val colors = GoSummitThemeColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Calculator Display
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceInset),
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = engine.history.ifBlank { " " },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = engine.formatDisplay(engine.display),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Keypad Grid (4 columns x 5 rows)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1: %, CE, C, Backspace
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcKeyButton("%", isOp = true, modifier = Modifier.weight(1f)) { engine.inputPercentage() }
                CalcKeyButton("CE", modifier = Modifier.weight(1f)) { engine.clearEntry() }
                CalcKeyButton("C", isAlert = true, modifier = Modifier.weight(1f)) { engine.clearAll() }
                CalcKeyButton("⌫", modifier = Modifier.weight(1f)) { engine.backspace() }
            }

            // Row 2: 7, 8, 9, ÷
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcKeyButton("7", modifier = Modifier.weight(1f)) { engine.inputDigit("7") }
                CalcKeyButton("8", modifier = Modifier.weight(1f)) { engine.inputDigit("8") }
                CalcKeyButton("9", modifier = Modifier.weight(1f)) { engine.inputDigit("9") }
                CalcKeyButton("÷", isOp = true, modifier = Modifier.weight(1f)) { engine.inputOperator("÷") }
            }

            // Row 3: 4, 5, 6, ×
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcKeyButton("4", modifier = Modifier.weight(1f)) { engine.inputDigit("4") }
                CalcKeyButton("5", modifier = Modifier.weight(1f)) { engine.inputDigit("5") }
                CalcKeyButton("6", modifier = Modifier.weight(1f)) { engine.inputDigit("6") }
                CalcKeyButton("×", isOp = true, modifier = Modifier.weight(1f)) { engine.inputOperator("×") }
            }

            // Row 4: 1, 2, 3, −
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcKeyButton("1", modifier = Modifier.weight(1f)) { engine.inputDigit("1") }
                CalcKeyButton("2", modifier = Modifier.weight(1f)) { engine.inputDigit("2") }
                CalcKeyButton("3", modifier = Modifier.weight(1f)) { engine.inputDigit("3") }
                CalcKeyButton("−", isOp = true, modifier = Modifier.weight(1f)) { engine.inputOperator("−") }
            }

            // Row 5: ±, 0, ,, =
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcKeyButton("±", modifier = Modifier.weight(1f)) { engine.toggleSign() }
                CalcKeyButton("0", modifier = Modifier.weight(1f)) { engine.inputDigit("0") }
                CalcKeyButton(",", modifier = Modifier.weight(1f)) { engine.inputDecimal() }
                CalcKeyButton("=", isPrimary = true, modifier = Modifier.weight(1f)) { engine.calculateResult() }
            }
        }
    }
}

@Composable
private fun CalcKeyButton(
    label: String,
    modifier: Modifier = Modifier,
    isOp: Boolean = false,
    isAlert: Boolean = false,
    isPrimary: Boolean = false,
    onClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val bgColor = when {
        isPrimary -> AlpineEmeraldDark
        isAlert -> colors.dangerBg
        isOp -> colors.emeraldBg
        else -> colors.surfaceElevated
    }

    val contentColor = when {
        isPrimary -> Color.White
        isAlert -> colors.dangerText
        isOp -> colors.emeraldText
        else -> colors.textPrimary
    }

    Surface(
        onClick = onClick,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(
            1.dp,
            when {
                isPrimary -> colors.emerald
                isAlert -> colors.dangerBorder
                isOp -> colors.emeraldBorder
                else -> colors.border
            }
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = if (label.length > 2) 14.sp else 18.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                fontFamily = FontFamily.Monospace
            )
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
        color = if (isSelected) colors.emeraldBg else colors.surface,
        border = BorderStroke(
            1.dp,
            if (isSelected) colors.emerald else colors.border
        )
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
            Text(
                text = price,
                fontSize = 9.sp,
                color = colors.textSecondary
            )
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
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = colors.emerald,
                    checkmarkColor = Color.White,
                    uncheckedColor = colors.textMuted
                )
            )
            Text(text = label, fontSize = 12.sp, color = colors.textPrimary)
        }
        Text(
            text = "+$price",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textSecondary
        )
    }
}
