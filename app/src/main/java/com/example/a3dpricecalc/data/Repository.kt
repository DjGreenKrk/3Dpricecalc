package com.example.a3dpricecalc.data

interface Repository {
    suspend fun getProjects(): List<Project>
    suspend fun getProject(id: Long): Project?
    suspend fun getFilaments(): List<Filament>
    suspend fun getMaterials(): List<Material>
    suspend fun getPrinters(): List<Printer>
    suspend fun saveProject(project: Project)
    suspend fun saveFilament(filament: Filament)
    suspend fun saveMaterial(material: Material)
    suspend fun savePrinter(printer: Printer)
    suspend fun deleteProject(project: Project)
    suspend fun deleteFilament(filament: Filament)
    suspend fun deleteMaterial(material: Material)
    suspend fun deletePrinter(printer: Printer): Boolean
}

/** Simple in-memory repository with sample data for initial implementation */
class InMemoryRepository : Repository {
    private val filaments = listOf(
        Filament(1, "PLA White", 80.0, 1000),
        Filament(2, "PLA Black", 75.0, 1000)
    )

    private val materials = listOf(
        Material(1, "Screws", 0.15),
        Material(2, "Magnets", 1.5)
    )

    private val printers = listOf(
        Printer(1, "Domyślna drukarka", 0.12, 1.0, 0.5, true)
    )

    private val projects = mutableListOf<Project>().apply {
        add(
            Project(
                id = 1,
                name = "Calibration Cube",
                printTimeMinutes = 60,
                printerId = 1,
                printerName = "Domyślna drukarka",
                filaments = mutableListOf(FilamentUsage(1, 15.0, "PLA White", 80.0)),
                materials = mutableListOf(MaterialUsage(1, 4, "Screws", 0.15))
            )
        )

        add(
            Project(
                id = 2,
                name = "Phone Stand",
                printTimeMinutes = 180,
                printerId = 1,
                printerName = "Domyślna drukarka",
                filaments = mutableListOf(FilamentUsage(2, 60.0, "PLA Black", 75.0)),
                materials = mutableListOf(MaterialUsage(2, 2, "Magnets", 1.5))
            )
        )
    }

    override suspend fun getProjects(): List<Project> = projects.toList()

    override suspend fun getProject(id: Long): Project? = projects.find { it.id == id }

    override suspend fun getFilaments(): List<Filament> = filaments

    override suspend fun getMaterials(): List<Material> = materials

    override suspend fun getPrinters(): List<Printer> = printers

    override suspend fun saveProject(project: Project) {
        val index = projects.indexOfFirst { it.id == project.id }
        if (index >= 0) projects[index] = project else projects.add(project.copy(id = projects.size + 1L))
    }

    override suspend fun saveFilament(filament: Filament) = Unit

    override suspend fun saveMaterial(material: Material) = Unit

    override suspend fun savePrinter(printer: Printer) = Unit

    override suspend fun deleteProject(project: Project) {
        projects.removeAll { it.id == project.id }
    }

    override suspend fun deleteFilament(filament: Filament) = Unit

    override suspend fun deleteMaterial(material: Material) = Unit

    override suspend fun deletePrinter(printer: Printer): Boolean = !printer.isDefault
}
