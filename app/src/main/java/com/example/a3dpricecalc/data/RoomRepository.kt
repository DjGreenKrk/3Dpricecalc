package com.example.a3dpricecalc.data

import com.example.a3dpricecalc.data.room.AppDatabase
import com.example.a3dpricecalc.data.room.FilamentEntity
import com.example.a3dpricecalc.data.room.FilamentUsageEntity
import com.example.a3dpricecalc.data.room.MaterialEntity
import com.example.a3dpricecalc.data.room.MaterialUsageEntity
import com.example.a3dpricecalc.data.room.PrinterEntity
import com.example.a3dpricecalc.data.room.ProjectEntity

class RoomRepository(private val db: AppDatabase) : Repository {
    override suspend fun getProjects(): List<Project> {
        val filamentsById = db.filamentDao().getAll().associateBy { it.id }
        val materialsById = db.materialDao().getAll().associateBy { it.id }
        val printersById = db.printerDao().getAll().associateBy { it.id }
        val filamentUsagesByProjectId = db.filamentUsageDao().getAll().groupBy { it.projectId }
        val materialUsagesByProjectId = db.materialUsageDao().getAll().groupBy { it.projectId }
        val projectEntities = db.projectDao().getAll().distinctBy { it.name }
        return projectEntities.map { pe ->
            val printer = printersById[pe.printerId] ?: printersById.values.firstOrNull { it.isDefault }
            val filUsages = filamentUsagesByProjectId[pe.id].orEmpty().map { fu ->
                val filament = filamentsById[fu.filamentId]
                FilamentUsage(
                    filamentId = fu.filamentId,
                    usedGrams = fu.usedGrams,
                    filamentName = fu.filamentName.ifBlank { filament?.name.orEmpty() },
                    pricePerKg = fu.pricePerKg.takeIf { it > 0.0 }
                        ?: filament?.let { Filament(it.id, it.name, it.spoolPrice, it.spoolWeightGrams).pricePerKg }
                        ?: 0.0
                )
            }.toMutableList()

            val matUsages = materialUsagesByProjectId[pe.id].orEmpty().map { mu ->
                val material = materialsById[mu.materialId]
                MaterialUsage(
                    materialId = mu.materialId,
                    quantity = mu.quantity,
                    materialName = mu.materialName.ifBlank { material?.name.orEmpty() },
                    pricePerUnit = mu.pricePerUnit.takeIf { it > 0.0 } ?: material?.pricePerUnit ?: 0.0
                )
            }.toMutableList()

            Project(
                id = pe.id,
                name = pe.name,
                printTimeMinutes = pe.printTimeMinutes,
                imagePath = pe.imagePath,
                printerId = printer?.id ?: 0,
                printerName = printer?.name.orEmpty(),
                electricityPerHour = printer?.let { it.averagePowerKw * it.electricityPricePerKwh } ?: 0.0,
                printerAmortizationPerHour = printer?.amortizationPerHour ?: 0.0,
                filaments = filUsages,
                materials = matUsages
            )
        }
    }

    override suspend fun getProject(id: Long): Project? {
        val filamentsById = db.filamentDao().getAll().associateBy { it.id }
        val materialsById = db.materialDao().getAll().associateBy { it.id }
        val printersById = db.printerDao().getAll().associateBy { it.id }
        val pe = db.projectDao().getById(id) ?: return null
        val printer = printersById[pe.printerId] ?: printersById.values.firstOrNull { it.isDefault }
        val filUsages = db.filamentUsageDao().getForProject(pe.id).map { fu ->
            val filament = filamentsById[fu.filamentId]
            FilamentUsage(
                filamentId = fu.filamentId,
                usedGrams = fu.usedGrams,
                filamentName = fu.filamentName.ifBlank { filament?.name.orEmpty() },
                pricePerKg = fu.pricePerKg.takeIf { it > 0.0 }
                    ?: filament?.let { Filament(it.id, it.name, it.spoolPrice, it.spoolWeightGrams).pricePerKg }
                    ?: 0.0
            )
        }.toMutableList()

        val matUsages = db.materialUsageDao().getForProject(pe.id).map { mu ->
            val material = materialsById[mu.materialId]
            MaterialUsage(
                materialId = mu.materialId,
                quantity = mu.quantity,
                materialName = mu.materialName.ifBlank { material?.name.orEmpty() },
                pricePerUnit = mu.pricePerUnit.takeIf { it > 0.0 } ?: material?.pricePerUnit ?: 0.0
            )
        }.toMutableList()

        return Project(
            id = pe.id,
            name = pe.name,
            printTimeMinutes = pe.printTimeMinutes,
            imagePath = pe.imagePath,
            printerId = printer?.id ?: 0,
            printerName = printer?.name.orEmpty(),
            electricityPerHour = printer?.let { it.averagePowerKw * it.electricityPricePerKwh } ?: 0.0,
            printerAmortizationPerHour = printer?.amortizationPerHour ?: 0.0,
            filaments = filUsages,
            materials = matUsages
        )
    }

