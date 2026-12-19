package com.example.gosummit.feature.booking.ui.components

import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.GoSummitFeedbackProvider
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Groups
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.HikerMember
import com.example.gosummit.domain.model.OriginPostCatalog
import com.example.gosummit.ui.theme.*
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Indonesian = Locale.forLanguageTag("id-ID")

fun bookingMoney(amount: Double, decimals: Boolean = true): String =
    "Rp " + NumberFormat.getNumberInstance(Indonesian).apply {
        minimumFractionDigits = if (decimals) 2 else 0
        maximumFractionDigits = if (decimals) 2 else 0
    }.format(amount)

fun bookingCode(id: String): String = "#" + id.takeLast(8).uppercase(Locale.ROOT)

fun bookingDate(date: String, short: Boolean = false): String = runCatching {
    LocalDate.parse(date).format(DateTimeFormatter.ofPattern(if (short) "dd MMM yyyy" else "dd MMMM yyyy", Indonesian))
}.getOrDefault(date)

fun bookingDeadline(deadline: Long): String = Instant.ofEpochMilli(deadline)
    .atZone(ZoneId.of("Asia/Jakarta")).format(DateTimeFormatter.ofPattern("HH:mm 'WIB'", Indonesian))

fun bookingCountdown(deadline: Long, now: Long): String {
    val seconds = ((deadline - now).coerceAtLeast(0L) + 999) / 1000
    return String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)
}

data class BookingFees(val simaksi: Double, val insurance: Double)

fun bookingFees(booking: Booking): BookingFees {
    val insurance = (5000.0 * booking.ticketQuantity.coerceAtLeast(1)).coerceAtMost(booking.totalAmount.coerceAtLeast(0.0))
    return BookingFees((booking.totalAmount - insurance).coerceAtLeast(0.0), insurance)
}

@Composable
fun rememberBookingNow(deadline: Long): Long {
    var now by remember(deadline) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(deadline) {
        while (true) {
            now = System.currentTimeMillis()
            if (now >= deadline) break
            delay(1000)
        }
    }
    return now
}

@Composable
fun rememberDeadlineNow(bookings: List<Booking>): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START ||
                event == Lifecycle.Event.ON_RESUME
            ) {
                now = System.currentTimeMillis()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(bookings) {
        now = System.currentTimeMillis()
    }
    val nextPendingDeadline = remember(bookings, now) {
        bookings
            .filter { it.bookingStatus == "pending_payment" && it.paymentDeadline > now }
            .minOfOrNull { it.paymentDeadline }
    }
    LaunchedEffect(nextPendingDeadline, lifecycleOwner) {
        val target = nextPendingDeadline ?: return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val current = System.currentTimeMillis()
                if (current >= target) {
                    now = current
                    break
                }
                delay(minOf((target - current) + 50L, 15_000L))
                val afterDelay = System.currentTimeMillis()
                if (afterDelay >= target) {
                    now = afterDelay
                    break
                }
            }
        }
    }
    return now
}

@Composable
fun BookingFlowTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    DisposableEffect(view) {
        val activity = generateSequence(view.context) { (it as? android.content.ContextWrapper)?.baseContext }
            .filterIsInstance<android.app.Activity>().firstOrNull()
        val controller = activity?.let { androidx.core.view.WindowCompat.getInsetsController(it.window, view) }
        val previousStatus = controller?.isAppearanceLightStatusBars
        val previousNavigation = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            previousStatus?.let { controller?.isAppearanceLightStatusBars = it }
            previousNavigation?.let { controller?.isAppearanceLightNavigationBars = it }
        }
    }
    val visualStyle = LocalGoSummitVisualStyle.current
    val bookingColors = if (visualStyle == GoSummitVisualStyle.LiquidGlass) DarkLiquidGlassColors else DarkGoSummitColors
    CompositionLocalProvider(LocalGoSummitColors provides bookingColors) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = AlpineBlueAccent, secondary = AlpineEmerald,
                background = AlpineNavyBg, surface = bookingColors.surface,
                onSurface = AlpineTextPrimary, onBackground = AlpineTextPrimary,
                onSurfaceVariant = AlpineTextSecondary, outline = bookingColors.border,
                error = Color(0xFFFCA5A5)
            ),
            typography = AlpineTypography, content = { GoSummitFeedbackProvider(content) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingTopBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        title = { Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
        navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") } },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
    )
}

