package com.dev.jcctech.agroguardian.ui.screen.agribrain

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Switch
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Slider
import com.dev.jcctech.agroguardian.ui.viewmodel.ParcelFormState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParcelForm(
    state: ParcelFormState,
    onPracticeChange: (String) -> Unit,
    onResultChange: (String) -> Unit,
    onDiagnosisChange: (String) -> Unit,
    onSoilEnabledChange: (Boolean) -> Unit,
    onSoilDateChange: (Long) -> Unit,
    onSoilTypeChange: (String) -> Unit,
    onSoilPhChange: (Double?) -> Unit,
    onSoilOrganicMatterChange: (Double?) -> Unit,
    onSoilDrainageChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val practices = listOf("Riego", "Fertilización", "Abono verde", "Barbecho")
    val diagnoses = listOf("Plaga", "Enfermedad", "Condición del suelo", "Otro")
    val soilTypes = listOf("Arcilloso", "Arenoso", "Franco")
    val drainageOptions = listOf("Bueno", "Medio", "Malo")

    var practiceExpanded by remember { mutableStateOf(false) }
    var diagnosisExpanded by remember { mutableStateOf(false) }
    var soilTypeExpanded by remember { mutableStateOf(false) }
    var drainageExpanded by remember { mutableStateOf(false) }
    var showSoilDatePicker by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ExposedDropdownMenuBox(expanded = practiceExpanded, onExpandedChange = { practiceExpanded = it }) {
                OutlinedTextField(
                    value = state.practice,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Práctica aplicada") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = practiceExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = practiceExpanded, onDismissRequest = { practiceExpanded = false }) {
                    practices.forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = {
                            onPracticeChange(option)
                            practiceExpanded = false
                        })
                    }
                }
            }
        }

        item {
            ExposedDropdownMenuBox(expanded = diagnosisExpanded, onExpandedChange = { diagnosisExpanded = it }) {
                OutlinedTextField(
                    value = state.diagnosis,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Diagnóstico") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = diagnosisExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = diagnosisExpanded, onDismissRequest = { diagnosisExpanded = false }) {
                    diagnoses.forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = {
                            onDiagnosisChange(option)
                            diagnosisExpanded = false
                        })
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.result,
                onValueChange = onResultChange,
                label = { Text("Resultado observado (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Agregar condiciones de suelo")
                Switch(checked = state.soil.enabled, onCheckedChange = onSoilEnabledChange)
            }
        }

        if (state.soil.enabled) {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilledTonalButton(onClick = { showSoilDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(state.soil.date?.let { "Fecha suelo: ${formatDate(it)}" } ?: "Seleccionar fecha de suelo")
                        }

                        ExposedDropdownMenuBox(expanded = soilTypeExpanded, onExpandedChange = { soilTypeExpanded = it }) {
                            OutlinedTextField(
                                value = state.soil.type,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Tipo de suelo") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = soilTypeExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = soilTypeExpanded, onDismissRequest = { soilTypeExpanded = false }) {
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

                        Text("Materia orgánica: ${state.soil.organicMatter?.let { String.format("%.1f%%", it) } ?: "-"}")
                        Slider(
                            value = (state.soil.organicMatter ?: 2.0).toFloat(),
                            onValueChange = { onSoilOrganicMatterChange(it.toDouble()) },
                            valueRange = 0f..20f,
                            steps = 19
                        )

                        ExposedDropdownMenuBox(expanded = drainageExpanded, onExpandedChange = { drainageExpanded = it }) {
                            OutlinedTextField(
                                value = state.soil.drainage,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Drenaje") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = drainageExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = drainageExpanded, onDismissRequest = { drainageExpanded = false }) {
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

        item {
            Spacer(Modifier.height(8.dp))
            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                Text("Guardar estado")
            }
        }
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