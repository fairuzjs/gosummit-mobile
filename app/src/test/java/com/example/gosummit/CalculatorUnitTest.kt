package com.example.gosummit

import com.example.gosummit.feature.home.ui.StandardCalculatorEngine
import com.example.gosummit.feature.home.ui.calculateHikingCost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorUnitTest {

    // ==========================================
    // 1. HIKING COST CALCULATOR TESTS
    // ==========================================

    @Test
    fun hikingCostCalculator_fourPeopleMerbabu_calculatesCorrectTotals() {
        // Merbabu: 175.000 / orang
        // 4 orang, 2 hari
        // Mobil: 450.000 + Parkir/Ojek: 60.000 = 510.000
        // Makan: 50.000 * 2 hari * 4 orang = 400.000
        // Sewa Tenda: 80.000, Cooking: 0, Porter: 0 = 80.000
        val result = calculateHikingCost(
            ticketPrice = 175000.0,
            peopleCount = 4,
            daysCount = 2,
            transportBaseCost = 450000.0,
            extraTransportCost = 60000.0,
            foodCostPerDay = 50000.0,
            tentCost = 80000.0,
            cookingCost = 0.0,
            porterCost = 0.0
        )

        // Expected:
        // totalTickets = 175.000 * 4 = 700.000
        // totalTransport = 510.000
        // totalFood = 400.000
        // totalExtras = 80.000
        // grandTotal = 700.000 + 510.000 + 400.000 + 80.000 = 1.690.000
        // costPerPerson = 1.690.000 / 4 = 422.500
        assertEquals(700000.0, result.totalTickets, 0.001)
        assertEquals(510000.0, result.totalTransport, 0.001)
        assertEquals(400000.0, result.totalFood, 0.001)
        assertEquals(80000.0, result.totalExtras, 0.001)
        assertEquals(1690000.0, result.grandTotal, 0.001)
        assertEquals(422500.0, result.costPerPerson, 0.001)
    }

    @Test
    fun hikingCostCalculator_soloHiker_handlesZeroDivisionSafely() {
        val result = calculateHikingCost(
            ticketPrice = 50000.0, // Prau
            peopleCount = 1,
            daysCount = 1,
            transportBaseCost = 100000.0, // Motor
            extraTransportCost = 20000.0,
            foodCostPerDay = 40000.0,
            tentCost = 0.0,
            cookingCost = 0.0,
            porterCost = 0.0
        )

        // grandTotal = 50.000 + 120.000 + 40.000 = 210.000
        // perPerson = 210.000
        assertEquals(210000.0, result.grandTotal, 0.001)
        assertEquals(210000.0, result.costPerPerson, 0.001)
    }

    // ==========================================
    // 2. STANDARD CALCULATOR TESTS
    // ==========================================

    @Test
    fun standardCalculator_addition_computesAccurately() {
        val engine = StandardCalculatorEngine()
        engine.inputDigit("1")
        engine.inputDigit("5")
        engine.inputDigit("0")
        engine.inputOperator("+")
        engine.inputDigit("7")
        engine.inputDigit("5")
        engine.calculateResult()

        assertEquals("225", engine.display)
        assertTrue(engine.history.contains("150 + 75 ="))
    }

    @Test
    fun standardCalculator_subtractionAndMultiplication_chainsCorrectly() {
        val engine = StandardCalculatorEngine()
        engine.inputDigit("5")
        engine.inputDigit("0")
        engine.inputOperator("−")
        engine.inputDigit("2")
        engine.inputDigit("0")
        engine.calculateResult()
        assertEquals("30", engine.display)

        engine.inputOperator("×")
        engine.inputDigit("3")
        engine.calculateResult()
        assertEquals("90", engine.display)
    }

    @Test
    fun standardCalculator_divisionByZero_showsError() {
        val engine = StandardCalculatorEngine()
        engine.inputDigit("5")
        engine.inputDigit("0")
        engine.inputOperator("÷")
        engine.inputDigit("0")
        engine.calculateResult()

        assertEquals("Error", engine.display)
    }

    @Test
    fun standardCalculator_percentage_calculatesCorrectly() {
        val engine = StandardCalculatorEngine()
        engine.inputDigit("2")
        engine.inputDigit("0")
        engine.inputDigit("0")
        engine.inputPercentage()

        assertEquals("2", engine.display)
    }

    @Test
    fun standardCalculator_toggleSign_togglesCorrectly() {
        val engine = StandardCalculatorEngine()
        engine.inputDigit("4")
        engine.inputDigit("5")
        engine.toggleSign()
        assertEquals("-45", engine.display)

        engine.toggleSign()
        assertEquals("45", engine.display)
    }

    @Test
    fun standardCalculator_backspaceAndClear_worksProperly() {
        val engine = StandardCalculatorEngine()
        engine.inputDigit("1")
        engine.inputDigit("2")
        engine.inputDigit("3")
        engine.backspace()
        assertEquals("12", engine.display)

        engine.clearAll()
        assertEquals("0", engine.display)
        assertEquals("", engine.history)
    }

    @Test
    fun standardCalculator_decimalFormat_formatsIndonesianSeparators() {
        val engine = StandardCalculatorEngine()
        val formatted = engine.formatDisplay("1250000")
        assertEquals("1.250.000", formatted)

        val formattedWithDec = engine.formatDisplay("1250000.5")
        assertEquals("1.250.000,5", formattedWithDec)
    }
}

