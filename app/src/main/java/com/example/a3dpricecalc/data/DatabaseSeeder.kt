package com.example.a3dpricecalc.data

import android.content.Context
import com.example.a3dpricecalc.data.room.AppDatabase
import com.example.a3dpricecalc.data.room.FilamentEntity
import com.example.a3dpricecalc.data.room.FilamentUsageEntity
import com.example.a3dpricecalc.data.room.MaterialEntity
import com.example.a3dpricecalc.data.room.MaterialUsageEntity
import com.example.a3dpricecalc.data.room.PrinterEntity
import com.example.a3dpricecalc.data.room.ProjectEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseSeeder {
    suspend fun seedIfNeeded(context: Context) = withContext(Dispatchers.IO) {
        val db = AppDatabase.getInstance(context)
        try {
            val existing = db.projectDao().getAll()
            if (existing.isNotEmpty()) return@withContext

            val printerId = db.printerDao().insert(
                PrinterEntity(
                    name = "Domyślna drukarka",
                    averagePowerKw = 0.12,
                    electricityPricePerKwh = 1.0,
                    amortizationPerHour = 0.5,
                    isDefault = true
                )
            )

            val filamentIdMap = mutableMapOf<Long, Long>()
            val knownFilaments = listOf(
                Filament(1, "PLA White", 80.0, 1000),
                Filament(2, "PLA Black", 75.0, 1000)
            )

            for (filament in knownFilaments) {
                val newId = db.filamentDao().insert(
                    FilamentEntity(
                        name = filament.name,
                        spoolPrice = filament.spoolPrice,
                        spoolWeightGrams = filament.spoolWeightGrams
                    )
                )
                filamentIdMap[filament.id] = newId
            }

            val materialIdMap = mutableMapOf<Long, Long>()
            val knownMaterials = listOf(
                Material(1, "Screws", 0.15),
                Material(2, "Magnets", 1.5)
            )

            for (material in knownMaterials) {
                val newId = db.materialDao().insert(
                    MaterialEntity(
                        name = material.name,
                        pricePerUnit = material.pricePerUnit
                    )
                )
                materialIdMap[material.id] = newId
            }

            for (project in InMemoryRepository().getProjects()) {
                val projectId = db.projectDao().insert(
                    ProjectEntity(
                        name = project.name,
                        printTimeMinutes = project.printTimeMinutes,
                        imagePath = project.imagePath,
                        printerId = printerId
                    )
                )

                for (usage in project.filaments) {
                    db.filamentUsageDao().insert(
                        FilamentUsageEntity(
                            projectId = projectId,
                            filamentId = filamentIdMap[usage.filamentId] ?: usage.filamentId,
                            usedGrams = usage.usedGrams
                        )
                    )
                }

                for (usage in project.materials) {
                    db.materialUsageDao().insert(
                        MaterialUsageEntity(
                            projectId = projectId,
                            materialId = materialIdMap[usage.materialId] ?: usage.materialId,
                            quantity = usage.quantity
                        )
                    )
                }
            }
        } catch (exception: Exception) {
            exception.printStackTrace()
        }
    }
}
