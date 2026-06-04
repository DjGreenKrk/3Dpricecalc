package com.example.a3dpricecalc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.example.a3dpricecalc.data.Printer

@Composable
fun CostsScreen(printers: List<Printer>, onEdit: (Printer) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101010)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Globalne parametry kosztowe drukarek", color = Color(0xFFB8B8B8))
        }

        if (printers.isEmpty()) {
            item {
                Text("Dodaj pierwszą drukarkę przyciskiem +.", color = Color(0xFFB8B8B8))
            }
        } else {
            items(printers) { printer ->
                PrinterCard(printer = printer, onClick = { onEdit(printer) })
            }
        }
    }
}

@Composable
private fun PrinterCard(printer: Printer, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1C))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(printer.name, color = Color.White, fontWeight = FontWeight.Bold)
                if (printer.isDefault) {
                    Text("domyślna", color = Color(0xFF55D800), fontWeight = FontWeight.Bold)
                }
            }
            Text("Zużycie: ${formatMoney(printer.averagePowerKw)} kW", color = Color(0xFFB8B8B8))
            Text("Energia: ${formatMoney(printer.electricityPricePerKwh)} zł/kWh", color = Color(0xFFB8B8B8))
            Text("Koszt energii: ${formatMoney(printer.electricityCostPerHour)} zł/h", color = Color(0xFF55D800), fontWeight = FontWeight.Bold)
            Text("Amortyzacja: ${formatMoney(printer.amortizationPerHour)} zł/h", color = Color(0xFFB8B8B8))
        }
    }
}
