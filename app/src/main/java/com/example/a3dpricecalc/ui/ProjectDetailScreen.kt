package com.example.a3dpricecalc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a3dpricecalc.data.FilamentUsage
import com.example.a3dpricecalc.data.MaterialUsage
import com.example.a3dpricecalc.data.Project
import com.example.a3dpricecalc.util.CalculationUtils

@Composable
fun ProjectDetailScreen(project: Project, modifier: Modifier = Modifier, onEdit: () -> Unit = {}) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF101010)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = project.name,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = formatDuration(project.printTimeMinutes),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFB8B8B8),
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = project.printerName.ifBlank { "Brak drukarki" },
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF55D800),
                modifier = Modifier.padding(top = 4.dp)
            )
            ProjectImage(
                imagePath = project.imagePath,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Button(
                onClick = onEdit,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF55D800), contentColor = Color.Black),
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Text("Edytuj")
            }
        }

        item { CostSummaryCard(project) }
        item { SectionTitle("Wykorzystane filamenty", project.filaments.size) }

        if (project.filaments.isEmpty()) {
            item { EmptyCard("Brak filamentów") }
        } else {
            items(project.filaments) { usage ->
                FilamentUsageRow(usage)
            }
        }

        item { SectionTitle("Wykorzystane materiały", project.materials.size) }

        if (project.materials.isEmpty()) {
            item { EmptyCard("Brak materiałów") }
        } else {
            items(project.materials) { usage ->
                MaterialUsageRow(usage)
            }
        }
    }
}

@Composable
private fun CostSummaryCard(project: Project) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1C)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CostLine("Koszt druku", project.totalCost(), highlight = true)
            CostLine("Koszt filamentu", project.filamentCost())
            CostLine("Koszt materiałów", project.materialCost())
            CostLine("Koszt energii", project.electricityCost())
            CostLine("Amortyzacja", project.amortizationCost())
        }
    }
}

@Composable
private fun CostLine(label: String, value: Double, highlight: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = Color(0xFFB8B8B8), style = MaterialTheme.typography.bodyMedium)
        Text(
            text = "${formatMoney(value)} zł",
            color = if (highlight) Color(0xFF55D800) else Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SectionTitle(title: String, count: Int) {
    Row(modifier = Modifier.padding(top = 8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = count.toString(),
            color = Color.Black,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier
                .padding(start = 8.dp)
                .background(Color(0xFFB8B8B8), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun FilamentUsageRow(usage: FilamentUsage) {
    val cost = CalculationUtils.filamentCost(usage.pricePerKg, usage.usedGrams)
    DataCard {
        Text(text = usage.filamentName.ifBlank { "Filament ${usage.filamentId}" }, color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "${formatMoney(usage.usedGrams)} g", color = Color(0xFFB8B8B8))
        Text(text = "${formatMoney(cost)} zł", color = Color(0xFF55D800), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MaterialUsageRow(usage: MaterialUsage) {
    val cost = CalculationUtils.materialCost(usage.pricePerUnit, usage.quantity)
    DataCard {
        Text(text = usage.materialName.ifBlank { "Materiał ${usage.materialId}" }, color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "Ilość: ${usage.quantity}", color = Color(0xFFB8B8B8))
        Text(text = "${formatMoney(cost)} zł", color = Color(0xFF55D800), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EmptyCard(text: String) {
    DataCard {
        Text(text = text, color = Color(0xFFB8B8B8))
    }
}

@Composable
private fun DataCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1C)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), content = content)
    }
}
