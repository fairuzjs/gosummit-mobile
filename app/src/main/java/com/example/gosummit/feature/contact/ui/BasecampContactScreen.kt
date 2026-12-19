package com.example.gosummit.feature.contact.ui

import com.example.gosummit.core.common.LocalGoSummitNotifications
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.gosummit.domain.model.BasecampContact
import com.example.gosummit.domain.model.STATIC_BASECAMP_CONTACTS
import com.example.gosummit.ui.theme.*
import java.util.Locale

private val WhatsAppForestGreen = Color(0xFF047857)

private fun formatDisplayPhone(phone: String): String {
    val clean = phone.replace(" ", "").replace("-", "")
    return if (clean.startsWith("+62") && clean.length >= 11) {
        val part1 = clean.substring(3, minOf(6, clean.length))
        val part2 = clean.substring(minOf(6, clean.length), minOf(10, clean.length))
        val part3 = if (clean.length > 10) clean.substring(10) else ""
        if (part3.isNotEmpty()) "+62 $part1-$part2-$part3" else "+62 $part1-$part2"
    } else if (clean.startsWith("08") && clean.length >= 10) {
        val part1 = "8" + clean.substring(2, minOf(4, clean.length))
        val part2 = clean.substring(minOf(4, clean.length), minOf(8, clean.length))
        val part3 = if (clean.length > 8) clean.substring(8) else ""
        if (part3.isNotEmpty()) "+62 $part1-$part2-$part3" else "+62 $part1-$part2"
    } else {
        phone
    }
}

private val IndonesianLocale = Locale.forLanguageTag("id-ID")

