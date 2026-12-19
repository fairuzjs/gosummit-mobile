package com.example.gosummit.feature.news.ui

import com.example.gosummit.core.common.LocalGoSummitNotifications
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.gosummit.domain.model.STATIC_MOUNTAIN_NEWS
import com.example.gosummit.feature.news.NewsBookmarkManager
import com.example.gosummit.ui.theme.*

private val ForestEmerald = Color(0xFF059669)
private val ForestEmeraldDark = Color(0xFF047857)
private val ForestEmeraldLight = Color(0xFFECFDF5)

private fun getCategoryBadgeColors(category: String, colors: GoSummitColors): Pair<Color, Color> {
    return when (category.lowercase()) {
        "regulasi" -> Pair(colors.purpleBg, colors.purpleText)
        "info jalur" -> Pair(colors.emeraldBg, colors.emeraldText)
        "cuaca" -> Pair(colors.infoBg, colors.infoText)
        "tips & gear" -> Pair(colors.warningBg, colors.warningText)
        else -> Pair(colors.surfaceInset, colors.textSecondary)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsDetailScreen(
    newsId: String,
    onNavigateBack: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val context = LocalContext.current
    val notifications = LocalGoSummitNotifications.current
    LaunchedEffect(Unit) {
        NewsBookmarkManager.init(context)
    }

    val news = remember(newsId) {
        STATIC_MOUNTAIN_NEWS.firstOrNull { it.id == newsId } ?: STATIC_MOUNTAIN_NEWS.first()
    }

    val bookmarkedIds by NewsBookmarkManager.bookmarksFlow.collectAsState()
    val isBookmarked = bookmarkedIds.contains(news.id)

    val (badgeBg, badgeTextColor) = getCategoryBadgeColors(news.category, colors)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(preserveTopBaseColor = true),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detail Kabar",
                        fontSize = 18.sp,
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
                    // Share Button
                    IconButton(
                        onClick = {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TITLE, news.title)
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${news.title}\n\nSumber Resmi: ${news.verifiedSource} (${news.mountainName})\nWaktu: ${news.releaseDate}\n\nDibagikan melalui aplikasi GoSummit."
                                )
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Bagikan Kabar Pendakian"))
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Bagikan",
                            tint = colors.headerContent
                        )
                    }

                    // Bookmark Toggle Button
                    IconButton(
                        onClick = {
                            val saved = NewsBookmarkManager.toggleBookmark(context, news.id)
                            notifications.show(if (saved) "Kabar disimpan ke bookmark" else "Dihapus dari bookmark")
                        }
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Simpan",
                            tint = if (isBookmarked) colors.emeraldText else colors.headerContent
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Image with Overlays
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                AsyncImage(
                    model = news.imageUrl,
                    contentDescription = news.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Bottom Gradient Scrim
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                            )
                        )
                )

                // Bottom Meta: Mountain Name & Read Duration
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Terrain,
                            contentDescription = null,
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = news.mountainName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.4f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "⏱️ ${news.readTimeMinutes} mnt baca",
                                fontSize = 11.5.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Article Body Container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                // Category & Release Date Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeBg
                    ) {
                        Text(
                            text = news.category,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeTextColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = news.releaseDate,
                        fontSize = 11.5.sp,
                        fontFamily = FontFamily.Monospace,
                        color = colors.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Full Title (Large, Bold, Non-truncated)
                Text(
                    text = news.title,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    lineHeight = 28.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Strip: "Sumber Resmi Terverifikasi"
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.emeraldBg,
                    border = BorderStroke(1.dp, colors.emeraldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.emerald.copy(alpha = 0.2f),
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Verified",
                                    tint = colors.emeraldText,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Sumber Resmi Terverifikasi",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.emeraldText
                            )
                            Text(
                                text = news.verifiedSource,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Soft Green Box: "📌 Intisari Penting untuk Pendaki"
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.emeraldBg,
                    border = BorderStroke(1.dp, colors.emeraldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "📌 Intisari Penting untuk Pendaki",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.emeraldText
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        news.keyTakeaways.forEach { takeaway ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "•",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.emeraldText,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(
                                    text = takeaway,
                                    fontSize = 12.5.sp,
                                    color = colors.textPrimary,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Full Article Paragraphs
                val paragraphs = news.content.split("\n\n").filter { it.isNotBlank() }
                paragraphs.forEach { paragraph ->
                    Text(
                        text = paragraph.trim(),
                        fontSize = 14.5.sp,
                        color = colors.textPrimary.copy(alpha = 0.88f),
                        lineHeight = 23.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = colors.border)
                Spacer(modifier = Modifier.height(20.dp))

                // Bottom Card: "Posko & Basecamp Terkait"
                val basecampShape = RoundedCornerShape(16.dp)
                Surface(
                    shape = basecampShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(shape = basecampShape, tier = LiquidGlassTier.Card)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.emeraldBg,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Terrain,
                                        contentDescription = null,
                                        tint = colors.emeraldText,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "POSKO & BASECAMP TERKAIT",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textMuted,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = news.relatedBasecampName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = news.relatedBasecampLocation,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Action Buttons: Call & WhatsApp
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Dial Button
                            Button(
                                onClick = {
                                    val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:${news.relatedBasecampPhone}")
                                    }
                                    context.startActivity(dialIntent)
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AlpineEmeraldDark,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = "Panggil",
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Hubungi Posko",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // WhatsApp Button
                            if (news.relatedBasecampWa.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        val waIntent = Intent(Intent.ACTION_VIEW).apply {
                                            data = Uri.parse("https://wa.me/${news.relatedBasecampWa}?text=Halo%20${Uri.encode(news.relatedBasecampName)},%20saya%20ingin%20konfirmasi%20informasi%20terkait%20${Uri.encode(news.title)}")
                                        }
                                        context.startActivity(waIntent)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, colors.emeraldBorder),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Chat,
                                        contentDescription = "WhatsApp",
                                        tint = colors.emeraldText,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "WhatsApp",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.emeraldText
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

