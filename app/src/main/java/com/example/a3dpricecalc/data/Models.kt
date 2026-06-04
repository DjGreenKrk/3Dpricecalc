package com.example.a3dpricecalc.data

data class Filament(
    val id: Long,
    val name: String,
    val spoolPrice: Double,
    val spoolWeightGrams: Int
) {
    val pricePerKg: Double
        get() = if (spoolWeightGrams > 0) spoolPrice / (spoolWeightGrams / 1000.0) else 0.0
}

data class Material(
    val id: Long,
    val name: String,
    val pricePerUnit: Double
)

data class FilamentUsage(
    val filamentId: Long,
    val usedGrams: Double,
    val filamentName: String = "",
    val pricePerKg: Double = 0.0
)

data class MaterialUsage(
    val materialId: Long,
    val quantity: Int,
    val materialName: String = "",
    val pricePerUnit: Double = 0.0
)

data class Project(
    val id: Long,
    var name: String,
    var printTimeMinutes: Int,
    var imagePath: String? = null,
    var printerId: Long = 0,
    var printerName: String = "",
    var electricityPerHour: Double = 0.0,
    var printerAmortizationPerHour: Double = 0.0,
    val filaments: MutableList<FilamentUsage> = mutableListOf(),
    val materials: MutableList<MaterialUsage> = mutableListOf()
)

data class Printer(
    val id: Long,
    val name: String,
    val averagePowerKw: Double,
    val electricityPricePerKwh: Double,
    val amortizationPerHour: Double,
    val isDefault: Boolean = false
) {
    val electricityCostPerHour: Double
        get() = averagePowerKw * electricityPricePerKwh
}