private fun formatElevation(elevation: Int): String {
    return String.format(IndonesianLocale, "%,d", elevation).replace(',', '.') + " mdpl"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasecampContactScreen(
    onNavigateBack: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val context = LocalContext.current
    val notifications = LocalGoSummitNotifications.current
    val keyboard = LocalSoftwareKeyboardController.current
    val clipboardManager = LocalClipboardManager.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedMountainFilter by rememberSaveable { mutableStateOf("Semua") }

    val mountainsList = remember {
        listOf("Semua") + STATIC_BASECAMP_CONTACTS.map { it.mountainName }.distinct()
    }

    val filteredContacts = remember(searchQuery, selectedMountainFilter) {
        val query = searchQuery.trim().lowercase()
        STATIC_BASECAMP_CONTACTS.filter { contact ->
            val matchesMountain = selectedMountainFilter == "Semua" || contact.mountainName == selectedMountainFilter
            val matchesSearch = query.isEmpty() ||
                contact.basecampName.lowercase().contains(query) ||
                contact.mountainName.lowercase().contains(query) ||
                contact.trailName.lowercase().contains(query) ||
                contact.location.lowercase().contains(query) ||
                contact.province.lowercase().contains(query)
            matchesMountain && matchesSearch
        }
    }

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
                            text = "Kontak Basecamp",
                            fontWeight = FontWeight.Bold,
                            color = colors.headerContent,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${STATIC_BASECAMP_CONTACTS.size} Posko & Basecamp Resmi",
                            color = colors.headerSubtitle,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Search Bar & Filter Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari basecamp, gunung, atau daerah…") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = colors.skyAccent
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Hapus pencarian",
                                        tint = colors.textSecondary
                                    )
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

                    // Mountain filter chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        mountainsList.forEach { mountain ->
                            val isSelected = selectedMountainFilter == mountain
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedMountainFilter = mountain },
                                label = {
                                    Text(
                                        text = if (mountain == "Semua") "Semua (${STATIC_BASECAMP_CONTACTS.size})"
                                        else "${mountain.removePrefix("Gunung ")} (${STATIC_BASECAMP_CONTACTS.count { it.mountainName == mountain }})"
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primarySolid,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White,
                                    containerColor = colors.surface,
                                    labelColor = colors.textPrimary,
                                    iconColor = colors.textSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = colors.border,
                                    selectedBorderColor = colors.primarySolid
                                ),
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
                                } else {
                                    { Icon(Icons.Default.Terrain, null, Modifier.size(16.dp)) }
                                }
                            )
                        }
                    }
                }
            }

            // Emergency Advisory Banner
            item {
                val bannerShape = RoundedCornerShape(18.dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(
                            shape = bannerShape,
                            tier = LiquidGlassTier.Card,
                            tintOverride = colors.infoBg,
                            borderOverride = colors.infoBorder,
                            elevationOverride = 0.dp
                        ),
                    color = Color.Transparent,
                    shape = bannerShape
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.skyAccent.copy(alpha = 0.16f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = colors.skyAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Simpan Nomor Sebelum Mendaki",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Jalur pendakian minim sinyal seluler. Simpan kontak pengelola basecamp untuk kesiapan darurat.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.infoText
                            )
                        }
                    }
                }
            }

            // Contact List
            if (filteredContacts.isEmpty()) {
                item {
                    val emptyShape = RoundedCornerShape(20.dp)
                    Surface(
                        color = Color.Transparent,
                        shape = emptyShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(shape = emptyShape, tier = LiquidGlassTier.Card)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.SearchOff,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Kontak tidak ditemukan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Coba gunakan kata kunci nama basecamp atau gunung lainnya.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredContacts, key = { it.id }) { contact ->
                    BasecampContactCard(
                        contact = contact,
                        onCallClick = {
                            runCatching {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phoneNumber}"))
                                context.startActivity(intent)
                            }.onFailure {
                                notifications.show("Tidak dapat membuka dialer telepon")
                            }
                        },
                        onWhatsAppClick = {
                            runCatching {
                                val message = "Halo pengelola ${contact.basecampName}, saya ingin bertanya mengenai informasi jalur pendakian ${contact.mountainName}."
                                val url = "https://wa.me/${contact.whatsappNumber}?text=${Uri.encode(message)}"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            }.onFailure {
                                notifications.show("Aplikasi WhatsApp tidak terpasang")
                            }
                        },
                        onCopyPhone = {
                            val formatted = formatDisplayPhone(contact.phoneNumber)
                            clipboardManager.setText(AnnotatedString(formatted))
                            notifications.show("Nomor $formatted disalin ke clipboard")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BasecampContactCard(
    contact: BasecampContact,
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onCopyPhone: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val cardShape = RoundedCornerShape(22.dp)
    Surface(
        shape = cardShape,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = cardShape, tier = LiquidGlassTier.Card)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Section: Rounded Square Image (14dp) + Info Texts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Rounded Square Image (14dp) with status indicator dot
                Box(
                    modifier = Modifier.size(66.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    AsyncImage(
                        model = contact.imageUrl,
                        contentDescription = contact.basecampName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                    )

                    // Active Status Dot at bottom-right of rounded square
                    Box(
                        modifier = Modifier
                            .offset(x = 2.dp, y = 2.dp)
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(colors.surface)
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(if (contact.status == "Buka") colors.emerald else StatusWarningOrange)
                        )
                    }
                }

                // Header Information Texts
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Mountain Name Tag (Left) & Operational Hours (Right)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Icon(
                                Icons.Default.Terrain,
                                contentDescription = null,
                                tint = colors.emeraldText,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = contact.mountainName.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.emeraldText,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Operational Hours Badge
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.emeraldBg,
                            border = BorderStroke(1.dp, colors.emeraldBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = colors.emeraldText,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = contact.operationalHours,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.emeraldText
                                )
                            }
                        }
                    }

                    // Basecamp Name
                    Text(
                        text = contact.basecampName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Trail Name
                    Text(
                        text = contact.trailName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Normal,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Location with Pin Icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = contact.location,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Middle Section: Elevasi + Kontak Posko (Monospace Phone + One-tap Copy)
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Column: Elevasi
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.Height,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = "ELEVASI",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textSecondary,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = formatElevation(contact.elevationMeters),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = colors.textPrimary
                            )
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    // Vertical Divider
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(28.dp)
                            .background(colors.border)
                    )

                    Spacer(Modifier.width(12.dp))

                    // Right Column: Kontak Posko
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "KONTAK POSKO",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textSecondary,
                            letterSpacing = 0.5.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatDisplayPhone(contact.phoneNumber),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = colors.textPrimary
                            )

                            // One-tap Copy Button
                            Surface(
                                onClick = onCopyPhone,
                                shape = RoundedCornerShape(8.dp),
                                color = colors.surfaceElevated,
                                border = BorderStroke(1.dp, colors.border)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Salin",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Section: Panggil & WhatsApp Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Panggil Button
                OutlinedButton(
                    onClick = onCallClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.surfaceSubtle,
                        contentColor = colors.textPrimary
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "Panggil",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                // WhatsApp Button (Rich Forest/Emerald Green container)
                Button(
                    onClick = onWhatsAppClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppForestGreen,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "WhatsApp",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}
