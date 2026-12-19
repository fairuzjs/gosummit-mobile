package com.example.gosummit.feature.calculator.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.data.repository.MathBatchEvaluation
import com.example.gosummit.data.repository.MathExecutionSource
import com.example.gosummit.feature.calculator.viewmodel.CalculatorMode
import com.example.gosummit.feature.calculator.viewmodel.CalculatorViewModel
import com.example.gosummit.feature.calculator.viewmodel.FormulaCalculatorUiState
import com.example.gosummit.feature.calculator.viewmodel.HikingFormulaPreset
import com.example.gosummit.ui.theme.AlpineEmeraldDark
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.ambientAlpineBackdrop
import com.example.gosummit.ui.theme.liquidGlass
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    onNavigateBack: () -> Unit,
    onNavigateToHikingCost: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: CalculatorViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val formulaState by viewModel.formulaState.collectAsState()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Kalkulator",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (formulaState.selectedMode == CalculatorMode.FORMULA_SERIES) {
                                "Seri rumus · Math.js API v4 + fallback lokal"
                            } else {
                                "Kalkulator digital cepat di lapangan"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = colors.textSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = colors.textPrimary
                        )
                    }
                },
                actions = {
                    Surface(
                        onClick = onNavigateToHikingCost,
                        shape = RoundedCornerShape(12.dp),
                        color = colors.emeraldBg,
                        border = BorderStroke(1.dp, colors.emeraldBorder),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = colors.emeraldText,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Biaya",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.emeraldText
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CalculatorModeSwitcher(
                selectedMode = formulaState.selectedMode,
                onSelectMode = viewModel::selectMode,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            AnimatedContent(
                targetState = formulaState.selectedMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "calculator_mode_switch",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { mode ->
                when (mode) {
                    CalculatorMode.STANDARD -> StandardCalculatorContent(viewModel = viewModel)
                    CalculatorMode.FORMULA_SERIES -> FormulaSeriesCalculatorContent(
                        state = formulaState,
                        onExpressionChanged = viewModel::onExpressionChanged,
                        onSelectPreset = { preset -> viewModel.applyPreset(preset, autoEvaluate = true) },
                        onEvaluate = viewModel::evaluateFormulaSeries,
                        onClear = viewModel::clearFormula
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorModeSwitcher(
    selectedMode: CalculatorMode,
    onSelectMode: (CalculatorMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface.copy(alpha = if (colors.isDark) 0.72f else 0.90f),
        border = BorderStroke(1.dp, colors.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CalculatorMode.entries.forEach { mode ->
                val isSelected = mode == selectedMode
                val icon = if (mode == CalculatorMode.STANDARD) Icons.Default.Calculate else Icons.Default.Functions
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectMode(mode) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) AlpineEmeraldDark else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) Color.White else colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else colors.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormulaSeriesCalculatorContent(
    state: FormulaCalculatorUiState,
    onExpressionChanged: (String) -> Unit,
    onSelectPreset: (HikingFormulaPreset) -> Unit,
    onEvaluate: () -> Unit,
    onClear: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val context = LocalContext.current
    val notifications = LocalGoSummitNotifications.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Preset Chips
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "CONTOH SERI RUMUS PENDAKIAN",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = colors.textMuted,
                letterSpacing = 0.8.sp
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.presets.forEach { preset ->
                    val isSelected = state.selectedPresetId == preset.id
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectPreset(preset) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) colors.emeraldBg else colors.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) colors.emeraldBorder else colors.border
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = preset.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) colors.emeraldText else colors.textPrimary
                            )
                            Text(
                                text = preset.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }
            }
        }

        // Multi-line Expression Input Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Serangkaian Ekspresi (1 baris = 1 langkah)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    if (state.expressionInput.isNotBlank()) {
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(enabled = !state.isEvaluating, onClick = onClear),
                            shape = CircleShape,
                            color = colors.surfaceInset
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Bersihkan",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Hapus",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = state.expressionInput,
                    onValueChange = onExpressionChanged,
                    placeholder = {
                        Text(
                            text = "Contoh:\na = 150000 * 4\nb = a + 250000\nb / 4\n3371 m to ft",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.5.sp,
                            color = colors.textMuted
                        )
                    },
                    minLines = 5,
                    maxLines = 9,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = colors.textPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AlpineEmeraldDark,
                        unfocusedBorderColor = colors.border,
                        focusedContainerColor = colors.surfaceInset,
                        unfocusedContainerColor = colors.surfaceInset,
                        cursorColor = AlpineEmeraldDark
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Mendukung variabel berantai (a = ...), fungsi ilmiah (sqrt, atan, round, log, pow), serta konversi satuan (m to ft, km to mile, kg to lb, degC to degF).",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )

                Button(
                    onClick = onEvaluate,
                    enabled = !state.isEvaluating && state.expressionInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlpineEmeraldDark,
                        contentColor = Color.White
                    )
                ) {
                    if (state.isEvaluating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Menghitung via Math.js API...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hitung Serangkaian Rumus", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Error Box
        if (state.errorMessage != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.dangerBg,
                border = BorderStroke(1.dp, colors.dangerBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = colors.dangerText,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = state.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.dangerText,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Evaluation Result Card
        state.evaluation?.let { batch ->
            FormulaEvaluationResultCard(
                batch = batch,
                onCopyFinalResult = {
                    val copied = copyFormulaResultToClipboard(context, batch.finalResult)
                    if (copied) {
                        scope.launch {
                            notifications.showSnackbar(
                                "Hasil akhir (${batch.finalResult}) disalin.",
                                status = NotificationStatus.Success
                            )
                        }
                    }
                }
            )
        }

        Text(
            text = "Didukung oleh Math.js Web Service API v4 (api.mathjs.org) · Otomatis beralih ke mesin hitung lokal saat perangkat offline.",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun FormulaEvaluationResultCard(
    batch: MathBatchEvaluation,
    onCopyFinalResult: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val isOnline = batch.source == MathExecutionSource.MATHJS_API

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, if (isOnline) colors.emeraldBorder else colors.warningBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Source Badge + Copy Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isOnline) colors.emeraldBg else colors.warningBg,
                    border = BorderStroke(1.dp, if (isOnline) colors.emeraldBorder else colors.warningBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isOnline) Icons.Default.CloudDone else Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = if (isOnline) colors.emeraldText else colors.warningText,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = batch.source.badgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isOnline) colors.emeraldText else colors.warningText,
                            fontSize = 11.sp
                        )
                    }
                }

                OutlinedButton(
                    onClick = onCopyFinalResult,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Salin hasil",
                        tint = colors.skyAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Salin",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
            }

            // Final Result Display
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceInset,
                border = BorderStroke(1.dp, colors.border)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "HASIL AKHIR",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = colors.textMuted,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = batch.finalResult,
                        style = MaterialTheme.typography.headlineSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.emeraldText
                    )
                }
            }

            if (!batch.fallbackNote.isNullOrBlank()) {
                Text(
                    text = batch.fallbackNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.warningText,
                    fontSize = 11.sp
                )
            }

            HorizontalDivider(color = colors.border)

            // Step-by-Step Breakdown
            Text(
                text = "Rincian Perhitungan (${batch.steps.size} langkah)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                batch.steps.forEach { step ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surfaceInset)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Langkah ${step.stepNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                fontSize = 10.sp
                            )
                            Text(
                                text = step.expression,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = colors.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = step.output,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

private fun copyFormulaResultToClipboard(context: Context, text: String): Boolean {
    return try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return false
        clipboard.setPrimaryClip(ClipData.newPlainText("Hasil Kalkulator GoSummit", text))
        true
    } catch (_: Throwable) {
        false
    }
}

@Composable
private fun StandardCalculatorContent(viewModel: CalculatorViewModel) {
    val engine = viewModel.standardEngine
    val colors = GoSummitThemeColors.current

    val displayFontSize = when {
        engine.display.length <= 6 -> 52.sp
        engine.display.length <= 9 -> 42.sp
        engine.display.length <= 12 -> 34.sp
        else -> 28.sp
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Full-Screen Display Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Bottom
            ) {
                if (engine.history.isNotBlank()) {
                    Text(
                        text = engine.history,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 18.sp,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                Text(
                    text = engine.formatDisplay(engine.display),
                    fontSize = displayFontSize,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    letterSpacing = (-1).sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        HorizontalDivider(
            color = colors.border,
            thickness = 1.dp
        )

        // 2. Ergonomic Keypad Grid (4 columns x 5 rows)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Row 1: AC/C, Backspace, %, ÷
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val isAllClear = engine.display == "0" && engine.history.isEmpty()
                CalcKeyButton(
                    label = if (isAllClear) "AC" else "C",
                    isAlert = !isAllClear,
                    isFunction = isAllClear,
                    modifier = Modifier.weight(1f)
                ) { engine.clearAll() }

                CalcKeyButton(
                    label = "⌫",
                    iconVector = Icons.AutoMirrored.Filled.Backspace,
                    isFunction = true,
                    modifier = Modifier.weight(1f)
                ) { engine.backspace() }

                CalcKeyButton(
                    label = "%",
                    isFunction = true,
                    modifier = Modifier.weight(1f)
                ) { engine.inputPercentage() }

                CalcKeyButton(
                    label = "÷",
                    isOp = true,
                    isActiveOp = engine.activeOp == "÷",
                    modifier = Modifier.weight(1f)
                ) { engine.inputOperator("÷") }
            }

            // Row 2: 7, 8, 9, ×
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CalcKeyButton("7", modifier = Modifier.weight(1f)) { engine.inputDigit("7") }
                CalcKeyButton("8", modifier = Modifier.weight(1f)) { engine.inputDigit("8") }
                CalcKeyButton("9", modifier = Modifier.weight(1f)) { engine.inputDigit("9") }
                CalcKeyButton(
                    label = "×",
                    isOp = true,
                    isActiveOp = engine.activeOp == "×",
                    modifier = Modifier.weight(1f)
                ) { engine.inputOperator("×") }
            }

            // Row 3: 4, 5, 6, −
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CalcKeyButton("4", modifier = Modifier.weight(1f)) { engine.inputDigit("4") }
                CalcKeyButton("5", modifier = Modifier.weight(1f)) { engine.inputDigit("5") }
                CalcKeyButton("6", modifier = Modifier.weight(1f)) { engine.inputDigit("6") }
                CalcKeyButton(
                    label = "−",
                    isOp = true,
                    isActiveOp = engine.activeOp == "−",
                    modifier = Modifier.weight(1f)
                ) { engine.inputOperator("−") }
            }

            // Row 4: 1, 2, 3, +
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CalcKeyButton("1", modifier = Modifier.weight(1f)) { engine.inputDigit("1") }
                CalcKeyButton("2", modifier = Modifier.weight(1f)) { engine.inputDigit("2") }
                CalcKeyButton("3", modifier = Modifier.weight(1f)) { engine.inputDigit("3") }
                CalcKeyButton(
                    label = "+",
                    isOp = true,
                    isActiveOp = engine.activeOp == "+",
                    modifier = Modifier.weight(1f)
                ) { engine.inputOperator("+") }
            }

            // Row 5: ±, 0, ,, =
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CalcKeyButton("±", modifier = Modifier.weight(1f)) { engine.toggleSign() }
                CalcKeyButton("0", modifier = Modifier.weight(1f)) { engine.inputDigit("0") }
                CalcKeyButton(",", modifier = Modifier.weight(1f)) { engine.inputDecimal() }
                CalcKeyButton(
                    label = "=",
                    isPrimary = true,
                    modifier = Modifier.weight(1f)
                ) { engine.calculateResult() }
            }
        }
    }
}

