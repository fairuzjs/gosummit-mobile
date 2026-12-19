package com.example.gosummit

import com.example.gosummit.data.remote.MathJsJson
import com.example.gosummit.data.remote.MathJsRemoteService
import com.example.gosummit.data.remote.MathJsSyntaxException
import com.example.gosummit.data.repository.MathCalculationRepository
import com.example.gosummit.data.repository.MathExecutionSource
import com.example.gosummit.domain.math.LocalMathExpressionEvaluator
import com.example.gosummit.feature.calculator.viewmodel.CalculatorMode
import com.example.gosummit.feature.calculator.viewmodel.CalculatorViewModel
import com.example.gosummit.feature.calculator.viewmodel.GOSUMMIT_FORMULA_PRESETS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class MathJsCalculationTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun mathJsJson_buildsValidPayload_andParsesSuccessAndErrorResponses() {
        val payload = MathJsJson.buildBatchPayload(listOf("a = 5", "a * 2"), precision = 6)
        assertTrue(payload.contains("\"expr\""))
        assertTrue(payload.contains("\"precision\":6"))

        val parsedOk = MathJsJson.parseBatchResponse("""{"result":["5","10"],"error":null}""")
        assertTrue(parsedOk.isSuccess)
        assertEquals(listOf("5", "10"), parsedOk.getOrThrow())

        val parsedErr = MathJsJson.parseBatchResponse("""{"result":null,"error":"Undefined symbol foo"}""")
        assertTrue(parsedErr.isFailure)
        assertTrue(parsedErr.exceptionOrNull()?.message?.contains("Undefined symbol foo") == true)
    }

    @Test
    fun localEvaluator_evaluatesSequentialVariablesFunctionsAndAllPresets() {
        val budgetPreset = GOSUMMIT_FORMULA_PRESETS.first { it.id == "team_budget" }
        val budgetRes = LocalMathExpressionEvaluator.evaluateBatch(budgetPreset.expressions.lines())
        assertTrue(budgetRes.isSuccess)
        assertEquals(listOf("600000", "510000", "400000", "1510000", "377500"), budgetRes.getOrThrow())

        val tempPreset = GOSUMMIT_FORMULA_PRESETS.first { it.id == "summit_temp" }
        val tempRes = LocalMathExpressionEvaluator.evaluateBatch(tempPreset.expressions.lines())
        assertTrue(tempRes.isSuccess)
        assertEquals("9.2", tempRes.getOrThrow().last())

        val unitPreset = GOSUMMIT_FORMULA_PRESETS.first { it.id == "unit_conversion" }
        val unitRes = LocalMathExpressionEvaluator.evaluateBatch(unitPreset.expressions.lines(), precision = 5)
        assertTrue(unitRes.isSuccess)
        val unitOutputs = unitRes.getOrThrow()
        assertTrue(unitOutputs[0].endsWith("ft"))
        assertTrue(unitOutputs[1].endsWith("mile"))
        assertTrue(unitOutputs[2].endsWith("lb"))
        assertEquals("46.4 degF", unitOutputs[3])

        val slopePreset = GOSUMMIT_FORMULA_PRESETS.first { it.id == "trail_slope" }
        val slopeRes = LocalMathExpressionEvaluator.evaluateBatch(slopePreset.expressions.lines())
        assertTrue(slopeRes.isSuccess)
        assertEquals("13.5", slopeRes.getOrThrow().last())
    }

    @Test
    fun localEvaluator_rejectsDivisionByZeroAndUnknownVariable() {
        val divZero = LocalMathExpressionEvaluator.evaluateBatch(listOf("10 / 0"))
        assertTrue(divZero.isFailure)

        val unknownVar = LocalMathExpressionEvaluator.evaluateBatch(listOf("x + 5"))
        assertTrue(unknownVar.isFailure)
    }

    @Test
    fun repository_usesMathJsApiWhenOnline_andFallsBackLocallyOnNetworkFailure() = runTest {
        val onlineService = object : MathJsRemoteService {
            override suspend fun evaluateBatch(expressions: List<String>, precision: Int): Result<List<String>> {
                return Result.success(listOf("10", "25"))
            }
        }
        val onlineRepo = MathCalculationRepository(remoteService = onlineService)
        val onlineRes = onlineRepo.evaluateExpressions("a = 10\na + 15")
        assertTrue(onlineRes.isSuccess)
        val onlineBatch = onlineRes.getOrThrow()
        assertEquals(MathExecutionSource.MATHJS_API, onlineBatch.source)
        assertEquals("25", onlineBatch.finalResult)
        assertNull(onlineBatch.fallbackNote)

        val failingNetworkService = object : MathJsRemoteService {
            override suspend fun evaluateBatch(expressions: List<String>, precision: Int): Result<List<String>> {
                return Result.failure(IOException("Unable to resolve host api.mathjs.org"))
            }
        }
        val fallbackRepo = MathCalculationRepository(remoteService = failingNetworkService)
        val fallbackRes = fallbackRepo.evaluateExpressions("a = 10\na + 15")
        assertTrue(fallbackRes.isSuccess)
        val fallbackBatch = fallbackRes.getOrThrow()
        assertEquals(MathExecutionSource.LOCAL_FALLBACK, fallbackBatch.source)
        assertEquals("25", fallbackBatch.finalResult)
        assertNotNull(fallbackBatch.fallbackNote)
    }

    @Test
    fun repository_surfacesMathJsSyntaxErrorWithoutSilentlySwallowing() = runTest {
        val syntaxErrorService = object : MathJsRemoteService {
            override suspend fun evaluateBatch(expressions: List<String>, precision: Int): Result<List<String>> {
                return Result.failure(MathJsSyntaxException("Unexpected end of expression"))
            }
        }
        val repo = MathCalculationRepository(remoteService = syntaxErrorService)
        val res = repo.evaluateExpressions("2 +")
        assertTrue(res.isFailure)
        assertTrue(res.exceptionOrNull()?.message?.contains("Unexpected end of expression") == true)
    }

    @Test
    fun calculatorViewModel_formulaModeEvaluatesWithAutomaticFallback() = runTest {
        val offlineFailingRemote = object : MathJsRemoteService {
            override suspend fun evaluateBatch(expressions: List<String>, precision: Int): Result<List<String>> {
                return Result.failure(IOException("Offline"))
            }
        }
        val vm = CalculatorViewModel(
            mathRepository = MathCalculationRepository(remoteService = offlineFailingRemote)
        )
        vm.selectMode(CalculatorMode.FORMULA_SERIES)
        vm.onExpressionChanged("harga = 175000\njumlah = 3\nharga * jumlah")
        vm.evaluateFormulaSeries()

        val state = vm.formulaState.value
        assertEquals(CalculatorMode.FORMULA_SERIES, state.selectedMode)
        assertNull(state.errorMessage)
        assertNotNull(state.evaluation)
        assertEquals(MathExecutionSource.LOCAL_FALLBACK, state.evaluation?.source)
        assertEquals("525000", state.evaluation?.finalResult)
        assertEquals(3, state.evaluation?.steps?.size)
    }
}
