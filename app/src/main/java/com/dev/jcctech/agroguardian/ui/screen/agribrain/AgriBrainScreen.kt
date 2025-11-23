package com.dev.jcctech.agroguardian.ui.screen.agribrain

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dev.jcctech.agroguardian.data.inyection.AppProviders
import com.dev.jcctech.agroguardian.ui.viewmodel.AgriBrainViewModel
import com.dev.jcctech.agroguardian.ui.viewmodel.factory.AgriBrainFactory

enum class AgriBrainScreens {
    PROYECTION,
    ACTUALITY,
    PARCEL_FORM,
    CROP_FORM
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgriBrainScreen() {
    val repository = AppProviders.LocalAgriBrainRepository.current
    val navController = rememberNavController()
    var fabExpanded by remember { mutableStateOf(false) }
    val viewModel: AgriBrainViewModel = viewModel(
        factory = AgriBrainFactory(repository)
    )
    val uiState by viewModel.uiState.collectAsState()
    val projectionFormState by viewModel.projectionForm.collectAsState()
    val parcelFormState by viewModel.parcelForm.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute == AgriBrainScreens.PROYECTION.name,
                    onClick = { navController.navigate(AgriBrainScreens.PROYECTION.name) },
                    label = { Text("Proyección") },
                    icon = { Icon(Icons.Default.Spa, contentDescription = null) }
                )
                NavigationBarItem(
                    selected = currentRoute == AgriBrainScreens.ACTUALITY.name,
                    onClick = { navController.navigate(AgriBrainScreens.ACTUALITY.name) },
                    label = { Text("Parcela") },
                    icon = { Icon(Icons.Default.Edit, contentDescription = null) }
                )
            }
            NavigationBar {
                NavigationBarItem(
                    selected = navController.currentDestination?.route == AgriBrainScreens.PROYECTION.name,
                    onClick = { navController.navigate(AgriBrainScreens.PROYECTION.name) },
                    label = { Text("Proyección") },
                    icon = { Icon(Icons.Default.Spa, contentDescription = null) }
                )
                NavigationBarItem(
                    selected = navController.currentDestination?.route == AgriBrainScreens.ACTUALITY.name,
                    onClick = { navController.navigate(AgriBrainScreens.ACTUALITY.name) },
                    label = { Text("Parcela") },
                    icon = { Icon(Icons.Default.Edit, contentDescription = null) }
                )
            }
        },
        floatingActionButton = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.End
            ) {
                AnimatedVisibility(fabExpanded) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExtendedFloatingActionButton(
                            text = { Text("Registrar cultivo") },
                            icon = { Icon(Icons.Default.Spa, contentDescription = null) },
                            onClick = {
                                fabExpanded = false
                                navController.navigate(AgriBrainScreens.CROP_FORM.name)
                            }
                        )
                        ExtendedFloatingActionButton(
                            text = { Text("Registrar práctica") },
                            icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            onClick = {
                                fabExpanded = false
                                navController.navigate(AgriBrainScreens.PARCEL_FORM.name)
                            }
                        )
                    }
                }
                FloatingActionButton(onClick = { fabExpanded = !fabExpanded }) {
                    Icon(Icons.Default.Add, contentDescription = "Acciones")
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AgriBrainScreens.PROYECTION.name,
            modifier = Modifier.padding(
                top = 0.dp,
                start = innerPadding.calculateLeftPadding(LayoutDirection.Ltr),
                end = innerPadding.calculateRightPadding(LayoutDirection.Ltr),
                bottom = innerPadding.calculateBottomPadding()
            )
        ) {
            composable(AgriBrainScreens.PROYECTION.name) {
                ProjectionScreen(
                    crops = uiState.crops,
                    soil = uiState.soil,
                    plans = uiState.plans,
                    onGeneratePlan = {
                        viewModel.generatePlan()
                    }
                )
            }
            composable(AgriBrainScreens.ACTUALITY.name) {
                ParcelStateContent(
                    parcelStates = uiState.parcelStates,
                    onExportCsv = { viewModel.exportCsv() },
                    onExportPdf = { viewModel.exportPdf() },
                    onShare = { viewModel.share() }
                )
            }
            composable(AgriBrainScreens.CROP_FORM.name) {
                ProjectionForm(
                    state = projectionFormState,
                    onNameChange = {
                        viewModel.onProjectionName(it)
                    },
                    onTypeChange = {
                        viewModel.onProjectionType(it)
                    },
                    onStartDateChange = {
                        viewModel.onProjectionStartDate(it)
                    },
                    onEndDateChange = {
                        viewModel.onProjectionEndDate(it)
                    },
                    onSoilEnabledChange = {
                        viewModel.onProjectionSoilEnabled(it)
                    },
                    onSoilDateChange = {
                        viewModel.onProjectionSoilDate(it)
                    },
                    onSoilTypeChange = {
                        viewModel.onProjectionSoilType(it)
                    },
                    onSoilPhChange = {
                        viewModel.onProjectionSoilPh(it)
                    },
                    onSoilOrganicMatterChange = {
                        viewModel.onProjectionSoilOrganicMatter(it)
                    },
                    onSoilDrainageChange = {
                        viewModel.onProjectionSoilDrainage(it)
                    },
                    onSave = {
                        viewModel.saveProjection(navController)
                    }
                )
            }
            composable(AgriBrainScreens.PARCEL_FORM.name) {
                ParcelForm(
                    state = parcelFormState,
                    onPracticeChange = viewModel::onParcelPractice,
                    onResultChange = viewModel::onParcelResult,
                    onDiagnosisChange = viewModel::onParcelDiagnosis,
                    onSoilEnabledChange = viewModel::onParcelSoilEnabled,
                    onSoilDateChange = viewModel::onParcelSoilDate,
                    onSoilTypeChange = viewModel::onParcelSoilType,
                    onSoilPhChange = viewModel::onParcelSoilPh,
                    onSoilOrganicMatterChange = viewModel::onParcelSoilOrganicMatter,
                    onSoilDrainageChange = viewModel::onParcelSoilDrainage,
                    onSave = { viewModel.saveParcel(navController) }
                )
            }
        }
    }
}