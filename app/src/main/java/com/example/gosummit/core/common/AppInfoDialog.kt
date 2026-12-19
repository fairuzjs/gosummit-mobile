package com.example.gosummit.core.common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.gosummit.domain.model.AppApiCategory
import com.example.gosummit.domain.model.AppApiServiceInfo
import com.example.gosummit.domain.model.AppInfoContent
import com.example.gosummit.domain.model.AppMathFeatureInfo
import com.example.gosummit.domain.model.AppMathGroup
import com.example.gosummit.domain.model.AppRoleInfo
import com.example.gosummit.domain.model.DeveloperMemberInfo
import com.example.gosummit.ui.theme.AlpineBlueAccent
import com.example.gosummit.ui.theme.GoSummitColors
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import java.util.Locale

private enum class AppInfoTab(val label: String, val icon: ImageVector) {
    OVERVIEW("Ringkasan", Icons.Default.Info),
    APIS("API & Layanan", Icons.Default.Api),
    MATH("Matematis", Icons.Default.Calculate),
    DEV_INFO("Info & Dev", Icons.Default.Groups)
}

@Immutable
private data class AppInfoModalPalette(
    val container: Color,
    val card: Color,
    val inset: Color,
    val closeBg: Color,
    val border: Color,
    val divider: Color
)

private fun resolveAppInfoModalPalette(colors: GoSummitColors): AppInfoModalPalette {
    return if (colors.isDark) {
        AppInfoModalPalette(
            container = Color(0xFF0E1729),
            card = Color(0xFF152238),
            inset = Color(0xFF0B1322),
            closeBg = Color(0xFF1B2B46),
            border = Color(0xFF263858),
            divider = Color(0xFF1E2E4A)
        )
    } else {
        AppInfoModalPalette(
            container = Color(0xFFFFFFFF),
            card = Color(0xFFF3F6FC),
            inset = Color(0xFFF8FAFC),
            closeBg = Color(0xFFEEF3FA),
            border = Color(0xFFD5DFEE),
            divider = Color(0xFFE3EBF6)
        )
    }
}

/**
 * Reusable tabbed modal popup presenting GoSummit overview, integrated APIs/SDKs,
 * 12 mathematical activities/features, developer team info, tech stack, and attributions.
 */
