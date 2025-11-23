package com.dev.jcctech.agroguardian.ui.screen.agribrain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.dev.jcctech.agroguardian.data.db.entity.ParcelStateEntity
import hu.ma.charts.pie.PieChart
import hu.ma.charts.pie.data.PieChartData
import hu.ma.charts.bars.data.HorizontalBarsData
import hu.ma.charts.bars.HorizontalBarsChart
import hu.ma.charts.bars.data.StackedBarData
import hu.ma.charts.bars.data.StackedBarEntry
import hu.ma.charts.legend.data.LegendPosition
import hu.ma.charts.pie.data.PieChartEntry

@Composable
fun ParcelStateContent(
    parcelStates: List<ParcelStateEntity>,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onShare: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Resumen visual", style = MaterialTheme.typography.titleMedium)

                        var expanded by remember { mutableStateOf(false) }

                        Box {
                            IconButton(onClick = { expanded = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Opciones")
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Exportar CSV") },
                                    onClick = { expanded = false; onExportCsv() }
                                )
                                DropdownMenuItem(
                                    text = { Text("Exportar PDF") },
                                    onClick = { expanded = false; onExportPdf() }
                                )
                                DropdownMenuItem(
                                    text = { Text("Compartir") },
                                    onClick = { expanded = false; onShare() }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        val practicesCount = parcelStates.groupBy { it.practice }.mapValues { it.value.size }
                        val colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary,
                            MaterialTheme.colorScheme.tertiary,
                            MaterialTheme.colorScheme.error
                        )
                        val pieEntries = practicesCount.entries.mapIndexed { index, entry ->
                            PieChartEntry(
                                value = entry.value.toFloat(),
                                label = AnnotatedString(entry.key),
                                color = colors[index % colors.size]
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.PieChart, contentDescription = null)
                                Text("Prácticas")
                            }
                            PieChart(
                                data = PieChartData(
                                    entries = pieEntries,
                                    colors = pieEntries.map { it.color ?: MaterialTheme.colorScheme.primary },
                                    legendPosition = LegendPosition.Bottom,
                                    legendShape = CircleShape,
                                    animate = true
                                ),
                                modifier = Modifier.fillMaxSize(),
                                chartSize = 120.dp,
                                sliceWidth = 24.dp,
                                legendOffset = 8.dp,
                                chartShapeSize = 12.dp,
                                sliceSpacing = 2.dp,
                                useMinimumSliceAngle = false,
                                legend = null
                            )
                        }

                        val diagnosisCount = parcelStates.filter { it.diagnosis != null }
                            .groupBy { it.diagnosis ?: "" }
                            .mapValues { it.value.size }
                        val barData = diagnosisCount.map {
                            StackedBarData(
                                title = AnnotatedString(it.key),
                                entries = listOf(
                                    StackedBarEntry(
                                        text = AnnotatedString(it.key),
                                        value = it.value.toFloat(),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                )
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.BarChart, contentDescription = null)
                                Text("Diagnósticos")
                            }
                            HorizontalBarsChart(
                                data = HorizontalBarsData(
                                    bars = barData,
                                    colors = barData.map { it.entries.first().color ?: MaterialTheme.colorScheme.secondary },
                                    customLegendEntries = emptyList(),
                                    isPopupEnabled = false
                                ),
                                modifier = Modifier.fillMaxSize(),
                                divider = { HorizontalDivider() },
                                legend = null,
                                legendOffset = 8.dp,
                                dropdownModifier = Modifier,
                                dropdownContent = {},
                                textContent = { text -> Text(text) },
                                valueContent = { value -> Text(value) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Card {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.MedicalServices, contentDescription = null)
                        Text("Diagnósticos previos", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    parcelStates.filter { it.diagnosis != null }.forEach { state ->
                        Text("• ${state.diagnosis} (${formatDate(state.timestamp)})")
                        state.result?.let { Text("Resultado: $it", style = MaterialTheme.typography.bodySmall) }
                        HorizontalDivider()
                    }
                }
            }
        }

        item {
            Card {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Spa, contentDescription = null)
                        Text("Prácticas aplicadas", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    parcelStates.forEach { state ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.WaterDrop, contentDescription = null)
                            Column {
                                Text(state.practice)
                                state.result?.let { Text("Resultado: $it", style = MaterialTheme.typography.bodySmall) }
                                Text("Fecha: ${formatDate(state.timestamp)}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}