@Composable
fun BookingCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val cardShape = RoundedCornerShape(18.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(shape = cardShape, tier = LiquidGlassTier.Card),
        shape = cardShape,
        color = Color.Transparent,
        contentColor = AlpineTextPrimary
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
fun BookingBottomBar(content: @Composable ColumnScope.() -> Unit) {
    val barShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = barShape, tier = LiquidGlassTier.FloatingChrome, elevationOverride = 12.dp),
        shape = barShape,
        color = Color.Transparent,
        contentColor = AlpineTextPrimary
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
fun BookingAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, loading: Boolean = false) {
    Button(onClick, modifier.heightIn(min = 52.dp), enabled = enabled && !loading,
        shape = RoundedCornerShape(13.dp), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AlpineBlueAccent, contentColor = Color.White)) {
        if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
        else Text(text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BookingField(
    value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier,
    placeholder: String = "", error: String? = null, keyboard: KeyboardType = KeyboardType.Text,
    mono: Boolean = false, enabled: Boolean = true
) {
    val colors = GoSummitThemeColors.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = AlpineTextSecondary)
        OutlinedTextField(value, onChange, Modifier.fillMaxWidth().semantics { contentDescription = label }, singleLine = true, enabled = enabled,
            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = if (mono) JetBrainsMonoFontFamily else PlusJakartaSansFontFamily),
            placeholder = { Text(placeholder, style = MaterialTheme.typography.bodySmall) },
            keyboardOptions = KeyboardOptions(keyboardType = keyboard, imeAction = ImeAction.Next),
            shape = RoundedCornerShape(11.dp), isError = error != null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceInset, unfocusedContainerColor = colors.surfaceInset,
                unfocusedBorderColor = colors.border, focusedBorderColor = AlpineBlueLight
            ))
        if (error != null) Text(error, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
    }
}

@Composable
fun BookingAccordion(
    title: String,
    leadingIcon: ImageVector? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(if (expanded) 180f else 0f, label = "accordionChevron")
    val accordionShape = RoundedCornerShape(16.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = accordionShape, tier = LiquidGlassTier.Card),
        shape = accordionShape,
        color = Color.Transparent,
        contentColor = AlpineTextPrimary
    ) {
        Column {
            Row(
                Modifier.fillMaxWidth().clickable(
                    role = androidx.compose.ui.semantics.Role.Button,
                    onClickLabel = if (expanded) "Tutup $title" else "Buka $title"
                ) { expanded = !expanded }.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingIcon != null) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = Color(0xFF162A52),
                        border = BorderStroke(1.dp, AlpineBlueLight.copy(alpha = 0.25f)),
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(leadingIcon, null, Modifier.size(16.dp), tint = AlpineSkyAccent)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                }
                Text(
                    title,
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = AlpineTextPrimary
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    Icons.Default.ArrowDropDown,
                    if (expanded) "Tutup" else "Buka",
                    modifier = Modifier.rotate(chevronRotation),
                    tint = AlpineTextSecondary
                )
            }
            AnimatedVisibility(expanded) {
                Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
            }
        }
    }
}

@Composable
fun BookingValue(
    label: String,
    value: String,
    mono: Boolean = false,
    modifier: Modifier = Modifier,
    alignment: Alignment.Horizontal = Alignment.Start
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = alignment) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = AlpineTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            value.ifBlank { "—" },
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            fontFamily = if (mono) JetBrainsMonoFontFamily else PlusJakartaSansFontFamily,
            color = AlpineTextPrimary,
            textAlign = if (alignment == Alignment.End) TextAlign.End else TextAlign.Start
        )
    }
}

internal fun bookingAdditionalMembers(booking: Booking): List<HikerMember> {
    val leaderNikDigits = booking.hikerIdNumber.filter { it.isDigit() }
    val leaderNameClean = booking.hikerName.trim()
    return booking.members.filterNot { member ->
        member.isLeader ||
            (leaderNikDigits.isNotBlank() && member.idNumber.filter { it.isDigit() } == leaderNikDigits) ||
            (leaderNikDigits.isBlank() && leaderNameClean.isNotBlank() && member.name.trim().equals(leaderNameClean, ignoreCase = true))
    }
}

