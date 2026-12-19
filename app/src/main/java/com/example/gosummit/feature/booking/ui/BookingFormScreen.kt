package com.example.gosummit.feature.booking.ui

import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.core.common.GoSummitModalVisibility
import com.example.gosummit.core.common.GoSummitDialog
import com.example.gosummit.core.common.LocalGoSummitNotifications
import android.icu.text.NumberFormat
import java.util.Locale
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.*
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gosummit.core.common.GoSummitPrimaryButton
import com.example.gosummit.core.common.GoSummitTextField
import com.example.gosummit.core.common.Resource
import com.example.gosummit.domain.model.HikerMember
import com.example.gosummit.domain.model.OriginPostCatalog
import com.example.gosummit.domain.model.OriginPostPreset
import com.example.gosummit.feature.booking.ui.components.BookingStepIndicator
import com.example.gosummit.feature.booking.viewmodel.BookingViewModel
import com.example.gosummit.ui.theme.*

import androidx.compose.runtime.saveable.rememberSaveable
import com.example.gosummit.feature.booking.ui.components.*

@Composable
fun BookingFormScreen(
    mountainId: String,
    scheduleId: String,
    onNavigateBack: () -> Unit,
    onBookingSuccess: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BookingViewModel = viewModel()
) = BookingFlowTheme {
    LaunchedEffect(mountainId, scheduleId) { viewModel.loadBookingContext(mountainId, scheduleId) }
    val state by viewModel.uiState.collectAsState()
    val snackbar = LocalGoSummitNotifications.current
    LaunchedEffect(state.bookingResult) {
        when (val result = state.bookingResult) {
            is Resource.Success -> { viewModel.resetBookingResultState(); onBookingSuccess(result.data) }
            is Resource.Error -> { snackbar.showSnackbar(result.message, status = NotificationStatus.Error); viewModel.resetBookingResultState() }
            else -> Unit
        }
    }
    val busy = state.bookingResult is Resource.Loading
    val mountain = state.mountain
    val schedule = state.schedule
    val scroll = rememberScrollState()
    var attempted by rememberSaveable { mutableStateOf(false) }
    val submit = { attempted = true; viewModel.submitBooking() }
    LaunchedEffect(state.hikerNameError, state.hikerIdNumberError, state.hikerPhoneError,
        state.hikerEmailError, state.memberErrors, state.emergencyContactNameError,
        state.emergencyContactPhoneError, state.termsError) {
        if (attempted && listOf(state.hikerNameError, state.hikerIdNumberError, state.hikerPhoneError,
                state.hikerEmailError, state.emergencyContactNameError, state.emergencyContactPhoneError,
                state.termsError).any { it != null } || attempted && state.memberErrors.isNotEmpty()) {
            snackbar.showSnackbar("Lengkapi data yang ditandai sebelum melanjutkan.")
        }
    }
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .ambientAlpineBackdrop()
            .imePadding(),
        containerColor = Color.Transparent,
        topBar = {
            Column {
                BookingTopBar("Pendaftaran Pendakian", onNavigateBack)
                BookingStepIndicator(1, availableSteps = if (busy) emptySet() else setOf(1, 2), onStepClick = {
                    if (it == 2) submit()
                })
            }
        },
        bottomBar = {
            BookingBottomBar {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Total Pembayaran", style = MaterialTheme.typography.labelSmall, color = AlpineTextSecondary)
                        Text(bookingMoney((schedule?.price ?: 0.0) * state.ticketQuantity),
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = AlpineSkyAccent)
                    }
                    BookingAction("Lanjutkan →", submit, enabled = mountain != null && schedule != null, loading = busy)
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(scroll)
            .padding(horizontal = 20.dp).padding(top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            BookingCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(64.dp).clip(RoundedCornerShape(13.dp)).background(AlpineCardElevated), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Terrain, null, Modifier.size(30.dp), AlpineSkyAccent)
                        AsyncImage(model = mountain?.images?.firstOrNull(), contentDescription = mountain?.name,
                            modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(mountain?.name ?: "Memuat gunung…", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${mountain?.location.orEmpty()} • ${mountain?.elevationMeters?.let { java.text.NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(it) } ?: "—"}m",
                            style = MaterialTheme.typography.bodySmall, color = AlpineTextSecondary)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Default.CalendarMonth, null, Modifier.size(14.dp), AlpineEmerald)
                            Text(schedule?.let { bookingDate(it.startDate) + if (it.endDate.isNotBlank() && it.endDate != it.startDate) " – ${bookingDate(it.endDate)}" else "" } ?: "Memuat jadwal…",
                                style = MaterialTheme.typography.labelSmall, color = AlpineEmerald)
                        }
                    }
                }
            }
            BookingCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Jumlah Pendaki", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Maksimal 5 orang", style = MaterialTheme.typography.labelSmall, color = AlpineTextSecondary)
                    }
                    IconButton({ viewModel.onTicketQuantityChanged(state.ticketQuantity - 1) }, enabled = !busy && state.ticketQuantity > 1) {
                        Icon(Icons.Default.Remove, "Kurangi jumlah pendaki", tint = if (state.ticketQuantity > 1) AlpineSkyAccent else AlpineTextMuted)
                    }
                    Text("${state.ticketQuantity}", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.titleMedium)
                    IconButton({ viewModel.onTicketQuantityChanged(state.ticketQuantity + 1) }, enabled = !busy && state.ticketQuantity < 5) {
                        Icon(Icons.Default.Add, "Tambah jumlah pendaki", tint = if (state.ticketQuantity < 5) AlpineSkyAccent else AlpineTextMuted)
                    }
                }
                Surface(color = AlpineEmerald.copy(alpha = .10f), shape = RoundedCornerShape(11.dp)) {
                    Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bolt, null, Modifier.size(18.dp), AlpineEmerald)
                        Text("Isi Cepat dari Profil", Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = AlpineEmerald)
                        TextButton(viewModel::openQuickFillDialog, enabled = !busy) {
                            Text("Isi Cepat", color = AlpineEmerald, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            BookingAccordion("Posko Asal • ${state.originPostName.ifBlank { "Pilih posko" }}") {
                BookingOriginPostCard(mountainName = mountain?.name.orEmpty(), mountainLocation = mountain?.location.orEmpty(),
                    selectedCode = state.originPostCode, selectedName = state.originPostName, selectedGate = state.originGate,
                    presets = state.originPostPresets, isCustomMode = state.isCustomOriginPost, enabled = !busy,
                    onSelectPreset = viewModel::selectOriginPostPreset, onEnableCustom = viewModel::enableCustomOriginPost,
                    onCustomNameChange = viewModel::onCustomOriginPostNameChanged,
                    onCustomCodeChange = viewModel::onCustomOriginPostCodeChanged,
                    onCustomGateChange = viewModel::onCustomOriginGateChanged)
            }
            BookingCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Ketua Rombongan", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("PEMESAN", style = MaterialTheme.typography.labelSmall, color = AlpineSkyAccent)
                }
                BookingField(state.hikerName, viewModel::onHikerNameChanged, "Nama Lengkap Ketua (Sesuai KTP)",
                    placeholder = "Nama sesuai identitas", error = state.hikerNameError, enabled = !busy)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Nomor Identitas (NIK KTP)", Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = AlpineTextSecondary)
                        Text("${if (state.hikerIdNumber.length == 16) "✓ " else ""}${state.hikerIdNumber.length}/16 Digit",
                            fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall,
                            color = if (state.hikerIdNumber.length == 16) AlpineEmerald else AlpineTextMuted)
                    }
                    OutlinedTextField(state.hikerIdNumber, viewModel::onHikerIdNumberChanged, Modifier.fillMaxWidth(),
                        singleLine = true, enabled = !busy, isError = state.hikerIdNumberError != null,
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        placeholder = { Text("16 digit NIK", style = MaterialTheme.typography.bodySmall) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        shape = RoundedCornerShape(11.dp), colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = AlpineCardInset, unfocusedContainerColor = AlpineCardInset, unfocusedBorderColor = AlpineBorder))
                    state.hikerIdNumberError?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BookingField(state.hikerPhone, viewModel::onHikerPhoneChanged, "No. WhatsApp", Modifier.weight(1f),
                        "08xxxxxxxxxx", state.hikerPhoneError, KeyboardType.Phone, enabled = !busy)
                    BookingField(state.hikerEmail, viewModel::onHikerEmailChanged, "Email Aktif", Modifier.weight(1f),
                        "nama@email.com", state.hikerEmailError, KeyboardType.Email, enabled = !busy)
                }
            }
            state.members.forEachIndexed { index, member ->
                BookingCard {
                    Text("Anggota ${index + 1}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    BookingField(member.name, { viewModel.onMemberNameChanged(index, it) }, "Nama Lengkap (Sesuai KTP)",
                        error = state.memberErrors[index]?.first, enabled = !busy)
                    BookingField(member.idNumber, { viewModel.onMemberIdNumberChanged(index, it) }, "NIK KTP",
                        error = state.memberErrors[index]?.second, keyboard = KeyboardType.Number, mono = true, enabled = !busy)
                    BookingField(member.phone, { viewModel.onMemberPhoneChanged(index, it) }, "No. WhatsApp",
                        keyboard = KeyboardType.Phone, enabled = !busy)
                }
            }
            BookingCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.ContactPhone, null, Modifier.size(18.dp), AlpineEmerald)
                    Text("Kontak Darurat (Wajib)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Text("Kerabat yang tidak ikut mendaki, untuk keadaan darurat.", style = MaterialTheme.typography.labelSmall, color = AlpineTextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BookingField(state.emergencyContactName, viewModel::onEmergencyContactNameChanged, "Nama Kerabat", Modifier.weight(1f),
                        "Nama kerabat", state.emergencyContactNameError, enabled = !busy)
                    BookingField(state.emergencyContactPhone, viewModel::onEmergencyContactPhoneChanged, "No. HP Darurat", Modifier.weight(1f),
                        "08xxxxxxxxxx", state.emergencyContactPhoneError, KeyboardType.Phone, enabled = !busy)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(state.isTermsAccepted, viewModel::onTermsAcceptedChanged, enabled = !busy,
                    colors = CheckboxDefaults.colors(checkedColor = AlpineBlueAccent, checkmarkColor = Color.White))
                Text("Saya menyatakan data benar dan menyetujui aturan keselamatan, konservasi, serta membawa turun sampah.",
                    style = MaterialTheme.typography.labelSmall, color = AlpineTextSecondary)
            }
            state.termsError?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error) }
        }
    }
    GoSummitModalVisibility(state.showQuickFillDialog) {
        QuickFillHikersDialog(state.savedHikers, state.ticketQuantity,
            viewModel::closeQuickFillDialog, viewModel::applyQuickFill)
    }
}

