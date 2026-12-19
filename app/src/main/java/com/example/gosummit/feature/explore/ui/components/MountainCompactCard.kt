package com.example.gosummit.feature.explore.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.gosummit.ui.theme.AlpineEmerald
import com.example.gosummit.ui.theme.AlpineNavyBg
import com.example.gosummit.ui.theme.AlpineSkyAccent
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import com.example.gosummit.ui.theme.liquidGlass

@Composable
fun MountainCompactCard(
    mountain: Mountain,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    price: Double? = null,
    remainingQuota: Int? = null,
    heroTag: String? = null,
    isSharedElementEnabled: Boolean = true
) {
    val colors = GoSummitThemeColors.current
    val effectivePrice = price ?: getMountainPrice(mountain).toDouble()
    val sharedHeroController = LocalSharedHeroController.current
    val interactionSource = remember { MutableInteractionSource() }
    val heroImageUrl = mountain.images.firstOrNull()
        ?: "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=800"

    val formattedElevation = remember(mountain.elevationMeters) {
        "${Formatters.formatIntegerId(mountain.elevationMeters)} mdpl"
    }

    val formattedPrice = remember(effectivePrice) {
        Formatters.formatCompactRupiah(effectivePrice)
    }

    val difficultyLabel = mountain.difficulty.ifBlank { "Sedang" }
    val (diffBg, diffTextColor) = when {
        difficultyLabel.equals("Mudah", ignoreCase = true) -> Color(0xFF059669) to Color.White
        difficultyLabel.equals("Sedang", ignoreCase = true) -> Color(0xFF0284C7) to Color.White
        difficultyLabel.contains("Tinggi", ignoreCase = true) ||
            difficultyLabel.equals("Sulit", ignoreCase = true) -> Color(0xFFF59E0B) to Color(0xFF080E1E)
        else -> Color(0xFFDC2626) to Color.White
    }

    val isMountainActive = mountain.status.equals("active", ignoreCase = true)
    val (quotaDotColor, quotaTextColor, quotaLabel) = when {
        !isMountainActive -> Triple(Color(0xFFEF4444), Color(0xFFFCA5A5), "Jalur Tutup")
        remainingQuota != null && remainingQuota > 10 -> Triple(AlpineEmerald, Color(0xFF34D399), "Sisa $remainingQuota kuota")
        remainingQuota != null && remainingQuota in 1..10 -> Triple(Color(0xFFF59E0B), Color(0xFFFBBF24), "Sisa $remainingQuota kuota")
        remainingQuota != null && remainingQuota <= 0 -> Triple(Color(0xFFEF4444), Color(0xFFFCA5A5), "Kuota Penuh")
        else -> Triple(AlpineEmerald, Color(0xFF34D399), "Kuota Tersedia")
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
            .width(236.dp)
            .height(262.dp)
            .pressScale(
                interactionSource = interactionSource,
                enabled = heroTag.isNullOrBlank() || !isSharedElementEnabled
            )
            .liquidGlass(
                shape = RoundedCornerShape(20.dp),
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
                        sourceCornerRadius = 20.dp
                    )
                }
                onClick()
            },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full-bleed Mountain Photo (uninterrupted behind name & location)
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
                        cornerRadius = 20.dp,
                        enabled = isSharedElementEnabled
                    ),
                contentScale = ContentScale.Crop
            )

            val scrimBrush = remember {
                Brush.verticalGradient(
                    0.0f to Color.Black.copy(alpha = 0.12f),
                    0.42f to Color.Transparent,
                    0.64f to Color.Black.copy(alpha = 0.36f),
                    0.84f to Color(0xFF080E1E).copy(alpha = 0.68f),
                    1.0f to Color(0xFF080E1E).copy(alpha = 0.84f)
                )
            }

            // Smooth transparent dark scrim for readable overlaid text without cutting the photo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimBrush)
            )

            // Foreground Content Overlay
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Clean Elevation (without mountain icon) & Difficulty Badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = AlpineNavyBg.copy(alpha = 0.68f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                    ) {
                        Text(
                            text = formattedElevation,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 10.5.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.5.dp)
                        )
                    }

                    Surface(
                        color = diffBg.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = difficultyLabel,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = diffTextColor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.5.dp),
                            fontSize = 10.5.sp
                        )
                    }
                }

                // Bottom Section: Transparent Name & Location over Photo + Subtle Quota & Price Strip
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = mountain.name,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = AlpineSkyAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = mountain.location.ifBlank { mountain.province },
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                color = Color(0xFFE2E8F0),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Remaining Quota Status
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.5.dp)
                                    .clip(CircleShape)
                                    .background(quotaDotColor)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = quotaLabel,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = quotaTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Ticket Price (always over dark gradient scrim at card bottom)
                        Text(
                            text = formattedPrice,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