    override suspend fun getFilaments(): List<Filament> {
        return db.filamentDao().getAll()
            .distinctBy { it.name }
            .map { Filament(it.id, it.name, it.spoolPrice, it.spoolWeightGrams) }
    }

    override suspend fun getMaterials(): List<Material> {
        return db.materialDao().getAll()
            .distinctBy { it.name }
            .map { Material(it.id, it.name, it.pricePerUnit) }
    }

    override suspend fun getPrinters(): List<Printer> {
        return db.printerDao().getAll()
            .distinctBy { it.name }
            .map {
                Printer(
                    id = it.id,
                    name = it.name,
                    averagePowerKw = it.averagePowerKw,
                    electricityPricePerKwh = it.electricityPricePerKwh,
                    amortizationPerHour = it.amortizationPerHour,
                    isDefault = it.isDefault
                )
            }
    }

    override suspend fun saveProject(project: Project) {
        val projectId = db.projectDao().insert(
            ProjectEntity(
                id = project.id,
                name = project.name,
                printTimeMinutes = project.printTimeMinutes,
                imagePath = project.imagePath,
                printerId = project.printerId
            )
        )

        db.filamentUsageDao().deleteForProject(projectId)
        db.materialUsageDao().deleteForProject(projectId)

        project.filaments.forEach { usage ->
            db.filamentUsageDao().insert(
                FilamentUsageEntity(
                    projectId = projectId,
                    filamentId = usage.filamentId,
                    usedGrams = usage.usedGrams,
                    filamentName = usage.filamentName,
                    pricePerKg = usage.pricePerKg
                )
            )
        }

        project.materials.forEach { usage ->
            db.materialUsageDao().insert(
                MaterialUsageEntity(
                    projectId = projectId,
                    materialId = usage.materialId,
                    quantity = usage.quantity,
                    materialName = usage.materialName,
                    pricePerUnit = usage.pricePerUnit
                )
            )
        }
    }

    override suspend fun saveFilament(filament: Filament) {
        db.filamentDao().insert(
            FilamentEntity(
                id = filament.id,
                name = filament.name,
                spoolPrice = filament.spoolPrice,
                spoolWeightGrams = filament.spoolWeightGrams
            )
        )
    }

    override suspend fun saveMaterial(material: Material) {
        db.materialDao().insert(
            MaterialEntity(
                id = material.id,
                name = material.name,
                pricePerUnit = material.pricePerUnit
            )
        )
    }

    override suspend fun savePrinter(printer: Printer) {
        if (printer.isDefault) {
            db.printerDao().clearDefault()
        }
        val id = db.printerDao().insert(
            PrinterEntity(
                id = printer.id,
                name = printer.name,
                averagePowerKw = printer.averagePowerKw,
                electricityPricePerKwh = printer.electricityPricePerKwh,
                amortizationPerHour = printer.amortizationPerHour,
                isDefault = printer.isDefault
            )
        )
        if (printer.isDefault || db.printerDao().getAll().none { it.isDefault }) {
            db.printerDao().clearDefault()
            db.printerDao().insert(
                PrinterEntity(
                    id = id,
                    name = printer.name,
                    averagePowerKw = printer.averagePowerKw,
                    electricityPricePerKwh = printer.electricityPricePerKwh,
                    amortizationPerHour = printer.amortizationPerHour,
                    isDefault = true
                )
            )
        }
    }

    override suspend fun deleteProject(project: Project) {
        db.filamentUsageDao().deleteForProject(project.id)
        db.materialUsageDao().deleteForProject(project.id)
        db.projectDao().deleteById(project.id)
    }

    override suspend fun deleteFilament(filament: Filament) {
        db.filamentDao().deleteById(filament.id)
    }

    override suspend fun deleteMaterial(material: Material) {
        db.materialDao().deleteById(material.id)
    }

    override suspend fun deletePrinter(printer: Printer): Boolean {
        if (printer.isDefault) return false
        val defaultPrinter = db.printerDao().getAll().firstOrNull { it.isDefault } ?: return false
        db.projectDao().replacePrinter(oldPrinterId = printer.id, newPrinterId = defaultPrinter.id)
        db.printerDao().deleteById(printer.id)
        return true
    }

}