@Composable
fun AppInfoDialog(
    onDismiss: () -> Unit,
    colors: GoSummitColors = GoSummitThemeColors.current
) {
    val palette = remember(colors.isDark) { resolveAppInfoModalPalette(colors) }
    var selectedTab by remember { mutableStateOf(AppInfoTab.OVERVIEW) }

    GoSummitDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.86f),
            shape = RoundedCornerShape(26.dp),
            color = palette.container,
            shadowElevation = if (colors.isDark) 18.dp else 12.dp,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 1. Sticky Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 14.dp, top = 16.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(13.dp),
                        color = AlpineBlueAccent,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            GoSummitBrandMark(
                                modifier = Modifier.size(21.dp),
                                onDarkSurface = true,
                                monochromeOnAccent = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = AppInfoContent.APP_NAME,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = colors.textPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.infoBg,
                                border = BorderStroke(0.75.dp, colors.infoBorder)
                            ) {
                                Text(
                                    text = AppInfoContent.VERSION_LABEL,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = colors.infoText,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = "Informasi Aplikasi, API & Fitur Matematis",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.5.sp,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(palette.closeBg)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                // 2. Scrollable 4-Tab Pill Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppInfoTab.entries.forEach { tab ->
                        val isSelected = tab == selectedTab
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) colors.primarySolid else palette.card,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) colors.primarySolid else palette.border
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedTab = tab }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else colors.textSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = tab.label,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color.White else colors.textSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = palette.divider, thickness = 1.dp)

                // 3. Scrollable Tab Body
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                    },
                    label = "app_info_tab_content",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { tab ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (tab) {
                            AppInfoTab.OVERVIEW -> OverviewTabContent(colors = colors, palette = palette)
                            AppInfoTab.APIS -> ApisTabContent(colors = colors, palette = palette)
                            AppInfoTab.MATH -> MathFeaturesTabContent(colors = colors, palette = palette)
                            AppInfoTab.DEV_INFO -> DevAndTechTabContent(colors = colors, palette = palette)
                        }
                    }
                }

                // 4. Clean Single-Button Footer
                HorizontalDivider(color = palette.divider, thickness = 1.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    GoSummitConfirmButton(onClick = onDismiss) {
                        Text("Tutup", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewTabContent(
    colors: GoSummitColors,
    palette: AppInfoModalPalette
) {
    // Identity & Description Card
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = AppInfoContent.APP_TAGLINE,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                color = colors.textPrimary
            )
            Text(
                text = AppInfoContent.OVERVIEW_DESCRIPTION,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
                color = colors.textSecondary
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = palette.inset,
                border = BorderStroke(0.75.dp, palette.border)
            ) {
                Text(
                    text = "${AppInfoContent.VERSION_LABEL}  •  ${AppInfoContent.ANDROID_COMPAT_LABEL}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMuted,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }
    }

    // Compact 3-Metric Strip
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        InfoStatTile(
            value = "${AppInfoContent.ROLES.size}",
            label = "Peran Akun",
            accent = colors.infoText,
            palette = palette,
            colors = colors,
            modifier = Modifier.weight(1f)
        )
        InfoStatTile(
            value = "${AppInfoContent.IMPORTANT_APIS.size}",
            label = "API & SDK",
            accent = colors.emeraldText,
            palette = palette,
            colors = colors,
            modifier = Modifier.weight(1f)
        )
        InfoStatTile(
            value = "${AppInfoContent.MATH_FEATURES.size}",
            label = "Fitur Hitung",
            accent = colors.warningText,
            palette = palette,
            colors = colors,
            modifier = Modifier.weight(1f)
        )
    }

    // Roles Section
    SectionHeaderLabel(
        title = "PERAN PENGGUNA TERSINKRONISASI",
        badge = "${AppInfoContent.ROLES.size} Role",
        colors = colors
    )

    AppInfoContent.ROLES.forEach { role ->
        RoleSummaryCard(role = role, colors = colors, palette = palette)
    }
}

@Composable
private fun InfoStatTile(
    value: String,
    label: String,
    accent: Color,
    palette: AppInfoModalPalette,
    colors: GoSummitColors,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = accent
            )
            Text(
                text = label,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RoleSummaryCard(
    role: AppRoleInfo,
    colors: GoSummitColors,
    palette: AppInfoModalPalette
) {
    val (icon, tint, badgeBg, badgeBorder) = when (role.code) {
        "admin" -> QuadColor(Icons.Default.AdminPanelSettings, colors.purpleText, colors.purpleBg, colors.purpleBorder)
        "basecamp_manager" -> QuadColor(Icons.Default.Terrain, colors.emeraldText, colors.emeraldBg, colors.emeraldBorder)
        else -> QuadColor(Icons.Default.Person, colors.infoText, colors.infoBg, colors.infoBorder)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = badgeBg,
                border = BorderStroke(0.75.dp, badgeBorder),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = role.title,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = colors.textPrimary
                    )
                    Text(
                        text = role.code,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = tint
                    )
                }
                Text(
                    text = role.summary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 17.5.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}

private data class QuadColor(
    val icon: ImageVector,
    val tint: Color,
    val bg: Color,
    val border: Color
)

@Composable
private fun ApisTabContent(
    colors: GoSummitColors,
    palette: AppInfoModalPalette
) {
    SectionHeaderLabel(
        title = "API EKSTERNAL, CLOUD & SDK PERANGKAT",
        badge = "${AppInfoContent.IMPORTANT_APIS.size} Integrasi",
        colors = colors
    )

    AppInfoContent.IMPORTANT_APIS.forEach { api ->
        ApiServiceCard(api = api, colors = colors, palette = palette)
    }
}

@Composable
private fun ApiServiceCard(
    api: AppApiServiceInfo,
    colors: GoSummitColors,
    palette: AppInfoModalPalette
) {
    val (badgeBg, badgeBorder, badgeText) = when (api.category) {
        AppApiCategory.REST_API -> Triple(colors.infoBg, colors.infoBorder, colors.infoText)
        AppApiCategory.CLOUD_SDK -> Triple(colors.warningBg, colors.warningBorder, colors.warningText)
        AppApiCategory.ON_DEVICE_SDK -> Triple(colors.emeraldBg, colors.emeraldBorder, colors.emeraldText)
        AppApiCategory.ANDROID_API -> Triple(colors.purpleBg, colors.purpleBorder, colors.purpleText)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = api.name,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = colors.textPrimary,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = badgeBg,
                    border = BorderStroke(0.75.dp, badgeBorder)
                ) {
                    Text(
                        text = api.category.label,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.5.sp,
                        color = badgeText,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(7.dp),
                color = palette.inset,
                border = BorderStroke(0.75.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = api.sourceOrEndpoint,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    color = colors.skyAccent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }

            Text(
                text = api.purpose,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp,
                lineHeight = 17.5.sp,
                color = colors.textSecondary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.OfflineBolt,
                    contentDescription = null,
                    tint = colors.emeraldText,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = api.offlineSupport,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMuted
                )
            }
        }
    }
}

@Composable
private fun MathFeaturesTabContent(
    colors: GoSummitColors,
    palette: AppInfoModalPalette
) {
    // Summary highlight banner
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.infoBg,
        border = BorderStroke(1.dp, colors.infoBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Calculate,
                contentDescription = null,
                tint = colors.infoText,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${AppInfoContent.MATH_FEATURES.size} Aktivitas & Fitur Matematis Aktif",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = colors.infoText
                )
                Text(
                    text = "8 pemodelan ilmiah & kalkulator utama + 4 kalkulasi operasional & analitik.",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.5.sp,
                    color = colors.textSecondary
                )
            }
        }
    }

    val grouped = remember { AppInfoContent.MATH_FEATURES.groupBy { it.group } }
    AppMathGroup.entries.forEach { group ->
        val items = grouped[group].orEmpty()
        if (items.isNotEmpty()) {
            SectionHeaderLabel(
                title = group.title.uppercase(Locale.ROOT),
                badge = group.badge,
                colors = colors
            )
            items.forEach { feature ->
                MathFeatureCard(feature = feature, colors = colors, palette = palette)
            }
        }
    }
}

