package com.example.a3dpricecalc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a3dpricecalc.data.Project
import com.example.a3dpricecalc.util.CalculationUtils
import java.util.Locale

@Composable
fun ProjectListScreen(projects: List<Project>, modifier: Modifier = Modifier, onOpen: (Long) -> Unit) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF101010)),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Koszty druku 3D, filamenty i materiały",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFB8B8B8),
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        items(projects) { project ->
            ProjectCard(project = project, onOpen = onOpen)
        }
    }
}

@Composable
private fun ProjectCard(project: Project, onOpen: (Long) -> Unit) {
    val totalCost = project.totalCost()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen(project.id) },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1C))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (!project.imagePath.isNullOrBlank()) {
                ProjectImage(
                    imagePath = project.imagePath,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(6.dp))
                )

                Spacer(modifier = Modifier.height(14.dp))
            }

            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = formatDuration(project.printTimeMinutes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFB8B8B8)
                    )
                }
                Text(
                    text = "${formatMoney(totalCost)} zł",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF55D800),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryPill("${project.filaments.size} fil.")
                SummaryPill("${project.materials.size} mat.")
                SummaryPill("energia ${formatMoney(project.electricityCost())} zł")
            }
        }
    }
}

@Composable
private fun SummaryPill(text: String) {
    Text(
        text = text,
        color = Color(0xFFD8D8D8),
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier
            .background(Color(0xFF2A2A2A), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    )
}

internal fun Project.electricityCost(): Double =
    CalculationUtils.electricityCost(electricityPerHour, printTimeMinutes)

internal fun Project.amortizationCost(): Double =
    CalculationUtils.amortizationCost(printerAmortizationPerHour, printTimeMinutes)

internal fun Project.filamentCost(): Double =
    filaments.sumOf { CalculationUtils.filamentCost(it.pricePerKg, it.usedGrams) }

internal fun Project.materialCost(): Double =
    materials.sumOf { CalculationUtils.materialCost(it.pricePerUnit, it.quantity) }

internal fun Project.totalCost(): Double =
    filamentCost() + materialCost() + electricityCost() + amortizationCost()

internal fun formatMoney(value: Double): String =
    String.format(Locale.US, "%.2f", value)

internal fun formatDuration(minutes: Int): String {
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return if (hours > 0) "${hours}h ${remainingMinutes}m" else "$minutes min"
}
