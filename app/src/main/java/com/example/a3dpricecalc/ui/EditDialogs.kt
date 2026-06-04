package com.example.a3dpricecalc.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.a3dpricecalc.data.Filament
import com.example.a3dpricecalc.data.FilamentUsage
import com.example.a3dpricecalc.data.Material
import com.example.a3dpricecalc.data.MaterialUsage
import com.example.a3dpricecalc.data.Printer
import com.example.a3dpricecalc.data.Project

@Composable
fun FilamentEditDialog(
    filament: Filament?,
    onDismiss: () -> Unit,
    onSave: (Filament) -> Unit,
    onDelete: ((Filament) -> Unit)? = null
) {
    var name by remember { mutableStateOf(filament?.name.orEmpty()) }
    var price by remember { mutableStateOf(filament?.spoolPrice?.toString().orEmpty()) }
    var weight by remember { mutableStateOf(filament?.spoolWeightGrams?.toString() ?: "1000") }

    EditDialogScaffold(
        title = if (filament == null) "Dodaj filament" else "Edytuj filament",
        onDismiss = onDismiss,
        onSave = {
            onSave(
                Filament(
                    id = filament?.id ?: 0,
                    name = name.ifBlank { "Nowy filament" },
                    spoolPrice = price.toDoubleOrNull() ?: 0.0,
                    spoolWeightGrams = weight.toIntOrNull() ?: 1000
                )
            )
        },
        onDelete = filament?.let { existing -> onDelete?.let { delete -> { delete(existing) } } }
    ) {
        Field(value = name, label = "Nazwa", onChange = { name = it })
        NumberField(value = price, label = "Cena szpuli [zł]", onChange = { price = it })
        NumberField(value = weight, label = "Waga szpuli [g]", onChange = { weight = it })
        Text(
            text = "Cena/kg: ${formatMoney(Filament(0, name, price.toDoubleOrNull() ?: 0.0, weight.toIntOrNull() ?: 0).pricePerKg)} zł",
            color = Color(0xFFB8B8B8)
        )
    }
}

