package com.example.a3dpricecalc.util

object CalculationUtils {
    fun pricePerGram(pricePerKg: Double): Double = pricePerKg / 1000.0

    fun filamentCost(pricePerKg: Double, usedGrams: Double): Double {
        return pricePerGram(pricePerKg) * usedGrams
    }

    fun materialCost(pricePerUnit: Double, quantity: Int): Double {
        return pricePerUnit * quantity.toDouble()
    }

    fun electricityCost(electricityPerHour: Double, printTimeMinutes: Int): Double {
        return electricityPerHour * (printTimeMinutes / 60.0)
    }

    fun amortizationCost(amortizationPerHour: Double, printTimeMinutes: Int): Double {
        return amortizationPerHour * (printTimeMinutes / 60.0)
    }

    fun totalProjectCost(
        filamentCosts: List<Double>,
        materialCosts: List<Double>,
        electricityCost: Double,
        amortizationCost: Double
    ): Double {
        return filamentCosts.sum() + materialCosts.sum() + electricityCost + amortizationCost
    }
}
