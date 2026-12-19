package com.example.gosummit.feature.calculator.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.data.repository.MathBatchEvaluation
import com.example.gosummit.data.repository.MathCalculationRepository
import com.example.gosummit.feature.home.ui.StandardCalculatorEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CalculatorMode(val label: String) {
    STANDARD("Standar"),
    FORMULA_SERIES("Formula & Seri")
}

@Immutable
data class HikingFormulaPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val expressions: String
)

val GOSUMMIT_FORMULA_PRESETS: List<HikingFormulaPreset> = listOf(
    HikingFormulaPreset(
        id = "team_budget",
        title = "Patungan Tim",
        subtitle = "Hitung total & iuran per pendaki",
        expressions = """
            tiket = 150000 * 4
            transport = 450000 + 60000
            logistik = 50000 * 2 * 4
            total = tiket + transport + logistik
            per_orang = total / 4
        """.trimIndent()
    ),
    HikingFormulaPreset(
        id = "summit_temp",
        title = "Suhu Puncak",
        subtitle = "Lapse rate 0,65°C per 100 m",
        expressions = """
            suhu_bc = 22
            selisih_100m = (3371 - 1400) / 100
            suhu_puncak = suhu_bc - (selisih_100m * 0.65)
            round(suhu_puncak, 1)
        """.trimIndent()
    ),
    HikingFormulaPreset(
        id = "unit_conversion",
        title = "Konversi Satuan",
        subtitle = "Elevasi, jarak, beban & suhu",
        expressions = """
            3726 m to ft
            14.2 km to mile
            12 kg to lb
            8 degC to degF
        """.trimIndent()
    ),
    HikingFormulaPreset(
        id = "trail_slope",
        title = "Kemiringan Jalur",
        subtitle = "Persen & sudut tanjakan",
        expressions = """
            jarak_m = 5600
            elevasi_m = 1345
            gradien = elevasi_m / jarak_m
            persen_tanjakan = round(gradien * 100, 1)
            derajat = round(atan(gradien) * 180 / pi, 1)
        """.trimIndent()
    )
)

@Immutable
data class FormulaCalculatorUiState(
    val selectedMode: CalculatorMode = CalculatorMode.STANDARD,
    val presets: List<HikingFormulaPreset> = GOSUMMIT_FORMULA_PRESETS,
    val selectedPresetId: String? = GOSUMMIT_FORMULA_PRESETS.first().id,
    val expressionInput: String = GOSUMMIT_FORMULA_PRESETS.first().expressions,
    val isEvaluating: Boolean = false,
    val evaluation: MathBatchEvaluation? = null,
    val errorMessage: String? = null
)

/**
 * ViewModel for the GoSummit Calculator screen:
 * - Standard Mode: instant offline digital keypad ([standardEngine])
 * - Formula & Series Mode: sequential multi-line calculation via Math.js API v4
 *   with automatic local fallback when offline or unreachable.
 */
class CalculatorViewModel(
    private val mathRepository: MathCalculationRepository = MathCalculationRepository()
) : ViewModel() {

    val standardEngine = StandardCalculatorEngine()

    private val _formulaState = MutableStateFlow(FormulaCalculatorUiState())
    val formulaState: StateFlow<FormulaCalculatorUiState> = _formulaState.asStateFlow()

    private var evaluateJob: Job? = null

    fun selectMode(mode: CalculatorMode) {
        _formulaState.update { it.copy(selectedMode = mode, errorMessage = null) }
    }

    fun onExpressionChanged(value: String) {
        _formulaState.update {
            it.copy(
                expressionInput = value,
                selectedPresetId = null,
                errorMessage = null
            )
        }
    }

    fun applyPreset(preset: HikingFormulaPreset, autoEvaluate: Boolean = false) {
        _formulaState.update {
            it.copy(
                selectedPresetId = preset.id,
                expressionInput = preset.expressions,
                evaluation = null,
                errorMessage = null
            )
        }
        if (autoEvaluate) {
            evaluateFormulaSeries()
        }
    }

    fun clearFormula() {
        evaluateJob?.cancel()
        _formulaState.update {
            it.copy(
                expressionInput = "",
                selectedPresetId = null,
                isEvaluating = false,
                evaluation = null,
                errorMessage = null
            )
        }
    }

    fun evaluateFormulaSeries() {
        val rawInput = _formulaState.value.expressionInput
        if (rawInput.isBlank()) {
            _formulaState.update {
                it.copy(errorMessage = "Masukkan minimal satu baris rumus atau ekspresi matematika.")
            }
            return
        }

        evaluateJob?.cancel()
        evaluateJob = viewModelScope.launch {
            _formulaState.update { it.copy(isEvaluating = true, errorMessage = null) }
            val result = mathRepository.evaluateExpressions(rawInput)
            result.fold(
                onSuccess = { batch ->
                    _formulaState.update {
                        it.copy(
                            isEvaluating = false,
                            evaluation = batch,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { err ->
                    _formulaState.update {
                        it.copy(
                            isEvaluating = false,
                            errorMessage = err.message ?: "Gagal menghitung serangkaian ekspresi."
                        )
                    }
                }
            )
        }
    }
}
