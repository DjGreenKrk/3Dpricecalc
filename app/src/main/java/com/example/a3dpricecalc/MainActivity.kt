package com.example.a3dpricecalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a3dpricecalc.data.Filament
import com.example.a3dpricecalc.data.Material
import com.example.a3dpricecalc.data.Printer
import com.example.a3dpricecalc.data.Project
import com.example.a3dpricecalc.data.DatabaseSeeder
import com.example.a3dpricecalc.data.RoomRepository
import com.example.a3dpricecalc.data.room.AppDatabase
import com.example.a3dpricecalc.ui.CostsScreen
import com.example.a3dpricecalc.ui.FilamentEditDialog
import com.example.a3dpricecalc.ui.FilamentListScreen
import com.example.a3dpricecalc.ui.MaterialEditDialog
import com.example.a3dpricecalc.ui.MaterialListScreen
import com.example.a3dpricecalc.ui.PrinterEditDialog
import com.example.a3dpricecalc.ui.ProjectEditDialog
import com.example.a3dpricecalc.ui.ProjectDetailScreen
import com.example.a3dpricecalc.ui.ProjectListScreen
import com.example.a3dpricecalc.ui.ProjectsViewModel
import com.example.a3dpricecalc.ui.ProjectsViewModelFactory
import com.example.a3dpricecalc.ui.theme._3DPriceCalcTheme
import androidx.compose.material3.Text

class MainActivity : ComponentActivity() {
    private val viewModel: ProjectsViewModel by viewModels {
        ProjectsViewModelFactory(RoomRepository(AppDatabase.getInstance(this)))
    }
    