@Composable
private fun CalcKeyButton(
    label: String,
    modifier: Modifier = Modifier,
    iconVector: ImageVector? = null,
    isOp: Boolean = false,
    isActiveOp: Boolean = false,
    isAlert: Boolean = false,
    isFunction: Boolean = false,
    isPrimary: Boolean = false,
    onClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val bgColor = when {
        isPrimary -> AlpineEmeraldDark
        isActiveOp -> AlpineEmeraldDark
        isAlert -> colors.dangerBg
        isOp -> colors.emeraldBg
        isFunction -> colors.surfaceElevated
        else -> colors.surface
    }

    val contentColor = when {
        isPrimary || isActiveOp -> Color.White
        isAlert -> colors.dangerText
        isOp -> colors.emeraldText
        isFunction -> colors.textSecondary
        else -> colors.textPrimary
    }

    val keyShape = RoundedCornerShape(20.dp)
    val useGlassKey = !isPrimary && !isActiveOp
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(64.dp)
            .then(
                if (useGlassKey) {
                    Modifier.liquidGlass(
                        shape = keyShape,
                        tier = LiquidGlassTier.Pill,
                        tintOverride = when {
                            isAlert -> colors.dangerBg
                            isOp -> colors.emeraldBg
                            isFunction -> colors.surfaceElevated
                            else -> null
                        },
                        borderOverride = when {
                            isAlert -> colors.dangerBorder
                            isOp -> colors.emeraldBorder
                            else -> null
                        },
                        elevationOverride = 2.dp
                    )
                } else {
                    Modifier
                }
            ),
        shape = keyShape,
        color = if (useGlassKey) Color.Transparent else bgColor,
        border = if (useGlassKey) null else BorderStroke(1.dp, colors.emerald),
        shadowElevation = if (isPrimary) 4.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (iconVector != null) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text(
                    text = label,
                    fontSize = when {
                        isPrimary -> 26.sp
                        isOp -> 24.sp
                        label.length > 2 -> 15.sp
                        else -> 22.sp
                    },
                    fontWeight = if (isPrimary || isOp) FontWeight.Bold else FontWeight.SemiBold,
                    color = contentColor,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
