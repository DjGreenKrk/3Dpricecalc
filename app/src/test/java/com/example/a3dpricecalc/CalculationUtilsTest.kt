package com.example.a3dpricecalc

import com.example.a3dpricecalc.util.CalculationUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculationUtilsTest {

    @Test
    fun pricePerGram_isCorrect() {
        val pricePerKg = 100.0
        val expected = 0.1
        val actual = CalculationUtils.pricePerGram(pricePerKg)
        assertEquals(expected, actual, 1e-9)
    }

    @Test
    fun filamentCost_calculation() {
        val pricePerKg = 80.0
        val usedGrams = 15.0
        val expected = (80.0 / 1000.0) * 15.0
        val actual = CalculationUtils.filamentCost(pricePerKg, usedGrams)
        assertEquals(expected, actual, 1e-9)
    }

    @Test
    fun materialCost_calculation() {
        val pricePerUnit = 0.15
        val quantity = 4
        val expected = 0.6
        val actual = CalculationUtils.materialCost(pricePerUnit, quantity)
        assertEquals(expected, actual, 1e-9)
    }

    @Test
    fun electricityAndAmortization_costs() {
        val electricityPerHour = 1.2
        val amortizationPerHour = 0.5
        val minutes = 90 // 1.5 hours
        val expectedElectricity = 1.2 * 1.5
        val expectedAmortization = 0.5 * 1.5
        val actualElectricity = CalculationUtils.electricityCost(electricityPerHour, minutes)
        val actualAmortization = CalculationUtils.amortizationCost(amortizationPerHour, minutes)
        assertEquals(expectedElectricity, actualElectricity, 1e-9)
        assertEquals(expectedAmortization, actualAmortization, 1e-9)
    }

    @Test
    fun totalProjectCost_aggregation() {
        val filamentCosts = listOf(1.2, 0.8)
        val materialCosts = listOf(0.6)
        val electricity = 1.8
        val amortization = 0.75
        val expected = filamentCosts.sum() + materialCosts.sum() + electricity + amortization
        val actual = CalculationUtils.totalProjectCost(filamentCosts, materialCosts, electricity, amortization)
        assertEquals(expected, actual, 1e-9)
    }
}
