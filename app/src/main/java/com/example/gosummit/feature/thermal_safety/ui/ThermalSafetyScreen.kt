package com.example.gosummit.feature.thermal_safety.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.Formatters
import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitModalVisibility
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.domain.model.HypothermiaRiskLevel
import com.example.gosummit.domain.model.SummitTimeOfDay
import com.example.gosummit.domain.model.ThermalWeatherCondition
import com.example.gosummit.domain.model.formatThermalSafetyShareText
import com.example.gosummit.feature.thermal_safety.viewmodel.ThermalSafetyViewModel
import com.example.gosummit.ui.theme.AlpineCardSurface
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.ambientAlpineBackdrop
import com.example.gosummit.ui.theme.liquidGlass
import java.util.Locale
import kotlin.math.roundToInt

private const val FORMULA_INFO_TEXT =
    "1. Environmental Lapse Rate:\n" +
        "Suhu udara turun rata-rata 0,65°C setiap kenaikan 100 meter (udara kering/normal) atau 0,55°C/100m (udara lembap/berkabut), ditambah koreksi pendinginan radiatif malam hari (−4°C saat summit attack).\n\n" +
        "2. Wind Chill Index (Formula NWS):\n" +
        "Menghitung suhu terasa pada kulit akibat hembusan angin ketika suhu udara ≤ 10°C dan kecepatan angin > 4,8 km/jam.\n\n" +
        "3. Faktor Basah / Hujan:\n" +
        "Pakaian basah menghilangkan panas tubuh hingga 25× lebih cepat, sehingga kondisi hujan otomatis menaikkan tingkat kewaspadaan hipotermia."

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThermalSafetyScreen(
    onNavigateBack: () -> Unit,
    viewModel: ThermalSafetyViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val notifications = LocalGoSummitNotifications.current
    val idLocale = remember { Locale.forLanguageTag("id-ID") }

    var showDropdown by remember { mutableStateOf(false) }
    var showFormulaDialog by remember { mutableStateOf(false) }
    var showFirstAid by rememberSaveable { mutableStateOf(false) }

    val result = state.result
    val riskAccent = when (result.riskLevel) {
        HypothermiaRiskLevel.LOW -> Color(0xFF10B981)
        HypothermiaRiskLevel.MODERATE -> Color(0xFFF59E0B)
        HypothermiaRiskLevel.HIGH -> Color(0xFFF97316)
        HypothermiaRiskLevel.CRITICAL -> Color(0xFFEF4444)
    }
    val heroGradient = when (result.riskLevel) {
        HypothermiaRiskLevel.LOW -> listOf(Color(0xFF0B2C38), Color(0xFF124D5C))
        HypothermiaRiskLevel.MODERATE -> listOf(Color(0xFF18294A), Color(0xFF284A73))
        HypothermiaRiskLevel.HIGH -> listOf(Color(0xFF3A1C12), Color(0xFF6B2D16))
        HypothermiaRiskLevel.CRITICAL -> listOf(Color(0xFF3B0D18), Color(0xFF6E1728))
    }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = colors.primarySolid,
        selectedLabelColor = Color.White,
        containerColor = colors.surfaceInset,
        labelColor = colors.textPrimary
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Suhu Puncak & Hipotermia",
                            fontWeight = FontWeight.Bold,
                            color = colors.headerContent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Lapse Rate, Wind Chill & Layering Pakaian",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.headerSubtitle
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali", tint = colors.headerContent)
                    }
                },
                actions = {
                    IconButton(onClick = { showFormulaDialog = true }) {
                        Icon(Icons.Default.Info, "Penjelasan rumus", tint = colors.skyAccent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
        ) {
            // 1. Hero Thermal Summary Card
            item(key = "thermal_hero") {
                val heroShape = RoundedCornerShape(26.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(heroShape)
                        .background(Brush.linearGradient(heroGradient))
                        .liquidGlass(
                            shape = heroShape,
                            tier = LiquidGlassTier.Card,
                            tintOverride = Color.Transparent,
                            borderOverride = riskAccent.copy(alpha = 0.45f)
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = riskAccent.copy(alpha = 0.24f),
                                border = BorderStroke(1.dp, riskAccent.copy(alpha = 0.65f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (result.riskLevel.ordinal >= 2) Icons.Default.Warning else Icons.Default.AcUnit,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = result.riskLevel.label.uppercase(Locale.ROOT),
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Text(
                                text = "+${Formatters.formatIntegerId(result.elevationGainMeters)} m",
                                fontFamily = JetBrainsMonoFontFamily,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "Suhu Terasa (Wind Chill)",
                                    color = Color.White.copy(alpha = 0.78f),
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = "${String.format(idLocale, "%.1f", result.windChillCelsius)}°C",
                                    fontSize = 54.sp,
                                    fontWeight = FontWeight.Light,
                                    color = Color.White,
                                    lineHeight = 56.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Suhu Udara Puncak",
                                    color = Color.White.copy(alpha = 0.72f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = "${String.format(idLocale, "%.1f", result.summitAirTempCelsius)}°C",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = riskAccent
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Sleeping Bag ≤ ${result.recommendedSleepingBagComfortCelsius}°C",
                                    color = Color.White.copy(alpha = 0.90f),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Text(
                            text = result.riskLevel.summary,
                            color = Color.White.copy(alpha = 0.88f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // 2. Mountain Selector + Optional Live Weather Auto-Fill
            item(key = "thermal_mountain_selector") {
                ThermalPanel {
                    Text(
                        text = "1. Gunung & Ketinggian",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    Box {
                        OutlinedTextField(
                            value = "${state.mountainName} (${Formatters.formatIntegerId(state.summitElevationMeters)} mdpl)",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Pilih Gunung Referensi") },
                            trailingIcon = {
                                IconButton(onClick = { showDropdown = !showDropdown }) {
                                    Icon(Icons.Default.ArrowDropDown, null)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDropdown = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.skyAccent,
                                unfocusedBorderColor = colors.border,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary
                            )
                        )
                        DropdownMenu(
                            expanded = showDropdown,
                            onDismissRequest = { showDropdown = false },
                            containerColor = if (colors.isDark) AlpineCardSurface else Color.White
                        ) {
                            state.mountainPresets.forEach { preset ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "${preset.name} (${Formatters.formatIntegerId(preset.basecampElevationMeters)} → ${Formatters.formatIntegerId(preset.summitElevationMeters)} mdpl)",
                                            color = colors.textPrimary
                                        )
                                    },
                                    onClick = {
                                        viewModel.selectMountain(preset)
                                        showDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    if (state.canAutoFillWeather) {
                        OutlinedButton(
                            onClick = viewModel::autoFillFromLiveWeather,
                            enabled = !state.fetchingWeather,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.infoBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (state.fetchingWeather) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = colors.skyAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Mengambil cuaca terkini…", color = colors.textSecondary)
                            } else {
                                Icon(Icons.Default.CloudSync, null, tint = colors.skyAccent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Isi Otomatis dari Cuaca Terkini", color = colors.skyAccent, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    state.weatherSyncMessage?.let { msg ->
                        Text(text = msg, style = MaterialTheme.typography.labelSmall, color = colors.infoText)
                    }

                    SliderRow(
                        label = "Elevasi Basecamp",
                        valueLabel = "${Formatters.formatIntegerId(state.basecampElevationMeters)} mdpl",
                        value = state.basecampElevationMeters.toFloat(),
                        range = 200f..3000f,
                        onValueChange = { viewModel.setBasecampElevation((it / 50f).roundToInt() * 50) }
                    )

                    SliderRow(
                        label = "Elevasi Puncak / Target",
                        valueLabel = "${Formatters.formatIntegerId(state.summitElevationMeters)} mdpl",
                        value = state.summitElevationMeters.toFloat(),
                        range = (state.basecampElevationMeters + 100).toFloat()..4900f,
                        onValueChange = { viewModel.setSummitElevation((it / 50f).roundToInt() * 50) }
                    )
                }
            }

            // 3. Temperature, Wind, Weather & Time Controls
            item(key = "thermal_conditions") {
                ThermalPanel {
                    Text(
                        text = "2. Parameter Suhu, Angin & Cuaca",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    SliderRow(
                        label = "Suhu di Basecamp",
                        valueLabel = "${String.format(idLocale, "%.0f", state.basecampTempCelsius)}°C",
                        value = state.basecampTempCelsius,
                        range = 5f..35f,
                        onValueChange = { viewModel.setBasecampTemp(it.roundToInt().toFloat()) }
                    )

                    SliderRow(
                        label = "Kecepatan Angin Puncak",
                        valueLabel = "${state.summitWindSpeedKmh.roundToInt()} km/jam",
                        value = state.summitWindSpeedKmh,
                        range = 0f..80f,
                        onValueChange = { viewModel.setSummitWindSpeed(it.roundToInt().toFloat()) }
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Kondisi Cuaca", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThermalWeatherCondition.entries.forEach { cond ->
                                FilterChip(
                                    selected = state.weatherCondition == cond,
                                    onClick = { viewModel.selectWeatherCondition(cond) },
                                    label = {
                                        Text(cond.label.substringBefore(" /"), fontSize = 11.5.sp, maxLines = 1)
                                    },
                                    colors = chipColors,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Waktu Aktivitas", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SummitTimeOfDay.entries.forEach { tod ->
                                FilterChip(
                                    selected = state.timeOfDay == tod,
                                    onClick = { viewModel.selectTimeOfDay(tod) },
                                    label = { Text(tod.label, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    colors = chipColors,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 4. 3-Elevation Temperature Profile
            item(key = "thermal_profile") {
                ThermalPanel {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Terrain, null, tint = colors.skyAccent, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Profil Suhu per Elevasi",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        result.elevationProfile.forEach { point ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.surfaceInset,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(point.label, fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 13.sp)
                                        Text(
                                            "${Formatters.formatIntegerId(point.elevationMeters)} mdpl",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Udara", fontSize = 10.sp, color = colors.textMuted)
                                            Text(
                                                "${String.format(idLocale, "%.1f", point.airTempCelsius)}°C",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.textPrimary,
                                                fontSize = 13.sp
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Terasa", fontSize = 10.sp, color = colors.textMuted)
                                            Text(
                                                "${String.format(idLocale, "%.1f", point.windChillCelsius)}°C",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = colors.skyAccent,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Sleeping Bag & 3-Layer Checklist
            item(key = "thermal_layering") {
                ThermalPanel {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Bedtime, null, tint = colors.emerald, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Rekomendasi Sleeping Bag & Layering",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.infoBg,
                        border = BorderStroke(1.dp, colors.infoBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Thermostat, null, tint = colors.infoText, modifier = Modifier.size(22.dp))
                            Column {
                                Text(
                                    text = "Target Sleeping Bag: Comfort Rating ≤ ${result.recommendedSleepingBagComfortCelsius}°C",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.infoText
                                )
                                Text(
                                    text = "Disertai margin keamanan 3°C di bawah estimasi suhu udara puncak.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        result.layeringChecklist.forEach { item ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.emerald,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 6. Expandable Hypothermia First-Aid Guide
            item(key = "thermal_first_aid") {
                ThermalPanel {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showFirstAid = !showFirstAid },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.HealthAndSafety, null, tint = colors.dangerText, modifier = Modifier.size(22.dp))
                            Column {
                                Text(
                                    text = "Kenali Gejala & Penanganan Hipotermia",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Panduan darurat cepat di jalur pendakian",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = if (showFirstAid) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = colors.textSecondary
                        )
                    }

                    AnimatedVisibility(
                        visible = showFirstAid,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HorizontalDivider(color = colors.border)
                            listOf(
                                "Tanda Awal: Menggigil hebat, jari kaku, bicara melambat/pelo, bingung, atau mengantuk berat.",
                                "Segera berlindung dari angin & hujan (masuk tenda atau pasang bivak darurat).",
                                "Lepas seluruh pakaian basah dan ganti dengan pakaian kering + masukkan ke sleeping bag dan matras isolasi.",
                                "Beri minuman hangat bergula (jika korban sadar penuh) dan kompres hangat di ketiak/leher/selangkangan.",
                                "JANGAN menggosok tubuh korban secara kasar atau memaparkan api langsung; segera hubungi posko bila kesadaran menurun."
                            ).forEachIndexed { idx, step ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(colors.dangerBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${idx + 1}", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = colors.dangerText)
                                    }
                                    Text(step, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // 7. Share / Copy Button
            item(key = "thermal_copy") {
                Button(
                    onClick = {
                        val text = formatThermalSafetyShareText(state.input, result)
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Analisis Suhu GoSummit", text))
                        notifications.show("Analisis suhu puncak disalin ke clipboard", NotificationStatus.Success)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Salin Ringkasan Suhu & Layering", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    GoSummitModalVisibility(showFormulaDialog) {
        GoSummitConfirmationDialog(
            onDismissRequest = { showFormulaDialog = false },
            containerColor = colors.surface,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.Air,
                    tint = colors.infoText,
                    containerColor = colors.infoBg,
                    borderColor = colors.infoBorder
                )
            },
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("Dasar Perhitungan Termal", fontWeight = FontWeight.Bold, color = colors.textPrimary) },
            text = { Text(FORMULA_INFO_TEXT, color = colors.textSecondary) },
            confirmButton = {
                GoSummitConfirmButton(onClick = { showFormulaDialog = false }) { Text("Mengerti") }
            }
        )
    }
}

@Composable
private fun ThermalPanel(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Surface(
        shape = shape,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = shape, tier = LiquidGlassTier.Card)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
private fun SliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val colors = GoSummitThemeColors.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            Text(
                text = valueLabel,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = colors.textPrimary
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = colors.primarySolid,
                activeTrackColor = colors.primarySolid,
                inactiveTrackColor = colors.surfaceInset
            )
        )
    }
}
