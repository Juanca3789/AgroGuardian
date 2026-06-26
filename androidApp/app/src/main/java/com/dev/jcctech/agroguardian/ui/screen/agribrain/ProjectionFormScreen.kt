package com.dev.jcctech.agroguardian.ui.screen.agribrain

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import com.dev.jcctech.agroguardian.ui.viewmodel.ProjectionFormState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectionForm(
    state: ProjectionFormState,
    onNameChange: (String) -> Unit,
    onTypeChange: (String) -> Unit,
    onStartDateChange: (Long) -> Unit,
    onEndDateChange: (Long?) -> Unit,
    onSoilEnabledChange: (Boolean) -> Unit,
    onSoilDateChange: (Long) -> Unit,
    onSoilTypeChange: (String) -> Unit,
    onSoilPhChange: (Double?) -> Unit,
    onSoilOrganicMatterChange: (Double?) -> Unit,
    onSoilDrainageChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val cropTypes = listOf("Cereal", "Leguminosa", "Tubérculo", "Hortaliza", "Frutal")
    val soilTypes = listOf("Arcilloso", "Arenoso", "Franco")
    val drainageOptions = listOf("Bueno", "Medio", "Malo")

    var typeExpanded by remember { mutableStateOf(false) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var soilTypeExpanded by remember { mutableStateOf(false) }
    var drainageExpanded by remember { mutableStateOf(false) }
    var showSoilDatePicker by remember { mutableStateOf(false) }

    LazyColumn (
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            OutlinedTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = { Text("Cultivo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            ExposedDropdownMenuBox(
                expanded = typeExpanded,
                onExpandedChange = { typeExpanded = it }) {
                OutlinedTextField(
                    value = state.type,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false }) {
                    cropTypes.forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = {
                            onTypeChange(option)
                            typeExpanded = false
                        })
                    }
                }
            }
        }

        item {
            FilledTonalButton(
                onClick = { showStartPicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(state.startDate?.let { "Inicio: ${formatDate(it)}" }
                    ?: "Seleccionar fecha de inicio")
            }
        }
        item {
            FilledTonalButton(
                onClick = { showEndPicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(state.endDate?.let { "Fin: ${formatDate(it)}" }
                    ?: "Seleccionar fecha de fin (opcional)")
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Agregar condiciones de suelo")
                Switch(checked = state.soil.enabled, onCheckedChange = onSoilEnabledChange)
            }
        }

        item {
            if (state.soil.enabled) {
                Column {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { showSoilDatePicker = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(state.soil.date?.let { "Fecha suelo: ${formatDate(it)}" }
                                    ?: "Seleccionar fecha de suelo")
                            }

                            ExposedDropdownMenuBox(
                                expanded = soilTypeExpanded,
                                onExpandedChange = { soilTypeExpanded = it }) {
                                OutlinedTextField(
                                    value = state.soil.type,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Tipo de suelo") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = soilTypeExpanded
                                        )
                                    },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = soilTypeExpanded,
                                    onDismissRequest = { soilTypeExpanded = false }) {
                                    soilTypes.forEach { option ->
                                        DropdownMenuItem(text = { Text(option) }, onClick = {
                                            onSoilTypeChange(option)
                                            soilTypeExpanded = false
                                        })
                                    }
                                }
                            }

                            Text("pH: ${state.soil.ph?.let { String.format("%.1f", it) } ?: "-"}")
                            Slider(
                                value = (state.soil.ph ?: 7.0).toFloat(),
                                onValueChange = { onSoilPhChange(it.toDouble()) },
                                valueRange = 0f..14f,
                                steps = 13
                            )

                            Text(
                                "Materia orgánica: ${
                                    state.soil.organicMatter?.let {
                                        String.format(
                                            "%.1f%%",
                                            it
                                        )
                                    } ?: "-"
                                }")
                            Slider(
                                value = (state.soil.organicMatter ?: 2.0).toFloat(),
                                onValueChange = { onSoilOrganicMatterChange(it.toDouble()) },
                                valueRange = 0f..20f,
                                steps = 19
                            )

                            ExposedDropdownMenuBox(
                                expanded = drainageExpanded,
                                onExpandedChange = { drainageExpanded = it }) {
                                OutlinedTextField(
                                    value = state.soil.drainage,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Drenaje") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = drainageExpanded
                                        )
                                    },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = drainageExpanded,
                                    onDismissRequest = { drainageExpanded = false }) {
                                    drainageOptions.forEach { option ->
                                        DropdownMenuItem(text = { Text(option) }, onClick = {
                                            onSoilDrainageChange(option)
                                            drainageExpanded = false
                                        })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                Text("Guardar proyección")
            }
        }
    }

    if (showStartPicker) {
        DatePickerOverlay(
            onDismissRequest = { showStartPicker = false },
            onDateSelected = {
                onStartDateChange(it)
                showStartPicker = false
            }
        )
    }
    if (showEndPicker) {
        DatePickerOverlay(
            onDismissRequest = { showEndPicker = false },
            onDateSelected = {
                onEndDateChange(it)
                showEndPicker = false
            }
        )
    }
    if (showSoilDatePicker) {
        DatePickerOverlay(
            onDismissRequest = { showSoilDatePicker = false },
            onDateSelected = {
                onSoilDateChange(it)
                showSoilDatePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerOverlay(
    onDismissRequest: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val state = rememberDatePickerState()
    DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let(onDateSelected)
            }) { Text("Aceptar") }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) { Text("Cancelar") }
        }
    ) {
        DatePicker(state = state)
    }
}

fun formatDate(millis: Long?): String? {
    if (millis == null) return null
    val dateUtc: LocalDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
    return dateUtc.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault()))
}