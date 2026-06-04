package com.example.a3dpricecalc.ui

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a3dpricecalc.data.Filament
import com.example.a3dpricecalc.data.Material
import com.example.a3dpricecalc.data.Printer
import com.example.a3dpricecalc.data.Project
import com.example.a3dpricecalc.data.Repository
import kotlinx.coroutines.launch

class ProjectsViewModel(private val repository: Repository) : ViewModel() {
    private val _projects = mutableStateListOf<Project>()
    val projects: List<Project> get() = _projects
    private val _filaments = mutableStateListOf<Filament>()
    val filaments: List<Filament> get() = _filaments
    private val _materials = mutableStateListOf<Material>()
    val materials: List<Material> get() = _materials
    private val _printers = mutableStateListOf<Printer>()
    val printers: List<Printer> get() = _printers

    fun loadAll() {
        viewModelScope.launch {
            refreshAll()
        }
    }

    fun loadProjects() {
        viewModelScope.launch {
            setProjects(repository.getProjects())
        }
    }

    fun getProject(id: Long): Project? = _projects.find { it.id == id }

    fun loadFilaments() {
        viewModelScope.launch {
            setFilaments(repository.getFilaments())
        }
    }

    fun loadMaterials() {
        viewModelScope.launch {
            setMaterials(repository.getMaterials())
        }
    }

    fun saveProject(project: Project) {
        viewModelScope.launch {
            repository.saveProject(project)
            setProjects(repository.getProjects())
        }
    }

    fun deleteProject(project: Project, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteProject(project)
            setProjects(repository.getProjects())
            onDeleted()
        }
    }

    fun saveFilament(filament: Filament) {
        viewModelScope.launch {
            repository.saveFilament(filament)
            setFilaments(repository.getFilaments())
            setProjects(repository.getProjects())
        }
    }

    fun deleteFilament(filament: Filament) {
        viewModelScope.launch {
            repository.deleteFilament(filament)
            setFilaments(repository.getFilaments())
            setProjects(repository.getProjects())
        }
    }

    fun saveMaterial(material: Material) {
        viewModelScope.launch {
            repository.saveMaterial(material)
            setMaterials(repository.getMaterials())
            setProjects(repository.getProjects())
        }
    }

    fun deleteMaterial(material: Material) {
        viewModelScope.launch {
            repository.deleteMaterial(material)
            setMaterials(repository.getMaterials())
            setProjects(repository.getProjects())
        }
    }

    fun loadPrinters() {
        viewModelScope.launch {
            setPrinters(repository.getPrinters())
        }
    }

    fun savePrinter(printer: Printer) {
        viewModelScope.launch {
            repository.savePrinter(printer)
            setPrinters(repository.getPrinters())
            setProjects(repository.getProjects())
        }
    }

    fun deletePrinter(printer: Printer) {
        viewModelScope.launch {
            repository.deletePrinter(printer)
            setPrinters(repository.getPrinters())
            setProjects(repository.getProjects())
        }
    }

    fun defaultPrinter(): Printer? = _printers.firstOrNull { it.isDefault } ?: _printers.firstOrNull()

    private suspend fun refreshAll() {
        val filaments = repository.getFilaments()
        val materials = repository.getMaterials()
        val printers = repository.getPrinters()
        val projects = repository.getProjects()

        setFilaments(filaments)
        setMaterials(materials)
        setPrinters(printers)
        setProjects(projects)
    }

    private fun setProjects(projects: List<Project>) {
        _projects.clear()
        _projects.addAll(projects.distinctBy { it.name })
    }

    private fun setFilaments(filaments: List<Filament>) {
        _filaments.clear()
        _filaments.addAll(filaments.distinctBy { it.name })
    }

    private fun setMaterials(materials: List<Material>) {
        _materials.clear()
        _materials.addAll(materials.distinctBy { it.name })
    }

    private fun setPrinters(printers: List<Printer>) {
        _printers.clear()
        _printers.addAll(printers.distinctBy { it.name })
    }
}

