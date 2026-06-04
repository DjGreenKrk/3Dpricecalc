package com.example.a3dpricecalc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a3dpricecalc.data.Filament
import com.example.a3dpricecalc.data.Material

@Composable
fun FilamentListScreen(filaments: List<Filament>, onEdit: (Filament) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFF101010)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { InventorySubtitle("Szpule, ceny i waga") }
        items(filaments) { filament ->
            InventoryCard(onClick = { onEdit(filament) }) {
                Text(filament.name, color = Color.White, fontWeight = FontWeight.Bold)
                Text("${formatMoney(filament.spoolPrice)} zł/szpula", color = Color(0xFF55D800), fontWeight = FontWeight.Bold)
                Text("${filament.spoolWeightGrams} g, ${formatMoney(filament.pricePerKg)} zł/kg", color = Color(0xFFB8B8B8))
            }
        }
    }
}

@Composable
fun MaterialListScreen(materials: List<Material>, onEdit: (Material) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFF101010)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { InventorySubtitle("Dodatki używane w projektach") }
        items(materials) { material ->
            InventoryCard(onClick = { onEdit(material) }) {
                Text(material.name, color = Color.White, fontWeight = FontWeight.Bold)
                Text("${formatMoney(material.pricePerUnit)} zł/szt.", color = Color(0xFF55D800), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun InventorySubtitle(subtitle: String) {
    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFB8B8B8))
}

@Composable
private fun InventoryCard(onClick: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1C))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }
}
