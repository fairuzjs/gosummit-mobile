package com.example.gosummit.feature.explore.ui.components

import java.util.Locale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.gosummit.core.common.Formatters
import com.example.gosummit.core.common.pressScale
import com.example.gosummit.core.navigation.LocalSharedHeroController
import com.example.gosummit.core.navigation.mountainHeroSharedElement
import com.example.gosummit.core.navigation.rememberHeroImageRequest
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.ui.theme.*

@Composable
fun MountainCard(
    mountain: Mountain,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    rating: Double = 0.0,
    reviewCount: Int = 0,
    price: Double? = null,
    heroTag: String? = null,
    isSharedElementEnabled: Boolean = true
) {
    val colors = GoSummitThemeColors.current
    val effectivePrice = price ?: getMountainPrice(mountain).toDouble()
    val sharedHeroController = LocalSharedHeroController.current
    val interactionSource = remember { MutableInteractionSource() }
    val heroImageUrl = mountain.images.firstOrNull()
        ?: "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=800"

    val formattedPrice = remember(effectivePrice) {
        Formatters.formatCurrencyId(effectivePrice)
    }

    val (diffBg, diffColor) = when (mountain.difficulty) {
        "Mudah" -> if (colors.isDark) Pair(Color(0xFF059669), Color.White) else Pair(Color(0xFFDCFCE7), Color(0xFF047857))
        "Sedang" -> if (colors.isDark) Pair(Color(0xFFD97706), Color.White) else Pair(Color(0xFFFEF3C7), Color(0xFFB45309))
        else -> if (colors.isDark) Pair(Color(0xFFDC2626), Color.White) else Pair(Color(0xFFFEE2E2), Color(0xFFDC2626))
    }

    val displayLocation = remember(mountain.location, mountain.province) {
        val loc = mountain.location.trim()
        val prov = mountain.province.trim()
        if (prov.isNotBlank() && !loc.contains(prov, ignoreCase = true)) {
            "$loc, $prov"
        } else {
            loc
        }
    }

    val isHeroCardActive = isSharedElementEnabled &&
        !heroTag.isNullOrBlank() &&
        sharedHeroController?.activeHero?.heroKey == heroTag
    val heroModel = rememberHeroImageRequest(
        imageUrl = heroImageUrl,
        isHeroActive = isHeroCardActive
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(
                interactionSource = interactionSource,
                enabled = heroTag.isNullOrBlank() || !isSharedElementEnabled
            )
            .liquidGlass(
                shape = RoundedCornerShape(22.dp),
                tier = LiquidGlassTier.Card
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current
            ) {
                if (!heroTag.isNullOrBlank()) {
                    sharedHeroController?.selectHero(
                        heroKey = heroTag,
                        mountain = mountain,
                        imageUrl = heroImageUrl,
                        sourceCornerRadius = 22.dp
                    )
                }
                onClick()
            },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            // 1. HERO IMAGE WITH FLOATING BADGES & SHADOW
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .background(AlpineNavyBg)
            ) {
                AsyncImage(
                    model = heroModel,
                    contentDescription = mountain.name,
                    onSuccess = { state ->
                        sharedHeroController?.recordImageCacheKey(heroImageUrl, state.result.memoryCacheKey)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .mountainHeroSharedElement(
                            heroKey = heroTag,
                            cornerRadius = 22.dp,
                            enabled = isSharedElementEnabled
                        ),
                    contentScale = ContentScale.Crop
                )

                val shadeBrush = remember {
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, AlpineNavyBg.copy(alpha = 0.78f))
                    )
                }

                // Bottom Gradient Shade for Depth
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .align(Alignment.BottomCenter)
                        .background(shadeBrush)
                )

                // Top-Left Floating Badges (Rating & Popular Tag)
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Rating Badge
                    val hasReviews = reviewCount > 0 || rating > 0.0
                    Surface(
                        color = AlpineNavyBg.copy(alpha = 0.70f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (hasReviews) StatusWarningOrange else Color(0xFF94A3B8),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (hasReviews) String.format(Locale.US, "%.1f", rating) else "0",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (hasReviews) Color.White else Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Popular Badge
                    if (mountain.isPopular || mountain.isRecommended) {
                        Surface(
                            color = Color(0xFFF59E0B),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "POPULER",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Top-Right Difficulty Badge
                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopEnd)
                        .clip(RoundedCornerShape(10.dp))
                        .background(diffBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = mountain.difficulty,
                        style = MaterialTheme.typography.labelSmall,
                        color = diffColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            // 2. CARD CONTENT BODY
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Name & Starting Price Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Text(
                            text = mountain.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Mulai dari",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                            fontSize = 10.sp
                        )
                        Text(
                            text = formattedPrice,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.skyAccent,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Location & Elevation Meta Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = colors.skyAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = displayLocation,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Text(
                        text = " • ",
                        color = colors.textMuted,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Icon(
                        imageVector = Icons.Default.Terrain,
                        contentDescription = null,
                        tint = colors.skyAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${mountain.elevationMeters} mdpl",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = colors.border)
                Spacer(modifier = Modifier.height(8.dp))

                // Footer: Status and Action Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isActive = mountain.status.equals("active", ignoreCase = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (isActive) colors.emeraldText else colors.dangerText)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isActive) "Jalur Buka • Kuota Tersedia" else "Jalur Ditutup Sementara",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isActive) colors.emeraldText else colors.dangerText,
                            fontSize = 11.sp
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Detail",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.skyAccent
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = colors.skyAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

fun getMountainPrice(mountain: Mountain): Int {
    return when {
        mountain.name.contains("Rinjani", true) -> 250000
        mountain.name.contains("Semeru", true) -> 200000
        mountain.name.contains("Merbabu", true) -> 175000
        mountain.name.contains("Sindoro", true) -> 160000
        mountain.name.contains("Sumbing", true) -> 165000
        mountain.name.contains("Prau", true) -> 150000
        mountain.name.contains("Gede", true) -> 150000
        mountain.name.contains("Lawu", true) -> 150000
        mountain.elevationMeters > 3500 -> 250000
        mountain.elevationMeters > 3000 -> 175000
        else -> 150000
    }
}