/**
 * Modal dialog for selecting members from user profile saved hikers.
 */
@Composable
private fun QuickFillHikersDialog(
    savedHikers: List<HikerMember>,
    targetQuantity: Int,
    onDismiss: () -> Unit,
    onApply: (List<HikerMember>) -> Unit
) {
    val colors = GoSummitThemeColors.current
    var selectedIds by remember {
        mutableStateOf(savedHikers.take(targetQuantity).map { it.id }.toSet())
    }

    GoSummitDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.75f)
                .liquidGlass(shape = RoundedCornerShape(24.dp), tier = LiquidGlassTier.Overlay),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.emeraldBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = colors.emeraldText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Isi Cepat dari Profil",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Pilih hingga $targetQuantity pendaki rombongan",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceInset)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                HorizontalDivider(color = colors.border.copy(alpha = 0.7f))

                if (savedHikers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Belum Ada Data Rombongan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Anda dapat menyimpan data 5 pendaki di menu Profil > Data Rombongan Tersimpan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        savedHikers.forEach { hiker ->
                            val isChecked = selectedIds.contains(hiker.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isChecked) colors.emeraldBg else colors.surfaceInset
                                    )
                                    .border(
                                        1.dp,
                                        if (isChecked) colors.emeraldBorder else colors.border,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        selectedIds = if (isChecked) {
                                            selectedIds - hiker.id
                                        } else {
                                            if (selectedIds.size < targetQuantity) {
                                                selectedIds + hiker.id
                                            } else {
                                                selectedIds.drop(1).toSet() + hiker.id
                                            }
                                        }
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { check ->
                                        selectedIds = if (check) {
                                            if (selectedIds.size < targetQuantity) {
                                                selectedIds + hiker.id
                                            } else {
                                                selectedIds.drop(1).toSet() + hiker.id
                                            }
                                        } else {
                                            selectedIds - hiker.id
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = AlpineEmeraldDark,
                                        uncheckedColor = colors.textSecondary,
                                        checkmarkColor = Color.White
                                    )
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = hiker.name.ifBlank { "Pendaki Tanpa Nama" },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary,
                                            fontSize = 13.sp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(
                                                    if (hiker.isLeader) colors.infoBg else colors.surfaceSubtle
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (hiker.isLeader) "Ketua" else "Anggota",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (hiker.isLeader) colors.skyAccent else colors.textSecondary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "NIK: ${hiker.idNumber.ifBlank { "-" }} • ${hiker.phone.ifBlank { "-" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = colors.border.copy(alpha = 0.7f))

                // Bottom Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal", color = colors.textSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val selectedHikers = savedHikers.filter { selectedIds.contains(it.id) }
                            onApply(selectedHikers)
                        },
                        enabled = selectedIds.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AlpineEmeraldDark,
                            disabledContainerColor = colors.surfaceInset
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Terapkan Data (${selectedIds.size})", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingOriginPostCard(
    mountainName: String,
    mountainLocation: String,
    selectedCode: String,
    selectedName: String,
    selectedGate: String,
    presets: List<OriginPostPreset>,
    isCustomMode: Boolean,
    enabled: Boolean,
    onSelectPreset: (OriginPostPreset) -> Unit,
    onEnableCustom: () -> Unit,
    onCustomNameChange: (String) -> Unit,
    onCustomCodeChange: (String) -> Unit,
    onCustomGateChange: (String) -> Unit
) {
    val colors = GoSummitThemeColors.current
    val resolvedPresets = presets.ifEmpty {
        OriginPostCatalog.getOriginPresetsForMountain(mountainName, mountainLocation)
    }
    val displayOrigin = OriginPostCatalog.resolveOriginPost(
        mountainName = mountainName,
        storedCode = selectedCode,
        storedName = selectedName,
        storedGate = selectedGate,
        mountainLocation = mountainLocation
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = RoundedCornerShape(20.dp),
                tier = LiquidGlassTier.Card,
                borderOverride = colors.infoBorder
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.infoBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Route,
                            contentDescription = null,
                            tint = colors.skyAccent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Posko Asal Keberangkatan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = "Pilih jalur posko atau custom sesuai rencana",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.infoBg,
                    border = BorderStroke(1.dp, colors.infoBorder)
                ) {
                    Text(
                        text = displayOrigin.code,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.skyAccent,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Preset chips + Custom chip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                resolvedPresets.forEach { preset ->
                    val isSelected = !isCustomMode &&
                        (selectedName.equals(preset.name, ignoreCase = true) ||
                            (selectedName.isBlank() && preset == resolvedPresets.first()))
                    Surface(
                        onClick = { if (enabled) onSelectPreset(preset) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) colors.primarySolid else colors.surfaceInset,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) colors.primarySolid else colors.border
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = preset.code,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = if (isSelected) Color.White else colors.skyAccent
                            )
                            Text(
                                text = preset.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = if (isSelected) Color.White else colors.textPrimary
                            )
                        }
                    }
                }

                Surface(
                    onClick = { if (enabled) onEnableCustom() },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCustomMode) colors.emeraldBg else colors.surfaceInset,
                    border = BorderStroke(
                        1.dp,
                        if (isCustomMode) colors.emeraldBorder else colors.border
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = if (isCustomMode) colors.emeraldText else colors.textSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Custom Sendiri",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isCustomMode) colors.emeraldText else colors.textPrimary
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isCustomMode) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    GoSummitTextField(
                        value = selectedName,
                        onValueChange = onCustomNameChange,
                        label = "Nama Posko / Jalur Asal",
                        placeholder = "Contoh: Via Torean atau Basecamp Garung",
                        leadingIcon = Icons.Default.LocationOn,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        enabled = enabled
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(0.95f)) {
                            GoSummitTextField(
                                value = selectedCode,
                                onValueChange = onCustomCodeChange,
                                label = "Kode 3 Huruf",
                                placeholder = "TRN",
                                leadingIcon = Icons.Default.Route,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                enabled = enabled
                            )
                        }
                        Box(modifier = Modifier.weight(1.35f)) {
                            GoSummitTextField(
                                value = selectedGate,
                                onValueChange = onCustomGateChange,
                                label = "Gate Posko",
                                placeholder = "POSKO 01",
                                leadingIcon = Icons.Default.Terrain,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                enabled = enabled
                            )
                        }
                    }
                }
            }
        }
    }
}