    // lazy access to DB/Repo handled by factory above

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            _3DPriceCalcTheme {
                LaunchedEffect(Unit) {
                    DatabaseSeeder.seedIfNeeded(this@MainActivity)
                    viewModel.loadAll()
                }

                var selectedProjectId by remember { mutableStateOf<Long?>(null) }
                var selectedSection by remember { mutableStateOf(AppSection.Projects) }
                var editingProject by remember { mutableStateOf<Project?>(null) }
                var addingProject by remember { mutableStateOf(false) }
                var editingFilament by remember { mutableStateOf<Filament?>(null) }
                var addingFilament by remember { mutableStateOf(false) }
                var editingMaterial by remember { mutableStateOf<Material?>(null) }
                var addingMaterial by remember { mutableStateOf(false) }
                var editingPrinter by remember { mutableStateOf<Printer?>(null) }
                var addingPrinter by remember { mutableStateOf(false) }

                BackHandler(enabled = selectedProjectId != null) {
                    selectedProjectId = null
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color(0xFF101010),
                    topBar = {
                        AppTopBar(
                            title = selectedProjectId
                                ?.let { viewModel.getProject(it)?.name }
                                ?: selectedSection.title,
                            showBack = selectedProjectId != null,
                            onBack = { selectedProjectId = null }
                        )
                    },
                    bottomBar = {
                        if (selectedProjectId == null) {
                            AppBottomBar(
                                selectedSection = selectedSection,
                                onSectionSelected = { selectedSection = it }
                            )
                        }
                    },
                    floatingActionButton = {
                        if (selectedProjectId == null) {
                            FloatingActionButton(
                                onClick = {
                                    when (selectedSection) {
                                        AppSection.Projects -> addingProject = true
                                        AppSection.Filaments -> addingFilament = true
                                        AppSection.Materials -> addingMaterial = true
                                        AppSection.Printers -> addingPrinter = true
                                    }
                                },
                                containerColor = Color(0xFF55D800),
                                contentColor = Color.Black
                            ) {
                                Text("+", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        if (selectedProjectId != null) {
                            val project = viewModel.getProject(selectedProjectId!!)
                            if (project != null) {
                                ProjectDetailScreen(
                                    project = project,
                                    onEdit = { editingProject = project }
                                )
                            }
                        } else {
                            when (selectedSection) {
                                AppSection.Projects -> ProjectListScreen(
                                    projects = viewModel.projects
                                ) { id ->
                                    selectedProjectId = id
                                }

                                AppSection.Filaments -> FilamentListScreen(viewModel.filaments) {
                                    editingFilament = it
                                }

                                AppSection.Materials -> MaterialListScreen(viewModel.materials) {
                                    editingMaterial = it
                                }

                                AppSection.Printers -> CostsScreen(
                                    printers = viewModel.printers,
                                    onEdit = { editingPrinter = it }
                                )
                            }
                        }
                    }
                }

                if (addingProject || editingProject != null) {
                    ProjectEditDialog(
                        project = editingProject,
                        filaments = viewModel.filaments,
                        materials = viewModel.materials,
                        printers = viewModel.printers,
                        defaultPrinter = viewModel.defaultPrinter(),
                        onDismiss = {
                            addingProject = false
                            editingProject = null
                        },
                        onSave = {
                            viewModel.saveProject(it)
                            selectedProjectId = null
                            addingProject = false
                            editingProject = null
                        },
                        onDelete = {
                            viewModel.deleteProject(it) {
                                selectedProjectId = null
                            }
                            addingProject = false
                            editingProject = null
                        }
                    )
                }

                if (addingFilament || editingFilament != null) {
                    FilamentEditDialog(
                        filament = editingFilament,
                        onDismiss = {
                            addingFilament = false
                            editingFilament = null
                        },
                        onSave = {
                            viewModel.saveFilament(it)
                            addingFilament = false
                            editingFilament = null
                        },
                        onDelete = {
                            viewModel.deleteFilament(it)
                            addingFilament = false
                            editingFilament = null
                        }
                    )
                }

                if (addingMaterial || editingMaterial != null) {
                    MaterialEditDialog(
                        material = editingMaterial,
                        onDismiss = {
                            addingMaterial = false
                            editingMaterial = null
                        },
                        onSave = {
                            viewModel.saveMaterial(it)
                            addingMaterial = false
                            editingMaterial = null
                        },
                        onDelete = {
                            viewModel.deleteMaterial(it)
                            addingMaterial = false
                            editingMaterial = null
                        }
                    )
                }

                if (addingPrinter || editingPrinter != null) {
                    PrinterEditDialog(
                        printer = editingPrinter,
                        makeDefaultIfFirst = viewModel.printers.isEmpty(),
                        onDismiss = {
                            addingPrinter = false
                            editingPrinter = null
                        },
                        onSave = {
                            viewModel.savePrinter(it)
                            addingPrinter = false
                            editingPrinter = null
                        },
                        onDelete = {
                            viewModel.deletePrinter(it)
                            addingPrinter = false
                            editingPrinter = null
                        }
                    )
                }
            }
        }
    }
}

private enum class AppSection(val title: String) {
    Projects("Projekty"),
    Filaments("Filamenty"),
    Materials("Materiały"),
    Printers("Drukarki")
}

@androidx.compose.runtime.Composable
private fun AppTopBar(title: String, showBack: Boolean, onBack: () -> Unit) {
    Surface(color = Color(0xFF1C1C1C), shadowElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                Text(
                    text = "<",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable(onClick = onBack)
                        .padding(end = 18.dp)
                )
            } else {
                Image(
                    painter = painterResource(id = R.mipmap.app_logo),
                    contentDescription = "Logo aplikacji",
                    modifier = Modifier
                        .size(32.dp)
                        .padding(end = 8.dp)
                )
            }
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun AppBottomBar(selectedSection: AppSection, onSectionSelected: (AppSection) -> Unit) {
    NavigationBar(containerColor = Color(0xFF1C1C1C)) {
        AppSection.entries.forEach { section ->
            NavigationBarItem(
                selected = selectedSection == section,
                onClick = { onSectionSelected(section) },
                label = { Text(section.title) },
                icon = {},
                colors = NavigationBarItemDefaults.colors(
                    selectedTextColor = Color(0xFF55D800),
                    unselectedTextColor = Color(0xFFB8B8B8),
                    indicatorColor = Color(0xFF263A18)
                )
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun PlaceholderSection(title: String, message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101010))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = androidx.compose.material3.MaterialTheme.typography.headlineSmall
        )
        Text(text = message, color = Color(0xFFB8B8B8))
    }
}
