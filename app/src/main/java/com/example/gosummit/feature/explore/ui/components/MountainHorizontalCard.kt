package com.example.gosummit.feature.explore.ui.components

import java.util.Locale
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun MountainHorizontalCard(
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
        ?: "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=600"

    val formattedPrice = remember(effectivePrice) {
        Formatters.formatCurrencyId(effectivePrice)
    }

    val (diffBg, diffColor, diffText) = when (mountain.difficulty) {
        "Mudah" -> Triple(colors.emeraldBg, colors.emeraldText, "Mudah")
        "Sedang" -> Triple(colors.warningBg, colors.warningText, "Sedang")
        else -> Triple(colors.dangerBg, colors.dangerText, "Sulit")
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
                        sourceCornerRadius = 16.dp
                    )
                }
                onClick()
            },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mountain Image Thumbnail
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AlpineNavyBg)
            ) {
                AsyncImage(
                    model = heroModel,
                    contentDescription = mountain.name,
                    onSuccess = { state ->
                        sharedHeroController?.recordImageCacheKey(heroImageUrl, state.result.memoryCacheKey)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .mountainHeroSharedElement(
                            heroKey = heroTag,
                            cornerRadius = 16.dp,
                            enabled = isSharedElementEnabled
                        ),
                    contentScale = ContentScale.Crop
                )

                // Rating overlay badge
                val hasReviews = reviewCount > 0 || rating > 0.0
                Surface(
                    color = AlpineNavyBg.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (hasReviews) StatusWarningOrange else Color(0xFF94A3B8),
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = if (hasReviews) String.format(Locale.US, "%.1f", rating) else "0",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (hasReviews) Color.White else Color.White.copy(alpha = 0.85f),
                            fontSize = 9.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Mountain Details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Difficulty Badge
                    Surface(
                        color = diffBg,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = diffText,
                            style = MaterialTheme.typography.labelSmall,
                            color = diffColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            fontSize = 10.sp
                        )
                    }

                    // Starting Price
                    Text(
                        text = formattedPrice,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.skyAccent,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = mountain.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = colors.skyAccent,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = displayLocation,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Terrain,
                        contentDescription = null,
                        tint = colors.skyAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${mountain.elevationMeters} mdpl",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Action Chevron Pill
            Surface(
                shape = CircleShape,
                color = colors.surfaceElevated,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Detail",
                        tint = colors.skyAccent,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