@Composable
private fun MathFeatureCard(
    feature: AppMathFeatureInfo,
    colors: GoSummitColors,
    palette: AppInfoModalPalette
) {
    val isScientific = feature.group == AppMathGroup.SCIENTIFIC_AND_CALCULATOR
    val numberBg = if (isScientific) colors.emeraldBg else colors.purpleBg
    val numberBorder = if (isScientific) colors.emeraldBorder else colors.purpleBorder
    val numberText = if (isScientific) colors.emeraldText else colors.purpleText

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = numberBg,
                border = BorderStroke(0.75.dp, numberBorder),
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = String.format(Locale.US, "%02d", feature.number),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = numberText
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = feature.title,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = colors.textPrimary
                )
                Text(
                    text = feature.locationLabel,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = colors.skyAccent
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = feature.formulaSummary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 17.5.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DevAndTechTabContent(
    colors: GoSummitColors,
    palette: AppInfoModalPalette
) {
    // 1. Minimalist Developer Team Card
    SectionHeaderLabel(
        title = "TIM PENGEMBANG",
        badge = "${AppInfoContent.DEVELOPER_TEAM.size} Anggota",
        colors = colors
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val avatarStyles = listOf(
                Triple(colors.infoBg, colors.infoBorder, colors.infoText),
                Triple(colors.emeraldBg, colors.emeraldBorder, colors.emeraldText),
                Triple(colors.purpleBg, colors.purpleBorder, colors.purpleText),
                Triple(colors.warningBg, colors.warningBorder, colors.warningText)
            )

            AppInfoContent.DEVELOPER_TEAM.forEachIndexed { index, member ->
                val style = avatarStyles[index % avatarStyles.size]
                DeveloperMemberRow(
                    member = member,
                    avatarBg = style.first,
                    avatarBorder = style.second,
                    avatarText = style.third,
                    colors = colors
                )
                if (index < AppInfoContent.DEVELOPER_TEAM.lastIndex) {
                    HorizontalDivider(color = palette.divider, thickness = 0.75.dp)
                }
            }

            HorizontalDivider(color = palette.divider, thickness = 0.75.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppInfoContent.COPYRIGHT_LABEL,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMuted
                )
                Text(
                    text = "Rilis ${AppInfoContent.RELEASE_YEAR}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    color = colors.textMuted
                )
            }
        }
    }

    // 2. Tech Stack Card
    SectionHeaderLabel(
        title = "TEKNOLOGI & ARSITEKTUR",
        badge = "Android",
        colors = colors
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Code,
                    contentDescription = null,
                    tint = colors.skyAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Stack Pengembangan Utama",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = colors.textPrimary
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AppInfoContent.TECH_STACK.forEach { tech ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.inset,
                        border = BorderStroke(0.75.dp, palette.border)
                    ) {
                        Text(
                            text = tech,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }

    // 3. Data Attributions Card
    SectionHeaderLabel(
        title = "ATRIBUSI SUMBER DATA PUBLIK",
        colors = colors
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            AppInfoContent.DATA_ATTRIBUTIONS.forEachIndexed { idx, attr ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = colors.skyAccent,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(15.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = attr.provider,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = colors.textPrimary
                        )
                        Text(
                            text = attr.detail,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.5.sp,
                            lineHeight = 16.5.sp,
                            color = colors.textSecondary
                        )
                    }
                }
                if (idx < AppInfoContent.DATA_ATTRIBUTIONS.lastIndex) {
                    HorizontalDivider(color = palette.divider, thickness = 0.75.dp)
                }
            }
        }
    }

    // 4. Safety Disclaimer Card
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.warningBg,
        border = BorderStroke(1.dp, colors.warningBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = colors.warningText,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(17.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Catatan Keselamatan Pendakian",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = colors.warningText
                )
                Text(
                    text = AppInfoContent.SAFETY_DISCLAIMER,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 17.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun DeveloperMemberRow(
    member: DeveloperMemberInfo,
    avatarBg: Color,
    avatarBorder: Color,
    avatarText: Color,
    colors: GoSummitColors
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = avatarBg,
            border = BorderStroke(1.dp, avatarBorder),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = member.initials,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = avatarText
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = member.name,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = member.role,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 11.5.sp,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionHeaderLabel(
    title: String,
    colors: GoSummitColors,
    badge: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textMuted,
            letterSpacing = 1.1.sp
        )
        if (!badge.isNullOrBlank()) {
            Text(
                text = badge,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.skyAccent
            )
        }
    }
}