@Composable
fun MaterialEditDialog(
    material: Material?,
    onDismiss: () -> Unit,
    onSave: (Material) -> Unit,
    onDelete: ((Material) -> Unit)? = null
) {
    var name by remember { mutableStateOf(material?.name.orEmpty()) }
    var price by remember { mutableStateOf(material?.pricePerUnit?.toString().orEmpty()) }

    EditDialogScaffold(
        title = if (material == null) "Dodaj materiał" else "Edytuj materiał",
        onDismiss = onDismiss,
        onSave = {
            onSave(
                Material(
                    id = material?.id ?: 0,
                    name = name.ifBlank { "Nowy materiał" },
                    pricePerUnit = price.toDoubleOrNull() ?: 0.0
                )
            )
        },
        onDelete = material?.let { existing -> onDelete?.let { delete -> { delete(existing) } } }
    ) {
        Field(value = name, label = "Nazwa", onChange = { name = it })
        NumberField(value = price, label = "Cena / szt. [zł]", onChange = { price = it })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectEditDialog(
    project: Project?,
    filaments: List<Filament>,
    materials: List<Material>,
    printers: List<Printer>,
    defaultPrinter: Printer?,
    onDismiss: () -> Unit,
    onSave: (Project) -> Unit,
    onDelete: ((Project) -> Unit)? = null
) {
    val context = LocalContext.current
    val initialPrinter = project?.printerId
        ?.takeIf { it != 0L }
        ?.let { id -> printers.find { it.id == id } }
        ?: defaultPrinter
        ?: printers.firstOrNull()
    val initialFilament = project?.filaments?.firstOrNull()?.filamentId
        ?.let { id -> filaments.find { it.id == id } }
        ?: filaments.firstOrNull()
    val initialMaterial = project?.materials?.firstOrNull()?.materialId
        ?.let { id -> materials.find { it.id == id } }
        ?: materials.firstOrNull()

    var name by remember { mutableStateOf(project?.name.orEmpty()) }
    var printMinutes by remember { mutableStateOf(project?.printTimeMinutes ?: 0) }
    var imagePath by remember { mutableStateOf(project?.imagePath) }
    var selectedPrinter by remember { mutableStateOf(initialPrinter) }
    var selectedFilament by remember { mutableStateOf(initialFilament) }
    var usedGrams by remember { mutableStateOf("") }
    var selectedMaterial by remember { mutableStateOf(initialMaterial) }
    var materialQuantity by remember { mutableStateOf("") }
    var filamentMenuExpanded by remember { mutableStateOf(false) }
    var materialMenuExpanded by remember { mutableStateOf(false) }
    var printerMenuExpanded by remember { mutableStateOf(false) }
    var showDurationPicker by remember { mutableStateOf(false) }
    val filamentUsages = remember {
        mutableStateListOf<FilamentUsage>().apply { addAll(project?.filaments.orEmpty()) }
    }
    val materialUsages = remember {
        mutableStateListOf<MaterialUsage>().apply { addAll(project?.materials.orEmpty()) }
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            imagePath = uri.toString()
        }
    }

    EditDialogScaffold(
        title = if (project == null) "Dodaj kalkulację" else "Edytuj kalkulację",
        onDismiss = onDismiss,
        onSave = {
            onSave(
                Project(
                    id = project?.id ?: 0,
                    name = name.ifBlank { "Nowa kalkulacja" },
                    printTimeMinutes = printMinutes,
                    imagePath = imagePath,
                    printerId = selectedPrinter?.id ?: 0,
                    printerName = selectedPrinter?.name.orEmpty(),
                    filaments = filamentUsages.filter { it.usedGrams > 0.0 }.toMutableList(),
                    materials = materialUsages.filter { it.quantity > 0 }.toMutableList()
                )
            )
        },
        onDelete = project?.let { existing -> onDelete?.let { delete -> { delete(existing) } } }
    ) {
        Field(value = name, label = "Nazwa projektu", onChange = { name = it })
        ProjectImage(
            imagePath = imagePath,
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(8.dp))
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { imagePicker.launch(arrayOf("image/*")) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A), contentColor = Color.White)
            ) {
                Text("Wybierz zdjęcie")
            }
            TextButton(onClick = { imagePath = null }) {
                Text("Usuń")
            }
        }
        OutlinedTextField(
            value = formatDuration(printMinutes),
            onValueChange = {},
            readOnly = true,
            label = { Text("Czas druku") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { showDurationPicker = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A), contentColor = Color.White)
        ) {
            Text("Wybierz czas")
        }
        ExposedDropdownMenuBox(expanded = printerMenuExpanded, onExpandedChange = { printerMenuExpanded = it }) {
            OutlinedTextField(
                value = selectedPrinter?.name ?: "Brak drukarki",
                onValueChange = {},
                readOnly = true,
                label = { Text("Drukarka") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = printerMenuExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = printerMenuExpanded, onDismissRequest = { printerMenuExpanded = false }) {
                printers.forEach {
                    DropdownMenuItem(text = { Text(if (it.isDefault) "${it.name} (domyślna)" else it.name) }, onClick = {
                        selectedPrinter = it
                        printerMenuExpanded = false
                    })
                }
            }
        }
        Text("Filamenty", color = Color.White)

        ExposedDropdownMenuBox(expanded = filamentMenuExpanded, onExpandedChange = { filamentMenuExpanded = it }) {
            OutlinedTextField(
                value = selectedFilament?.name ?: "Brak filamentu",
                onValueChange = {},
                readOnly = true,
                label = { Text("Filament") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = filamentMenuExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = filamentMenuExpanded, onDismissRequest = { filamentMenuExpanded = false }) {
                filaments.forEach {
                    DropdownMenuItem(text = { Text(it.name) }, onClick = {
                        selectedFilament = it
                        filamentMenuExpanded = false
                    })
                }
            }
        }
        NumberField(value = usedGrams, label = "Zużyty filament [g]", onChange = { usedGrams = it })
        Button(
            onClick = {
                selectedFilament?.let {
                    filamentUsages.add(
                        FilamentUsage(
                            filamentId = it.id,
                            usedGrams = usedGrams.toDoubleOrNull() ?: 0.0,
                            filamentName = it.name,
                            pricePerKg = it.pricePerKg
                        )
                    )
                    usedGrams = ""
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A), contentColor = Color.White)
        ) {
            Text("Dodaj filament")
        }
        filamentUsages.forEachIndexed { index, usage ->
            UsageLine(
                text = "${usage.filamentName.ifBlank { "Filament ${usage.filamentId}" }} - ${formatMoney(usage.usedGrams)} g",
                onRemove = { filamentUsages.removeAt(index) }
            )
        }

        Text("Materiały", color = Color.White)

        ExposedDropdownMenuBox(expanded = materialMenuExpanded, onExpandedChange = { materialMenuExpanded = it }) {
            OutlinedTextField(
                value = selectedMaterial?.name ?: "Brak materiału",
                onValueChange = {},
                readOnly = true,
                label = { Text("Materiał") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = materialMenuExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = materialMenuExpanded, onDismissRequest = { materialMenuExpanded = false }) {
                materials.forEach {
                    DropdownMenuItem(text = { Text(it.name) }, onClick = {
                        selectedMaterial = it
                        materialMenuExpanded = false
                    })
                }
            }
        }
        NumberField(value = materialQuantity, label = "Ilość materiału", onChange = { materialQuantity = it })
        Button(
            onClick = {
                selectedMaterial?.let {
                    materialUsages.add(
                        MaterialUsage(
                            materialId = it.id,
                            quantity = materialQuantity.toIntOrNull() ?: 0,
                            materialName = it.name,
                            pricePerUnit = it.pricePerUnit
                        )
                    )
                    materialQuantity = ""
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A), contentColor = Color.White)
        ) {
            Text("Dodaj materiał")
        }
        materialUsages.forEachIndexed { index, usage ->
            UsageLine(
                text = "${usage.materialName.ifBlank { "Materiał ${usage.materialId}" }} - ${usage.quantity} szt.",
                onRemove = { materialUsages.removeAt(index) }
            )
        }
    }

    if (showDurationPicker) {
        DurationPickerDialog(
            initialMinutes = printMinutes,
            onDismiss = { showDurationPicker = false },
            onConfirm = {
                printMinutes = it
                showDurationPicker = false
            }
        )
    }
}

@Composable
fun PrinterEditDialog(
    printer: Printer?,
    makeDefaultIfFirst: Boolean,
    onDismiss: () -> Unit,
    onSave: (Printer) -> Unit,
    onDelete: ((Printer) -> Unit)? = null
) {
    var name by remember { mutableStateOf(printer?.name.orEmpty()) }
    var averagePowerKw by remember { mutableStateOf(printer?.averagePowerKw?.toString() ?: "0.12") }
    var electricityPrice by remember { mutableStateOf(printer?.electricityPricePerKwh?.toString() ?: "1.0") }
    var amortization by remember { mutableStateOf(printer?.amortizationPerHour?.toString() ?: "0.5") }
    var isDefault by remember { mutableStateOf(printer?.isDefault ?: makeDefaultIfFirst) }

    EditDialogScaffold(
        title = if (printer == null) "Dodaj drukarkę" else "Edytuj drukarkę",
        onDismiss = onDismiss,
        onSave = {
            onSave(
                Printer(
                    id = printer?.id ?: 0,
                    name = name.ifBlank { "Drukarka" },
                    averagePowerKw = averagePowerKw.toDoubleOrNull() ?: 0.0,
                    electricityPricePerKwh = electricityPrice.toDoubleOrNull() ?: 0.0,
                    amortizationPerHour = amortization.toDoubleOrNull() ?: 0.0,
                    isDefault = isDefault
                )
            )
        },
        onDelete = printer?.let { existing -> onDelete?.let { delete -> { delete(existing) } } },
        deleteEnabled = printer?.isDefault != true,
        deleteHint = if (printer?.isDefault == true) "Nie można usunąć domyślnej drukarki" else null
    ) {
        Field(value = name, label = "Nazwa drukarki", onChange = { name = it })
        NumberField(value = averagePowerKw, label = "Średnie zużycie energii [kW]", onChange = { averagePowerKw = it })
        NumberField(value = electricityPrice, label = "Cena energii [zł/kWh]", onChange = { electricityPrice = it })
        NumberField(value = amortization, label = "Amortyzacja [zł/h]", onChange = { amortization = it })
        Text(
            text = "Energia/h: ${formatMoney((averagePowerKw.toDoubleOrNull() ?: 0.0) * (electricityPrice.toDoubleOrNull() ?: 0.0))} zł",
            color = Color(0xFFB8B8B8)
        )
        Row {
            Checkbox(checked = isDefault, onCheckedChange = { isDefault = it })
            Text("Ustaw jako domyślną", color = Color.White, modifier = Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
private fun DurationPickerDialog(
    initialMinutes: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var hours by remember(initialMinutes) { mutableStateOf(initialMinutes / 60) }
    var minutes by remember(initialMinutes) { mutableStateOf(initialMinutes % 60) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF2A272F),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = "Czas druku",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formatDuration(hours * 60 + minutes),
                    color = Color(0xFF55D800),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DurationNumberPicker(
                        label = "h",
                        value = hours,
                        min = 0,
                        max = 99,
                        onValueChange = { hours = it }
                    )
                    Text(":", color = Color.White, style = MaterialTheme.typography.headlineSmall)
                    DurationNumberPicker(
                        label = "min",
                        value = minutes,
                        min = 0,
                        max = 59,
                        onValueChange = { minutes = it }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Anuluj")
                    }
                    Button(
                        onClick = { onConfirm(hours * 60 + minutes) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF55D800),
                            contentColor = Color.Black
                        )
                    ) {
                        Text("Ustaw")
                    }
                }
            }
        }
    }
}

