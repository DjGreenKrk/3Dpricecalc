package com.example.a3dpricecalc.data.room

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "filaments")
data class FilamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "spool_price") val spoolPrice: Double,
    @ColumnInfo(name = "spool_weight_grams") val spoolWeightGrams: Int
)

@Entity(tableName = "materials")
data class MaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "price_per_unit") val pricePerUnit: Double
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "print_time_minutes") val printTimeMinutes: Int,
    @ColumnInfo(name = "image_path") val imagePath: String? = null,
    @ColumnInfo(name = "printer_id") val printerId: Long = 0,
    @ColumnInfo(name = "electricity_per_hour") val electricityPerHour: Double = 0.0,
    @ColumnInfo(name = "printer_amortization_per_hour") val printerAmortizationPerHour: Double = 0.0
)

@Entity(tableName = "printers")
data class PrinterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "average_power_kw") val averagePowerKw: Double,
    @ColumnInfo(name = "electricity_price_per_kwh") val electricityPricePerKwh: Double,
    @ColumnInfo(name = "amortization_per_hour") val amortizationPerHour: Double,
    @ColumnInfo(name = "is_default") val isDefault: Boolean = false
)

@Entity(tableName = "filament_usages")
data class FilamentUsageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "project_id") val projectId: Long,
    @ColumnInfo(name = "filament_id") val filamentId: Long,
    @ColumnInfo(name = "used_grams") val usedGrams: Double,
    @ColumnInfo(name = "filament_name") val filamentName: String = "",
    @ColumnInfo(name = "price_per_kg") val pricePerKg: Double = 0.0
)

@Entity(tableName = "material_usages")
data class MaterialUsageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "project_id") val projectId: Long,
    @ColumnInfo(name = "material_id") val materialId: Long,
    val quantity: Int,
    @ColumnInfo(name = "material_name") val materialName: String = "",
    @ColumnInfo(name = "price_per_unit") val pricePerUnit: Double = 0.0
)
