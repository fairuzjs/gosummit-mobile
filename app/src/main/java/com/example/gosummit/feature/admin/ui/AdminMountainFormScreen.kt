package com.example.gosummit.feature.admin.ui

import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitModalItem
import com.example.gosummit.core.common.GoSummitModalVisibility
import com.example.gosummit.core.common.GoSummitDismissButton
import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.LocalGoSummitNotifications
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gosummit.core.common.GoSummitPrimaryButton
import com.example.gosummit.domain.model.AdminConstants
import com.example.gosummit.feature.admin.viewmodel.AdminMountainFormViewModel
import com.example.gosummit.ui.theme.AlpineEmeraldDark
import com.example.gosummit.ui.theme.GoSummitThemeColors
import java.io.ByteArrayOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMountainFormScreen(
    mountainId: String? = null,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminMountainFormViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val formState by viewModel.formState.collectAsState()
    val snackbarHostState = LocalGoSummitNotifications.current
    val context = LocalContext.current

    var newRequirementText by remember { mutableStateOf("") }
    var provinceDropdownExpanded by remember { mutableStateOf(false) }
    var showAddUrlDialog by remember { mutableStateOf(false) }
    var urlInputText by remember { mutableStateOf("") }
    var selectedImageUriForCrop by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(mountainId) {
        viewModel.initForm(mountainId)
    }

    LaunchedEffect(formState.isSavedSuccess) {
        if (formState.isSavedSuccess) {
            onNavigateBack()
        }
    }

    LaunchedEffect(formState.errorMessage, formState.successMessage) {
        val msg = formState.successMessage ?: formState.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg, status = if (formState.successMessage != null) NotificationStatus.Success else NotificationStatus.Error)
            viewModel.clearFeedback()
        }
    }

    // Photo Picker with Cropping Flow
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUriForCrop = uri
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (formState.isEditMode) "Edit Data Gunung" else "Tambah Gunung Baru",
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
                actions = {
                    TextButton(
                        onClick = { viewModel.saveMountain() },
                        enabled = !formState.isSaving
                    ) {
                        if (formState.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = colors.skyAccent
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = colors.skyAccent)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Simpan", fontWeight = FontWeight.Bold, color = colors.skyAccent)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.headerBg)
            )
        },
        containerColor = colors.bg
    ) { innerPadding ->
        if (formState.isLoadingData) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.skyAccent)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Section 1: Informasi Utama
                AdminCardSection(
                    title = "Informasi Utama",
                    subtitle = "Identitas dan data geografis jalur pendakian",
                    icon = Icons.Default.Terrain,
                    iconTint = colors.skyAccent
                ) {
                    // Nama Gunung
                    AdminInputField(
                        label = "Nama Gunung",
                        value = formState.name,
                        onValueChange = { viewModel.onNameChange(it) },
                        isRequired = true,
                        placeholder = "Contoh: Gunung Rinjani"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Lokasi / Basecamp
                    AdminInputField(
                        label = "Lokasi Basecamp / Kabupaten",
                        value = formState.location,
                        onValueChange = { viewModel.onLocationChange(it) },
                        isRequired = true,
                        placeholder = "Contoh: Sembalun, Lombok Timur"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Dropdown Provinsi
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Provinsi",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = " *",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.dangerText,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))

                        ExposedDropdownMenuBox(
                            expanded = provinceDropdownExpanded,
                            onExpandedChange = { provinceDropdownExpanded = !provinceDropdownExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = formState.province,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = provinceDropdownExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = colors.textPrimary,
                                    unfocusedTextColor = colors.textPrimary,
                                    focusedContainerColor = colors.surfaceInset,
                                    unfocusedContainerColor = colors.surfaceInset,
                                    focusedBorderColor = colors.primary,
                                    unfocusedBorderColor = colors.border
                                ),
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = provinceDropdownExpanded,
                                onDismissRequest = { provinceDropdownExpanded = false },
                                containerColor = colors.surface
                            ) {
                                AdminConstants.INDONESIA_PROVINCES.forEach { prov ->
                                    DropdownMenuItem(
                                        text = { Text(prov, color = colors.textPrimary) },
                                        onClick = {
                                            viewModel.onProvinceChange(prov)
                                            provinceDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Link Lokasi Google Maps
                    AdminInputField(
                        label = "Tautan / Link Lokasi Google Maps (Opsional)",
                        value = formState.locationUrl,
                        onValueChange = { viewModel.onLocationUrlChange(it) },
                        placeholder = "Contoh: https://maps.app.goo.gl/... atau koordinat",
                        leadingIcon = Icons.Default.Place
                    )

                    Spacer(modifier = Modifier.height(14.dp))


                    // Ketinggian Puncak
                    AdminInputField(
                        label = "Ketinggian Puncak (mdpl)",
                        value = formState.elevationMeters,
                        onValueChange = { viewModel.onElevationChange(it) },
                        isRequired = true,
                        placeholder = "Contoh: 3726",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Tingkat Kesulitan
                    Text(
                        text = "Tingkat Kesulitan Jalur",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminConstants.DIFFICULTIES.forEach { diff ->
                            val isSelected = formState.difficulty == diff
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.onDifficultyChange(diff) },
                                label = { Text(diff) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = colors.surface,
                                    labelColor = colors.textSecondary,
                                    selectedContainerColor = colors.infoBg,
                                    selectedLabelColor = colors.skyAccent
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = colors.border,
                                    selectedBorderColor = colors.infoBorder
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Deskripsi Gunung
                    AdminInputField(
                        label = "Deskripsi Gunung",
                        value = formState.description,
                        onValueChange = { viewModel.onDescriptionChange(it) },
                        placeholder = "Ceritakan keindahan puncak, lanskap sabana, dan rute pendakian...",
                        singleLine = false,
                        minLines = 4,
                        maxLines = 8
                    )
                }

                // Section 2: Galeri Foto
                AdminCardSection(
                    title = "Galeri Foto Jalur & Puncak",
                    subtitle = "Unggah dari galeri ponsel Anda atau tambahkan tautan link foto.",
                    icon = Icons.Default.AddPhotoAlternate,
                    iconTint = colors.skyAccent
                ) {
                    // Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { photoPickerLauncher.launch("image/*") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = colors.skyAccent
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.infoBorder)
                        ) {
                            if (formState.isUploadingImage) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.skyAccent
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Mengunggah...", fontSize = 13.sp)
                            } else {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Pilih Galeri", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                urlInputText = ""
                                showAddUrlDialog = true
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = colors.emeraldText
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.emeraldBorder)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Link,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+ Link URL", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Photos Horizontal Carousel
                    if (formState.images.isNotEmpty()) {
                        Text(
                            text = "${formState.images.size} Foto Terdaftar:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            formState.images.forEachIndexed { index, imageUrl ->
                                val isCover = index == 0
                                Box(
                                    modifier = Modifier
                                        .width(135.dp)
                                        .height(115.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.surfaceInset)
                                        .border(
                                            width = if (isCover) 2.dp else 1.dp,
                                            color = if (isCover) colors.emerald else colors.border,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                ) {
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    // Cover Badge or Set as Cover Action
                                    if (isCover) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(6.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(AlpineEmeraldDark)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "COVER",
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .fillMaxWidth()
                                                .background(Color.Black.copy(alpha = 0.72f))
                                                .clickable { viewModel.setCoverImage(imageUrl) }
                                                .padding(vertical = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.StarBorder,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Jadikan Cover",
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    // Remove Button
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.75f))
                                            .clickable { viewModel.removeImage(imageUrl) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Hapus",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.surfaceInset)
                                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada foto gunung yang diunggah.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                // Section 3: Regulasi & SOP Persyaratan
                AdminCardSection(
                    title = "Persyaratan & Regulasi SOP",
                    subtitle = "Dokumen atau perlengkapan wajib yang harus dipenuhi calon pendaki.",
                    icon = Icons.Default.Badge,
                    iconTint = colors.skyAccent
                ) {
                    formState.requirements.forEachIndexed { index, req ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.surfaceInset)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "• $req",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { viewModel.removeRequirement(index) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Hapus syarat",
                                    tint = colors.dangerText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Input New Requirement
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newRequirementText,
                            onValueChange = { newRequirementText = it },
                            placeholder = { Text("Tambah persyaratan baru...", color = colors.textMuted, fontSize = 13.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                focusedContainerColor = colors.surfaceInset,
                                unfocusedContainerColor = colors.surfaceInset,
                                focusedBorderColor = colors.primary,
                                unfocusedBorderColor = colors.border
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (newRequirementText.isNotBlank()) {
                                    viewModel.addRequirement(newRequirementText)
                                    newRequirementText = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.primarySolid)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Tambah",
                                tint = Color.White
                            )
                        }
                    }
                }

                // Section 4: Informasi Keselamatan
                AdminCardSection(
                    title = "Informasi Keselamatan",
                    subtitle = "Protokol keamanan, kontak darurat, dan antisipasi cuaca ekstrem",
                    icon = Icons.Default.Security,
                    iconTint = colors.skyAccent
                ) {
                    AdminInputField(
                        label = "Peringatan Cuaca & Batas Aman",
                        value = formState.safetyInformation,
                        onValueChange = { viewModel.onSafetyInfoChange(it) },
                        placeholder = "Contoh: Waspadai badai kabut di punggungan dan suhu puncak mencapai 4°C di malam hari...",
                        singleLine = false,
                        minLines = 3,
                        maxLines = 6
                    )
                }

                // Section 5: Pengaturan Visibilitas & Status
                AdminCardSection(
                    title = "Visibilitas & Promosi",
                    subtitle = "Atur status publikasi dan posisi penempatan di aplikasi",
                    icon = Icons.Default.Visibility,
                    iconTint = colors.skyAccent
                ) {
                    // Status Aktif
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Status Jalur Aktif",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Jalur dapat dilihat dan dipesan oleh pendaki.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Switch(
                            checked = formState.status == "active",
                            onCheckedChange = { viewModel.onStatusChange(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AlpineEmeraldDark,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = colors.border
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Rekomendasi Utama
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Rekomendasi Utama (Featured)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Tampilkan di banner teratas beranda aplikasi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Switch(
                            checked = formState.isRecommended,
                            onCheckedChange = { viewModel.onRecommendedChange(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = colors.primarySolid,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = colors.border
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Populer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tandai Populer",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Masuk ke daftar gunung terpopuler pilihan pendaki.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Switch(
                            checked = formState.isPopular,
                            onCheckedChange = { viewModel.onPopularChange(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = colors.primarySolid,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = colors.border
                            )
                        )
                    }
                }

                // Save Button
                GoSummitPrimaryButton(
                    text = if (formState.isEditMode) "Perbarui Data Gunung" else "Simpan Gunung Baru",
                    onClick = { viewModel.saveMountain() },
                    isLoading = formState.isSaving
                )

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    // Dialog Tambah Link URL Foto
    GoSummitModalVisibility(showAddUrlDialog) {
        GoSummitConfirmationDialog(
            onDismissRequest = { showAddUrlDialog = false },
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.Link,
                    tint = colors.primary,
                    containerColor = colors.infoBg,
                    borderColor = colors.infoBorder
                )
            },
            title = {
                Text(
                    text = "Tambah Link URL Foto",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Column {
                    Text(
                        text = "Tempel link gambar dari web (Unsplash, Cloudinary, Imgur, dll):",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    AdminInputField(
                        label = "URL Gambar",
                        value = urlInputText,
                        onValueChange = { urlInputText = it },
                        placeholder = "https://images.unsplash.com/..."
                    )
                }
            },
            confirmButton = {
                GoSummitConfirmButton(
                    onClick = {
                        if (urlInputText.isNotBlank()) {
                            viewModel.addImageUrl(urlInputText)
                            showAddUrlDialog = false
                        }
                    }
                ) {
                    Text("Tambahkan")
                }
            },
            dismissButton = {
                GoSummitDismissButton(onClick = { showAddUrlDialog = false }) {
                    Text("Batal")
                }
            },
            containerColor = colors.surface
        )
    }

    // Modal Dialog Pemotong & Penyesuaian Foto (Image Cropper)
    GoSummitModalItem(selectedImageUriForCrop) { cropUri ->
        ImageCropperDialog(
            imageUri = cropUri,
            onDismiss = { selectedImageUriForCrop = null },
            onCropSuccess = { croppedBytes ->
                selectedImageUriForCrop = null
                viewModel.uploadImage(croppedBytes)
            },
            onUploadOriginal = {
                val uriToUpload = selectedImageUriForCrop
                selectedImageUriForCrop = null
                if (uriToUpload != null) {
                    val bytes = compressImageUri(context, uriToUpload) ?: try {
                        context.contentResolver.openInputStream(uriToUpload)?.use { it.readBytes() }
                    } catch (_: Exception) { null }
                    if (bytes != null) {
                        viewModel.uploadImage(bytes)
                    }
                }
            }
        )
    }
}

private fun compressImageUri(context: Context, uri: Uri): ByteArray? {
    return try {
        // Step 1: Decode bounds only to prevent OutOfMemoryError on 10MB+ images
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }

        val outW = boundsOptions.outWidth
        val outH = boundsOptions.outHeight
        if (outW <= 0 || outH <= 0) return null

        val maxDim = 1280
        var sampleSize = 1
        val maxSide = maxOf(outW, outH)
        while (maxSide / sampleSize > maxDim) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: return null

        // Step 2: Handle EXIF orientation
        val orientation = try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = android.media.ExifInterface(stream)
                exif.getAttributeInt(
                    android.media.ExifInterface.TAG_ORIENTATION,
                    android.media.ExifInterface.ORIENTATION_NORMAL
                )
            } ?: android.media.ExifInterface.ORIENTATION_NORMAL
        } catch (_: Throwable) {
            android.media.ExifInterface.ORIENTATION_NORMAL
        }

        val matrix = android.graphics.Matrix()
        when (orientation) {
            android.media.ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            android.media.ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            android.media.ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        }

        val oriented = if (!matrix.isIdentity) {
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        } else {
            decoded
        }

        val currentMax = maxOf(oriented.width, oriented.height)
        val finalBitmap = if (currentMax > maxDim) {
            val factor = maxDim.toFloat() / currentMax
            Bitmap.createScaledBitmap(
                oriented,
                (oriented.width * factor).toInt().coerceAtLeast(1),
                (oriented.height * factor).toInt().coerceAtLeast(1),
                true
            )
        } else {
            oriented
        }

        val baos = ByteArrayOutputStream()
        finalBitmap.compress(Bitmap.CompressFormat.JPEG, 82, baos)
        baos.toByteArray()
    } catch (_: Throwable) {
        null
    }
}