@Composable
fun BookingManifest(booking: Booking, showOriginInGrid: Boolean = true) {
    val origin = OriginPostCatalog.resolveOriginPost(
        booking.mountainName, booking.originPostCode, booking.originPostName, booking.originGate
    )
    val additionalMembers = bookingAdditionalMembers(booking)

    // Balanced Contact & Emergency Panel (no awkward left-only void)
    val colors = GoSummitThemeColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceInset,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (showOriginInGrid) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BookingValue("Posko Asal", "${origin.name} • ${origin.gate}", modifier = Modifier.weight(1f))
                    BookingValue(
                        "Kontak Darurat",
                        listOf(booking.emergencyContactName, booking.emergencyContactPhone).filter { it.isNotBlank() }.joinToString(" • "),
                        modifier = Modifier.weight(1f)
                    )
                }
                HorizontalDivider(color = AlpineBorder.copy(alpha = 0.65f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BookingValue("WhatsApp Ketua", booking.hikerPhone, mono = true, modifier = Modifier.weight(1f))
                BookingValue("Email Aktif", booking.hikerEmail, modifier = Modifier.weight(1.25f))
            }
            if (!showOriginInGrid) {
                HorizontalDivider(color = AlpineBorder.copy(alpha = 0.65f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kontak Darurat", style = MaterialTheme.typography.labelSmall, color = AlpineTextSecondary)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        listOf(booking.emergencyContactName, booking.emergencyContactPhone)
                            .filter { it.isNotBlank() }
                            .joinToString(" • ")
                            .ifBlank { "—" },
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AlpineTextPrimary,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }

    // Leader & Additional Members in full-width balanced manifest cards
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ManifestPersonRow(
            name = booking.hikerName.ifBlank { "Ketua Rombongan" },
            roleLabel = "KETUA",
            nik = booking.hikerIdNumber.chunked(4).joinToString(" "),
            subtitle = null,
            isLeader = true
        )
        additionalMembers.forEachIndexed { index, member ->
            ManifestPersonRow(
                name = member.name.ifBlank { "Anggota ${index + 2}" },
                roleLabel = "ANGGOTA ${index + 2}",
                nik = member.idNumber.chunked(4).joinToString(" "),
                subtitle = member.phone.takeIf { it.isNotBlank() },
                isLeader = false
            )
        }
    }
}

@Composable
private fun ManifestPersonRow(
    name: String,
    roleLabel: String,
    nik: String,
    subtitle: String?,
    isLeader: Boolean
) {
    val colors = GoSummitThemeColors.current
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = colors.surfaceInset,
        border = BorderStroke(1.dp, if (isLeader) AlpineBlueLight.copy(alpha = 0.42f) else colors.border)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = AlpineTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isLeader) AlpineBlueAccent.copy(alpha = 0.18f) else AlpineCardElevated,
                    border = BorderStroke(1.dp, if (isLeader) AlpineBlueLight.copy(alpha = 0.45f) else AlpineBorder)
                ) {
                    Text(
                        text = roleLabel,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                        color = if (isLeader) AlpineSkyAccent else AlpineTextSecondary
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NIK KTP",
                    style = MaterialTheme.typography.labelSmall,
                    color = AlpineTextSecondary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = nik.ifBlank { "—" },
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = AlpineTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!subtitle.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "No. WhatsApp",
                        style = MaterialTheme.typography.labelSmall,
                        color = AlpineTextSecondary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = subtitle,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AlpineTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun BookingManifestDialog(booking: Booking, onDismiss: () -> Unit) {
    GoSummitConfirmationDialog(
        onDismissRequest = onDismiss,
        icon = {
            GoSummitDialogIconBadge(
                imageVector = Icons.Default.Groups,
                tint = AlpineSkyAccent,
                containerColor = DarkGoSummitColors.infoBg,
                borderColor = DarkGoSummitColors.infoBorder
            )
        },
        title = { Text("Data Pendaki") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                BookingManifest(booking)
            }
        },
        confirmButton = { GoSummitConfirmButton(onDismiss) { Text("Selesai") } }
    )
}

@Composable
fun BookingCostBreakdown(booking: Booking) {
    val fees = bookingFees(booking)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BookingCostRow("Tiket Masuk SIMAKSI", bookingMoney(fees.simaksi, false))
        BookingCostRow("Asuransi Jiwa & Evakuasi SAR", bookingMoney(fees.insurance, false))
        BookingCostRow("Biaya Layanan", "Gratis Promo", emerald = true)
        HorizontalDivider(color = AlpineBorder)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Total Tagihan", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
            Text(bookingMoney(booking.totalAmount), color = AlpineSkyAccent,
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun BookingCostRow(label: String, value: String, emerald: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = AlpineTextSecondary)
        Text(value, style = MaterialTheme.typography.labelMedium, color = if (emerald) AlpineEmerald else AlpineTextPrimary)
    }
}

@Composable
fun TicketPerforation() {
    Canvas(Modifier.fillMaxWidth().height(24.dp)) {
        val radius = 12.dp.toPx()
        drawRect(Brush.horizontalGradient(listOf(AlpineBlueAccent, Color(0xFF163B88))), size = Size(size.width, center.y))
        drawLine(AlpineBorder, Offset(radius + 8.dp.toPx(), center.y), Offset(size.width - radius - 8.dp.toPx(), center.y),
            strokeWidth = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx())))
        drawCircle(AlpineNavyBg, radius, Offset(0f, center.y))
        drawCircle(AlpineNavyBg, radius, Offset(size.width, center.y))
    }
}
