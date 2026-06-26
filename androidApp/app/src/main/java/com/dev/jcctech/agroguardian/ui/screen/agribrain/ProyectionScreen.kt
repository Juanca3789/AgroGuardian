package com.dev.jcctech.agroguardian.ui.screen.agribrain

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dev.jcctech.agroguardian.data.db.entity.CropEntity
import com.dev.jcctech.agroguardian.data.db.entity.SoilConditionEntity
import com.dev.jcctech.agroguardian.ui.viewmodel.EnrichedRotationPlan
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ListItem
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.ui.text.font.FontWeight
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectionScreen(
    crops: List<CropEntity> = emptyList(),
    soil: SoilConditionEntity? = null,
    plans: List<EnrichedRotationPlan> = emptyList(),
    onGeneratePlan: () -> Unit = {}
) {
    val latestPlan = plans.maxByOrNull { it.generatedAt }
    var showProjection by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val datePickerState = rememberDatePickerState(
        initialDisplayMode = DisplayMode.Input
    )

    val selectedDateMillis = datePickerState.selectedDateMillis

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null)
                        Text("Calendario de cultivos", style = MaterialTheme.typography.titleMedium)
                    }
                    DatePicker(
                        title = null,
                        showModeToggle = true,
                        state = datePickerState,
                        focusRequester = null
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.6f)
                .padding(8.dp)
        ) {
            Card(modifier = Modifier.fillMaxSize()) {
                if (selectedDateMillis == null) {
                    GeneralProjectionView(
                        crops = crops,
                        soil = soil,
                        plan = latestPlan,
                        onGeneratePlan = onGeneratePlan,
                        onShowProjection = { showProjection = true }
                    )
                } else {
                    DayDetailView(
                        selectedDateMillis = selectedDateMillis,
                        crops = crops,
                        plan = latestPlan,
                        onShowProjection = { showProjection = true }
                    )
                }
            }
        }
    }

    if (showProjection) {
        ModalBottomSheet(
            onDismissRequest = { showProjection = false },
            sheetState = sheetState
        ) {
            ProjectionDetailSheet(crops = crops, plan = latestPlan)
        }
    }
}

@Composable
fun GeneralProjectionView(
    crops: List<CropEntity>,
    soil: SoilConditionEntity?,
    plan: EnrichedRotationPlan?,
    onGeneratePlan: () -> Unit,
    onShowProjection: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Resumen general", style = MaterialTheme.typography.titleMedium) }

        soil?.let { s ->
            item {
                ExpansionTile(title = "Condiciones de suelo", icon = Icons.Default.WaterDrop) {
                    Text("Tipo: ${s.type}")
                    s.ph?.let { Text("pH: $it") }
                    s.organicMatter?.let { Text("Materia orgánica: $it %") }
                    s.drainage?.let { Text("Drenaje: $it") }
                }
            }
        }

        items(crops.sortedByDescending { it.startDate }.take(3)) { crop ->
            ExpansionTile(title = crop.name, icon = Icons.Default.Spa) {
                Text("Familia: ${crop.type}")
                Text("Inicio: ${formatDate(crop.startDate)}")
                crop.endDate?.let { Text("Fin: $it") }
            }
        }

        plan?.let { p ->
            item {
                ExpansionTile(title = "Plan actual", icon = Icons.Default.Schedule) {
                    Text("Generado: ${formatDate(p.generatedAt)}")
                    Spacer(Modifier.height(8.dp))
                    p.recommendedSequence.forEachIndexed { index, c ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                            CropItem(index, c)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Razonamiento")
                    Text(p.rationale, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onShowProjection, modifier = Modifier.fillMaxWidth()) {
                        Text("Ver proyección detallada")
                    }
                }
            }
        }

        item {
            Button(onClick = onGeneratePlan, modifier = Modifier.fillMaxWidth()) {
                Text("Generar plan rotativo")
            }
        }
    }
}

@Composable
fun DayDetailView(
    selectedDateMillis: Long?,
    crops: List<CropEntity>,
    plan: EnrichedRotationPlan?,
    onShowProjection: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ListItem(
            headlineContent = { Text("Detalles del día ${formatDate(selectedDateMillis) ?: "-"}") },
            leadingContent = { Icon(Icons.Default.Info, contentDescription = null) }
        )
        HorizontalDivider()

        plan?.let { p ->
            Text("Recomendación del día", style = MaterialTheme.typography.titleMedium)

            if (selectedDateMillis != null) {
                val selectedDate = Instant.ofEpochMilli(selectedDateMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()

                val current = crops.firstOrNull { crop ->
                    val start = Instant.ofEpochMilli(crop.startDate)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                    val end = crop.endDate?.let {
                        Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                    }
                    if (end != null) {
                        !selectedDate.isBefore(start) && !selectedDate.isAfter(end)
                    } else {
                        selectedDate == start
                    }
                }

                if (current != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CultivoCard(title = "Actual", crop = current)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                        CultivoCard(title = "Destino", crop = p.recommendedSequence.firstOrNull())
                    }
                } else {
                    Text("No hay cultivo activo en esta fecha", style = MaterialTheme.typography.bodySmall)
                }
            } else {
                Text("Selecciona una fecha para ver detalles", style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(12.dp))
            Button(onClick = onShowProjection, modifier = Modifier.fillMaxWidth()) {
                Text("Ver proyección detallada")
            }
        } ?: Text("No hay plan disponible")
    }
}

@Composable
fun CultivoCard(title: String, crop: CropEntity?) {
    Column {
        Text(title, style = MaterialTheme.typography.bodyMedium)
        if (crop != null) {
            Text(crop.name, style = MaterialTheme.typography.bodyMedium)
            Text(crop.type, style = MaterialTheme.typography.bodySmall)
        } else {
            Text("Sin cultivo", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun ProjectionDetailSheet(crops: List<CropEntity>, plan: EnrichedRotationPlan?) {
    val current = crops.maxByOrNull { it.startDate }
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Conversión de cultivo", style = MaterialTheme.typography.titleMedium)
        HorizontalDivider()
        if (current != null && plan != null && plan.recommendedSequence.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CultivoCard(title = "Actual", crop = current)
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                CultivoCard(title = "Siguiente", crop = plan.recommendedSequence.first())
            }
            Spacer(Modifier.height(12.dp))
            Text("Secuencia completa", style = MaterialTheme.typography.titleMedium)
            plan.recommendedSequence.forEachIndexed { index, crop ->
                ListItem(
                    leadingContent = { Text("${index + 1}.") },
                    headlineContent = { Text(crop.name) },
                    supportingContent = { Text(crop.type, style = MaterialTheme.typography.bodySmall) }
                )
            }
            Spacer(Modifier.height(12.dp))
            Text("Razonamiento", style = MaterialTheme.typography.titleMedium)
            Text(plan.rationale, style = MaterialTheme.typography.bodySmall)
        } else {
            Text("No hay datos suficientes para mostrar la conversión", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun ExpansionTile(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(start = 56.dp, end = 16.dp, bottom = 12.dp),
                content = content
            )
        }
        HorizontalDivider()
    }
}

@Composable
fun CropItem(index: Int, crop: CropEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "${index + 1}. ${crop.name}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tipo: ${crop.type}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Inicio: ${formatDate(crop.startDate)}",
                style = MaterialTheme.typography.bodySmall
            )
            crop.endDate?.let {
                Text(
                    text = "Fin: ${formatDate(it)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}