@Composable
private fun DurationNumberPicker(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    onValueChange: (Int) -> Unit
) {
    val previous = wrapPickerValue(value - 1, min, max)
    val next = wrapPickerValue(value + 1, min, max)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextButton(onClick = { onValueChange(previous) }) {
            Text(
                text = previous.toString().padStart(2, '0'),
                color = Color(0xFF8A8A8A),
                style = MaterialTheme.typography.titleMedium
            )
        }
        Surface(
            color = Color(0xFF1C1C1C),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = value.toString().padStart(2, '0'),
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp)
            )
        }
        TextButton(onClick = { onValueChange(next) }) {
            Text(
                text = next.toString().padStart(2, '0'),
                color = Color(0xFF8A8A8A),
                style = MaterialTheme.typography.titleMedium
            )
        }
        Text(label, color = Color(0xFFB8B8B8), fontWeight = FontWeight.Bold)
    }
}

private fun wrapPickerValue(value: Int, min: Int, max: Int): Int {
    val range = max - min + 1
    return ((value - min) % range + range) % range + min
}

@Composable
private fun EditDialogScaffold(
    title: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onDelete: (() -> Unit)? = null,
    deleteEnabled: Boolean = true,
    deleteHint: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .fillMaxHeight(0.92f),
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF2A272F),
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        content = content
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onDelete != null) {
                            TextButton(onClick = onDelete, enabled = deleteEnabled) {
                                Text("Usuń")
                            }
                        } else if (deleteHint != null) {
                            Text(
                                text = deleteHint,
                                color = Color(0xFFB8B8B8),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        TextButton(onClick = onDismiss) {
                            Text("Anuluj")
                        }
                        Button(
                            onClick = onSave,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF55D800),
                                contentColor = Color.Black
                            )
                        ) {
                            Text("Zapisz")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UsageLine(text: String, onRemove: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = text, color = Color(0xFFB8B8B8), modifier = Modifier.weight(1f))
        TextButton(onClick = onRemove) {
            Text("Usuń")
        }
    }
}

@Composable
private fun Field(value: String, label: String, onChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun NumberField(value: String, label: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )
}
