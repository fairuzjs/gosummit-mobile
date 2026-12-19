package com.example.gosummit.feature.weather.ui

import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitModalItem
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.domain.model.*
import com.example.gosummit.feature.weather.viewmodel.WeatherViewModel
import com.example.gosummit.ui.theme.*
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.PI

private val Indonesian = Locale.forLanguageTag("id-ID")
private fun number(value: Double?, unit: String = "", decimals: Int = 0): String =
    value?.takeIf { it.isFinite() }?.let { String.format(Indonesian, "%.${decimals}f", it) + unit } ?: "—"
private fun timeLabel(time: Long, zone: ZoneId, pattern: String = "HH.mm"): String =
    DateTimeFormatter.ofPattern(pattern, Indonesian).format(Instant.ofEpochSecond(time).atZone(zone))
private fun zoneLabel(zone: ZoneId): String = when (zone.id) {
    "Asia/Jakarta", "Asia/Pontianak" -> "WIB"
    "Asia/Makassar" -> "WITA"
    "Asia/Jayapura" -> "WIT"
    else -> zone.id
}
private fun weatherIcon(code: Int?, day: Boolean = true): ImageVector = when (code) {
    0, 1 -> if (day) Icons.Default.WbSunny else Icons.Default.NightsStay
    45, 48 -> Icons.Default.BlurOn
    51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> Icons.Default.Grain
    71, 73, 75, 77, 85, 86 -> Icons.Default.AcUnit
    95, 96, 99 -> Icons.Default.Thunderstorm
    null -> Icons.AutoMirrored.Filled.HelpOutline
    else -> Icons.Default.Cloud
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WeatherScreen(onNavigateBack: () -> Unit, viewModel: WeatherViewModel = viewModel()) {
    val colors = GoSummitThemeColors.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val keyboard = LocalSoftwareKeyboardController.current
    var animated by rememberSaveable { mutableStateOf(true) }
    var explanation by remember { mutableStateOf<Pair<String, String>?>(null) }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = colors.primarySolid,
        selectedLabelColor = Color.White,
        selectedLeadingIconColor = Color.White,
        containerColor = colors.surface,
        labelColor = colors.textPrimary,
        iconColor = colors.textSecondary
    )

    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) { viewModel.refresh(onlyIfStale = true); delay(15 * 60_000L) }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Prakiraan Cuaca Indonesia", fontWeight = FontWeight.Bold, color = colors.headerContent) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali", tint = colors.headerContent)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }, enabled = state.location != null && !state.loading) {
                        Icon(Icons.Default.Refresh, "Perbarui cuaca", tint = colors.skyAccent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.loading,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxSize().testTag("weather-content")
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = state.query,
                            onValueChange = viewModel::setQuery,
                            placeholder = { Text("Cari kota atau daerah di Indonesia…") },
                            leadingIcon = { Icon(Icons.Default.Search, null) },
                            trailingIcon = {
                                if (state.query.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.setQuery("") }) {
                                        Icon(Icons.Default.Close, "Hapus pencarian", tint = colors.textSecondary)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = colors.surface,
                                unfocusedContainerColor = colors.surface,
                                focusedBorderColor = colors.skyAccent,
                                unfocusedBorderColor = colors.border,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                focusedPlaceholderColor = colors.textSecondary,
                                unfocusedPlaceholderColor = colors.textSecondary,
                                focusedLeadingIconColor = colors.skyAccent,
                                unfocusedLeadingIconColor = colors.textSecondary,
                                cursorColor = colors.skyAccent
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() })
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Pilihan Kota Populer", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                            FilterChip(
                                selected = animated,
                                onClick = { animated = !animated },
                                label = { Text("Animasi") },
                                colors = chipColors,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = animated,
                                    borderColor = colors.border,
                                    selectedBorderColor = colors.primarySolid
                                ),
                                leadingIcon = {
                                    Icon(
                                        if (animated) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(state.majorCities, key = { it.key }) { city ->
                                val isSelected = state.location?.key == city.key
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        keyboard?.hide()
                                        if (!isSelected) viewModel.selectLocation(city)
                                    },
                                    label = { Text(city.name) },
                                    colors = chipColors,
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSelected,
                                        borderColor = colors.border,
                                        selectedBorderColor = colors.primarySolid
                                    ),
                                    leadingIcon = if (isSelected) {
                                        { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
                                    } else {
                                        { Icon(Icons.Default.LocationCity, null, Modifier.size(16.dp)) }
                                    }
                                )
                            }
                        }
                    }
                }

                if (state.query.isNotBlank()) {
                    if (state.searching) item { LinearProgressIndicator(Modifier.fillMaxWidth(), color = colors.skyAccent, trackColor = colors.surfaceInset) }
                    items(state.results, key = { "${it.name}-${it.key}" }) { location ->
                        val resultShape = RoundedCornerShape(16.dp)
                        Surface(
                            onClick = { keyboard?.hide(); viewModel.selectLocation(location) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(shape = resultShape, tier = LiquidGlassTier.Card),
                            shape = resultShape,
                            color = Color.Transparent
                        ) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, null, tint = colors.skyAccent)
                                Column {
                                    Text(location.name, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                    Text(location.region, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                                    Text("${number(location.latitude, decimals = 4)}, ${number(location.longitude, decimals = 4)}", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                                }
                            }
                        }
                    }
                    if (state.searchError != null) item { Notice(state.searchError!!) }
                    if (state.searchComplete && state.results.isEmpty()) item {
                        Notice("Kota atau daerah tidak ditemukan. Coba gunakan nama kota atau kecamatan lain di Indonesia.")
                    }
                    if (state.query.trim().length < 2) item {
                        Text("Ketik minimal 2 karakter untuk mencari kota atau daerah.", color = colors.textSecondary)
                    }
                }

                if (state.query.isBlank()) {
                    state.location?.let { location ->
                        item {
                            WeatherPanel {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Default.LocationCity, null, tint = colors.skyAccent, modifier = Modifier.size(28.dp))
                                    Column {
                                        Text(location.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                        Text(location.region, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }

                    if (state.error != null || state.cached) item {
                        WeatherPanel {
                            Text(if (state.cached) "Menampilkan data tersimpan" else "Cuaca belum tersedia", fontWeight = FontWeight.Bold, color = colors.textPrimary)
                            Text(state.error ?: "Mengambil pembaruan cuaca…", color = colors.textSecondary)
                            if (!state.loading) TextButton(onClick = { viewModel.refresh() }) { Text("Coba lagi", color = colors.skyAccent) }
                        }
                    }

                    if (state.loading && state.forecast == null) item {
                        WeatherPanel {
                            LinearProgressIndicator(Modifier.fillMaxWidth(), color = colors.skyAccent, trackColor = colors.surfaceInset)
                            Text("Mengambil prakiraan cuaca kota pilihanmu…", color = colors.textSecondary)
                            repeat(3) { Box(Modifier.fillMaxWidth(if (it == 1) .65f else 1f).height(32.dp).clip(RoundedCornerShape(10.dp)).background(colors.surfaceInset)) }
                        }
                    }

                    state.forecast?.let { forecast ->
                        val selected = forecast.hourly.firstOrNull { it.time == state.selectedHour }
                        val reading = selected ?: forecast.current
                        val hour = selected ?: forecast.hourAt(reading.time)
                        val day = forecast.dayAt(reading.time)

                        item {
                            WeatherHero(forecast, reading, day, selected != null, animated, state.cached,
                                onNow = { viewModel.selectHour(null) })
                        }
                        item { WeatherSummary(forecast) }
                        item { HourlyForecast(forecast, state.selectedHour, viewModel::selectHour) }
                        item {
                            SectionTitle("Detail cuaca")
                            Text("${if (selected != null) "Prakiraan" else "Kondisi terkini"} · ${timeLabel(reading.time, forecast.zone, "dd MMM HH.mm")} ${zoneLabel(forecast.zone)}",
                                style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                            Spacer(Modifier.height(12.dp))
                            WeatherDetails(reading, hour, forecast.zone) { title, text -> explanation = title to text }
                        }
                        item { DailyForecast(forecast) }
                        item { SunCard(day, reading.time, forecast.zone) }

                        item {
                            WeatherPanel {
                                SectionTitle("Pilih Kota Lainnya")
                                Text("Prakiraan cuaca cepat untuk kota-kota besar lainnya di Indonesia:", color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    state.majorCities.forEach { city ->
                                        val isCurrent = state.location?.key == city.key
                                        FilterChip(
                                            selected = isCurrent,
                                            onClick = {
                                                keyboard?.hide()
                                                if (!isCurrent) viewModel.selectLocation(city)
                                            },
                                            label = { Text(city.name) },
                                            colors = chipColors,
                                            border = FilterChipDefaults.filterChipBorder(
                                                enabled = true,
                                                selected = isCurrent,
                                                borderColor = colors.border,
                                                selectedBorderColor = colors.primarySolid
                                            ),
                                            leadingIcon = {
                                                Icon(
                                                    if (isCurrent) Icons.Default.Check else Icons.Default.LocationCity,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            val uriHandler = LocalUriHandler.current
                            WeatherPanel {
                                SectionTitle("Tentang lokasi & data")
                                state.location?.let { Text("${number(it.latitude, decimals = 4)}, ${number(it.longitude, decimals = 4)} · Elevasi model ${number(forecast.elevation, " m")}", color = colors.textSecondary) }
                                Text("Prakiraan cuaca bersumber dari model numerik resolusi tinggi global Open-Meteo dan geocoding wilayah Indonesia.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                                TextButton(onClick = { uriHandler.openUri("https://open-meteo.com/") }) { Text("Data cuaca: Open-Meteo · CC BY 4.0", color = colors.skyAccent) }
                                TextButton(onClick = { uriHandler.openUri("https://www.geonames.org/") }) { Text("Pencarian lokasi: GeoNames via Open-Meteo", color = colors.skyAccent) }
                            }
                        }
                    }
                }
            }
        }
    }

    GoSummitModalItem(explanation) { (title, text) ->
        GoSummitConfirmationDialog(
            onDismissRequest = { explanation = null },
            containerColor = colors.surface,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.Info,
                    tint = colors.infoText,
                    containerColor = colors.infoBg,
                    borderColor = colors.infoBorder
                )
            },
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text(title, color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(text, color = colors.textSecondary) },
            confirmButton = { GoSummitConfirmButton(onClick = { explanation = null }) { Text("Mengerti") } }
        )
    }
}

@Composable
private fun WeatherPanel(content: @Composable ColumnScope.() -> Unit) {
    val panelShape = RoundedCornerShape(24.dp)
    Surface(
        shape = panelShape,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = panelShape, tier = LiquidGlassTier.Card)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun SectionTitle(text: String) {
    val colors = GoSummitThemeColors.current
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
}

@Composable
private fun Notice(text: String) {
    val colors = GoSummitThemeColors.current
    val noticeShape = RoundedCornerShape(16.dp)
    Surface(
        color = Color.Transparent,
        shape = noticeShape,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = noticeShape,
                tier = LiquidGlassTier.Card,
                tintOverride = colors.infoBg,
                borderOverride = colors.infoBorder,
                elevationOverride = 0.dp
            )
    ) {
        Text(text, Modifier.fillMaxWidth().padding(16.dp), color = colors.textPrimary)
    }
}

@Composable
private fun WeatherHero(forecast: WeatherForecast, reading: WeatherReading, day: WeatherDay?, selected: Boolean,
    animated: Boolean, cached: Boolean, onNow: () -> Unit) {
    val heroHazeState = rememberHazeState()
    val heroShape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(heroShape)
            .liquidGlass(
                shape = heroShape,
                tier = LiquidGlassTier.Card,
                tintOverride = Color.Transparent,
                borderOverride = Color.White.copy(alpha = 0.24f),
                elevationOverride = 8.dp
            )
    ) {
        // Background scene - extends behind the info overlay and feeds live Haze blur
        WeatherScene(
            reading.code,
            reading.isDay,
            reading["wind_speed_10m"],
            animated,
            Modifier
                .fillMaxWidth()
                .height(420.dp)
                .hazeSource(state = heroHazeState)
        )

        // Gradient overlay from transparent to dark at the bottom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.35f to Color.Transparent,
                            0.55f to Color(0xFF0F2027).copy(alpha = 0.45f),
                            0.75f to Color(0xFF0F2027).copy(alpha = 0.80f),
                            1.0f to Color(0xFF0F2027).copy(alpha = 0.94f)
                        )
                    )
                )
        )

        // Content overlaid on the gradient
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .padding(24.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Status label (Live Liquid Glass Pill over animated WeatherScene)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .liquidGlass(
                        shape = RoundedCornerShape(20.dp),
                        tier = LiquidGlassTier.Pill,
                        enableLiveBlur = true,
                        hazeState = heroHazeState,
                        tintOverride = Color(0xFF0F2027).copy(alpha = 0.36f),
                        borderOverride = Color.White.copy(alpha = 0.28f),
                        elevationOverride = 0.dp
                    )
            ) {
                Text(
                    text = if (selected) "PRAKIRAAN PILIHAN" else if (cached) "TERSIMPAN" else "TERKINI",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    color = Color(0xFFB7D9D8),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Temperature
            Text(
                text = number(reading["temperature_2m"], "°"),
                fontSize = 80.sp,
                fontWeight = FontWeight.Thin,
                color = Color.White,
                modifier = Modifier.padding(vertical = 0.dp)
            )

            // Weather condition with icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Icon(weatherIcon(reading.code, reading.isDay), null, tint = Color(0xFFFFD677), modifier = Modifier.size(22.dp))
                Text(weatherDescription(reading.code), color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            }

            // Feels like + high/low in a row
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text("Terasa ${number(reading["apparent_temperature"], "°")}", color = Color(0xFFCBDAE0), style = MaterialTheme.typography.bodyMedium)
                Text("↑ ${number(day?.get("temperature_2m_max"), "°")}  ↓ ${number(day?.get("temperature_2m_min"), "°")}", color = Color(0xFFCBDAE0), style = MaterialTheme.typography.bodyMedium)
            }

            // Quick stats row (wind, humidity, rain chance) — Live Blurred Liquid Glass Capsule
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(
                        shape = RoundedCornerShape(16.dp),
                        tier = LiquidGlassTier.FloatingChrome,
                        enableLiveBlur = true,
                        hazeState = heroHazeState,
                        tintOverride = Color(0xFF0F2027).copy(alpha = 0.42f),
                        borderOverride = Color.White.copy(alpha = 0.26f),
                        elevationOverride = 0.dp
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuickStat(Icons.Default.Air, number(reading["wind_speed_10m"], " km/j"), "Angin")
                    QuickStat(Icons.Default.WaterDrop, number(reading["relative_humidity_2m"], "%"), "Lembap")
                    QuickStat(Icons.Default.Cloud, number(reading["cloud_cover"], "%"), "Awan")
                }
            }

            Spacer(Modifier.height(8.dp))

            // Timestamp
            Text(
                text = "${timeLabel(reading.time, forecast.zone, "dd MMM HH.mm")} ${zoneLabel(forecast.zone)}",
                color = Color(0xFF8CA8B3),
                style = MaterialTheme.typography.labelSmall
            )

            if (selected) {
                TextButton(onClick = onNow, modifier = Modifier.padding(top = 4.dp)) {
                    Text("Kembali ke sekarang", color = Color(0xFFFFD677))
                }
            }
        }
    }
}

@Composable
private fun QuickStat(icon: ImageVector, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(icon, null, tint = Color(0xFFB7D9D8), modifier = Modifier.size(18.dp))
        Text(value, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        Text(label, color = Color(0xFF8CA8B3), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun WeatherSummary(forecast: WeatherForecast) {
    val wettest = forecast.nextHours().filter { it["precipitation_probability"] != null }.maxByOrNull { it["precipitation_probability"]!! }
    Notice(wettest?.let { "Peluang hujan tertinggi dalam 24 jam prakiraan: ${number(it["precipitation_probability"], "%")} pada ${timeLabel(it.time, forecast.zone, "dd MMM HH.mm")} ${zoneLabel(forecast.zone)}." }
        ?: "Peluang hujan belum tersedia untuk lokasi ini. Periksa rincian prakiraan per jam di bawah.")
}

private data class Metric(val title: String, val value: String, val subtitle: String, val icon: ImageVector, val explanation: String)

@Composable
private fun WeatherDetails(reading: WeatherReading, hour: WeatherReading?, zone: ZoneId, explain: (String, String) -> Unit) {
    val colors = GoSummitThemeColors.current
    val hourLabel = hour?.let { "Prakiraan ${timeLabel(it.time, zone)}" } ?: "Belum tersedia"
    val interval = hour?.let { "${timeLabel(it.time - 3600, zone)}–${timeLabel(it.time, zone)}" } ?: "Belum tersedia"
    val metrics = listOf(
        Metric("Kelembapan", number(reading["relative_humidity_2m"], "%"), "Kelembapan relatif", Icons.Default.WaterDrop, "Persentase kelembapan relatif udara pada waktu data yang dipilih."),
        Metric("Angin", number(reading["wind_speed_10m"], " km/jam"), "Dari ${windDirection(reading["wind_direction_10m"])}", Icons.Default.Air, "Kecepatan angin model pada 10 meter di atas tanah. Arah menunjukkan asal angin. U: utara, TL: timur laut, T: timur, TG: tenggara, S: selatan, BD: barat daya, B: barat, BL: barat laut."),
        Metric("Peluang hujan", number(hour?.get("precipitation_probability"), "%"), interval, Icons.Default.Umbrella, "Peluang presipitasi pada interval satu jam yang ditampilkan, bukan persentase durasi hujan."),
        Metric("Presipitasi", number(hour?.get("precipitation"), " mm", 1), interval, Icons.Default.Grain, "Akumulasi presipitasi pada satu jam sebelum waktu prakiraan."),
        Metric("Jarak pandang", number(hour?.get("visibility")?.div(1000), " km", 1), hourLabel, Icons.Default.Visibility, "Estimasi jarak pandang dari model cuaca."),
        Metric("Hembusan angin", number(reading["wind_gusts_10m"], " km/jam"), "Hembusan maksimum", Icons.Default.Air, "Hembusan angin maksimum pada interval data. Nilainya dapat lebih tinggi dari kecepatan angin rata-rata."),
        Metric("Indeks UV", number(hour?.get("uv_index"), decimals = 1), hourLabel, Icons.Default.WbSunny, "Indeks radiasi ultraviolet matahari pada jam prakiraan."),
        Metric("Tutupan awan", number(reading["cloud_cover"], "%"), "Bagian langit berawan", Icons.Default.Cloud, "Perkiraan persentase langit yang tertutup awan."),
        Metric("Tekanan udara", number(reading["surface_pressure"], " hPa"), "Pada elevasi lokasi", Icons.Default.Speed, "Tekanan udara pada permukaan lokasi."),
        Metric("Titik embun", number(hour?.get("dew_point_2m"), "°C"), hourLabel, Icons.Default.Thermostat, "Suhu ketika udara mencapai kejenuhan dan uap air mulai mengembun.")
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        metrics.chunked(2).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row.forEach { metric ->
                val metricShape = RoundedCornerShape(20.dp)
                Surface(
                    onClick = { explain(metric.title, metric.explanation) },
                    modifier = Modifier
                        .weight(1f)
                        .liquidGlass(shape = metricShape, tier = LiquidGlassTier.Card),
                    color = Color.Transparent,
                    shape = metricShape
                ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Icon(metric.icon, null, tint = colors.skyAccent, modifier = Modifier.size(22.dp))
                    Text(metric.title, color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                    Text(metric.value, color = colors.textPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(metric.subtitle, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
            } }
        } }
    }
}

@Composable
private fun HourlyForecast(forecast: WeatherForecast, selected: Long?, select: (Long?) -> Unit) {
    val colors = GoSummitThemeColors.current
    var metric by rememberSaveable { mutableIntStateOf(0) }
    val variables = listOf("temperature_2m", "precipitation_probability", "wind_speed_10m")
    val units = listOf("°C", "%", " km/jam")
    val hours = forecast.nextHours()
    WeatherPanel {
        SectionTitle("Prakiraan 24 jam")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Suhu", "Hujan", "Angin").forEachIndexed { index, label ->
                val isSelected = index == metric
                FilterChip(
                    selected = isSelected,
                    onClick = { metric = index },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.primarySolid,
                        selectedLabelColor = Color.White,
                        containerColor = colors.surfaceInset,
                        labelColor = colors.textPrimary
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
        if (hours.isEmpty()) Text("Prakiraan per jam belum tersedia.", color = colors.textSecondary)
        else {
            val values = hours.mapNotNull { it[variables[metric]] }
            Text("${number(values.minOrNull(), units[metric])} – ${number(values.maxOrNull(), units[metric])} · Sentuh grafik atau pilih jam", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            ForecastChart(hours, variables[metric], selected, metric == 1) { select(it) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(timeLabel(hours.first().time, forecast.zone), style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                Text(timeLabel(hours.last().time, forecast.zone), style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(hours, key = { it.time }) { hour ->
                    val active = selected == hour.time
                    Surface(
                        onClick = { select(hour.time) },
                        color = if (active) colors.primarySolid else colors.surfaceInset,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (active) colors.primarySolid else colors.border),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val tint = if (active) Color.White else colors.textPrimary
                            Text(timeLabel(hour.time, forecast.zone), color = tint, style = MaterialTheme.typography.labelMedium)
                            Icon(weatherIcon(hour.code, hour.isDay), weatherDescription(hour.code), tint = if (active) Color(0xFFFFD677) else colors.skyAccent)
                            Text(number(hour[variables[metric]], units[metric]), color = tint, fontWeight = FontWeight.Bold)
                            Text(timeLabel(hour.time, forecast.zone, "dd MMM"), color = tint, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ForecastChart(hours: List<WeatherReading>, variable: String, selected: Long?, bars: Boolean, select: (Long) -> Unit) {
    val colors = GoSummitThemeColors.current
    val gridColor = colors.border
    val barColor = colors.skyAccent.copy(alpha = 0.7f)
    val lineColor = colors.emerald
    val activeColor = colors.primarySolid
    val values = hours.mapNotNull { it[variable] }
    val min = if (bars) 0.0 else (values.minOrNull() ?: 0.0) - 2
    val max = if (bars) 100.0 else (values.maxOrNull() ?: 0.0) + 2
    Canvas(Modifier.fillMaxWidth().height(120.dp).semantics { contentDescription = "Grafik prakiraan. Pilih jam melalui kartu di bawah grafik untuk membaca nilainya." }
        .pointerInput(hours, variable) { detectTapGestures { offset ->
            val index = ((offset.x / size.width).coerceIn(0f, 1f) * (hours.size - 1)).roundToInt()
            hours.getOrNull(index)?.let { select(it.time) }
        } }) {
        val chartHeight = size.height - 16.dp.toPx()
        val top = 8.dp.toPx()
        repeat(3) { i -> val y = top + chartHeight * i / 2
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1.dp.toPx()) }
        var previous: Offset? = null
        hours.forEachIndexed { index, hour ->
            val x = if (hours.size > 1) size.width * index / (hours.size - 1) else size.width / 2
            val value = hour[variable]
            if (value == null) previous = null else {
                val y = top + chartHeight * (1 - ((value - min) / (max - min)).toFloat())
                val point = Offset(x, y)
                if (bars) drawLine(barColor, Offset(x, top + chartHeight), point, 6.dp.toPx())
                else previous?.let { drawLine(lineColor, it, point, 2.5.dp.toPx()) }
                if (hour.time == selected) {
                    drawLine(activeColor.copy(alpha = .35f), Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                    drawCircle(activeColor, 5.dp.toPx(), point)
                }
                previous = point
            }
        }
    }
}

@Composable
private fun DailyForecast(forecast: WeatherForecast) {
    val colors = GoSummitThemeColors.current
    var expanded by rememberSaveable { mutableStateOf<Long?>(null) }
    WeatherPanel {
        SectionTitle("Prakiraan 7 hari")
        if (forecast.daily.isEmpty()) Text("Prakiraan harian belum tersedia.", color = colors.textSecondary)
        forecast.daily.forEach { day ->
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { expanded = if (expanded == day.time) null else day.time }.padding(vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(timeLabel(day.time, forecast.zone, "EEE, dd MMM"), modifier = Modifier.weight(1f), color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium)
                    Icon(weatherIcon(day["weather_code"]?.toInt()), weatherDescription(day["weather_code"]?.toInt()), tint = colors.skyAccent, modifier = Modifier.size(22.dp))
                    Text(number(day["precipitation_probability_max"], "%"), color = colors.skyAccent, style = MaterialTheme.typography.labelMedium)
                    Text("${number(day["temperature_2m_min"], "°")} / ${number(day["temperature_2m_max"], "°")}", color = colors.textPrimary, fontWeight = FontWeight.Medium)
                    Icon(if (expanded == day.time) Icons.Default.ExpandLess else Icons.Default.ExpandMore, "Rincian hari", Modifier.size(18.dp), tint = colors.textSecondary)
                }
                if (expanded == day.time) {
                    Spacer(Modifier.height(12.dp))
                    Text("${weatherDescription(day["weather_code"]?.toInt())}\nTotal presipitasi ${number(day["precipitation_sum"], " mm", 1)}\nAngin maks ${number(day["wind_speed_10m_max"], " km/jam")} · Hembusan maks ${number(day["wind_gusts_10m_max"], " km/jam")}\nUV maks ${number(day["uv_index_max"], decimals = 1)}",
                        color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                }
            }
            HorizontalDivider(color = colors.border.copy(alpha = .7f))
        }
    }
}

@Composable
private fun SunCard(day: WeatherDay?, time: Long, zone: ZoneId) {
    val colors = GoSummitThemeColors.current
    val horizonColor = colors.border
    val sunrise = day?.get("sunrise")?.toLong()
    val sunset = day?.get("sunset")?.toLong()
    WeatherPanel {
        SectionTitle("Matahari terbit & terbenam")
        day?.let { Text(timeLabel(it.time, zone, "dd MMM yyyy"), color = colors.textSecondary, style = MaterialTheme.typography.bodySmall) }
        Canvas(Modifier.fillMaxWidth().height(88.dp)) {
            val path = Path().apply {
                moveTo(0f, size.height)
                for (i in 1..60) { val fraction = i / 60f
                    lineTo(size.width * fraction, size.height - sin(fraction * PI).toFloat() * size.height * .85f) }
            }
            drawPath(path, Color(0xFFE6B86E), style = Stroke(2.dp.toPx()))
            drawLine(horizonColor, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
            if (sunrise != null && sunset != null && sunset > sunrise && time in sunrise..sunset) {
                val fraction = ((time - sunrise).toFloat() / (sunset - sunrise)).coerceIn(0f, 1f)
                drawCircle(Color(0xFFF5B544), 8.dp.toPx(), Offset(size.width * fraction, size.height - sin(fraction * PI).toFloat() * size.height * .85f))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Terbit ${sunrise?.let { timeLabel(it, zone) } ?: "—"}", color = colors.textPrimary)
            Text("Terbenam ${sunset?.let { timeLabel(it, zone) } ?: "—"}", color = colors.textPrimary)
        }
        Text(zoneLabel(zone), color = colors.textSecondary, style = MaterialTheme.typography.labelSmall)
    }
}
