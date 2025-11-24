package com.dev.jcctech.agroguardian.ui.screen.cropguardian

import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dev.jcctech.agroguardian.ui.theme.AgroGuardianTheme
import com.dev.jcctech.agroguardian.ui.viewmodel.CropGuardianViewModel
import com.dev.jcctech.agroguardian.ui.viewmodel.factory.CropGuardianFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.dev.jcctech.agroguardian.data.inyection.AppProviders

enum class CropGuardianScreens {
    ENTRY,
    CAMERA,
    IMPORT,
    TOKED,
    HISTORY
}

@Composable
fun CropGuardianScreen() {
    val cropGuardianRepository = AppProviders.LocalCropGuardianRepository.current
    val navController = rememberNavController()
    val backStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry.value?.destination?.route
    val showBottomBar = currentRoute != CropGuardianScreens.CAMERA.name
    val context = LocalContext.current
    val viewModel: CropGuardianViewModel = viewModel(
        factory = CropGuardianFactory(context, cropGuardianRepository)
    )
    val liveResult by viewModel.liveResult.collectAsState()
    var tokedUri by remember { mutableStateOf<Uri?>(null) }
    val records by viewModel.history.collectAsState()
    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                BottomNavigationBar(navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = CropGuardianScreens.ENTRY.name,
            modifier = Modifier.padding(
                top = 0.dp,
                start = innerPadding.calculateLeftPadding(LayoutDirection.Ltr),
                end = innerPadding.calculateRightPadding(LayoutDirection.Ltr),
                bottom = innerPadding.calculateBottomPadding()
            )
        ) {
            composable(CropGuardianScreens.ENTRY.name) {
                EntryScreen(
                    onCameraClick = {
                        navController.navigate(CropGuardianScreens.CAMERA.name)
                    },
                    onImportClick = {
                        navController.navigate(CropGuardianScreens.IMPORT.name)
                    },
                    onHistoryClick = {
                        navController.navigate(CropGuardianScreens.TOKED.name)
                    }
                )
            }
            composable(CropGuardianScreens.CAMERA.name) {
                CameraScreen(
                    liveResult = liveResult,
                    onFrameAnalyzed = {
                        viewModel.analyzeFrame(it)
                    },
                    onCaptureClick = {
                        viewModel.analyzeImageUri(it)
                        tokedUri = it
                        navController.navigate(CropGuardianScreens.TOKED.name)
                    }
                )
            }
            composable(CropGuardianScreens.IMPORT.name) {
                ImportImageScreen(
                    onSelectedImage = {
                        viewModel.analyzeImageUri(it)
                        tokedUri = it
                        navController.navigate(CropGuardianScreens.TOKED.name)
                    }
                )
            }
            composable(CropGuardianScreens.TOKED.name) {
                tokedUri?.let {
                    TokedScreen(
                        imageUri = it,
                        resultText = liveResult,
                        onDiscard = {
                            navController.popBackStack()
                        },
                        onSave = {
                            viewModel.saveDiagnosis(
                                uri = it,
                                result = liveResult
                            )
                            navController.popBackStack()
                            Toast.makeText(context, "Guardando imagen...", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
            composable(
                CropGuardianScreens.HISTORY.name
            ) {
                HistoryScreen(
                    records = records
                )
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        CropGuardianScreens.CAMERA,
        CropGuardianScreens.IMPORT,
        CropGuardianScreens.HISTORY
    )
    NavigationBar {
        val currentBackStackEntry = navController.currentBackStackEntryAsState()
        val currentDestination = currentBackStackEntry.value?.destination?.route

        items.forEach { screen ->
            NavigationBarItem(
                icon = {
                    when (screen) {
                        CropGuardianScreens.CAMERA -> Icon(Icons.Outlined.PhotoCamera, contentDescription = null)
                        CropGuardianScreens.IMPORT -> Icon(Icons.Outlined.Image, contentDescription = null)
                        CropGuardianScreens.HISTORY -> Icon(Icons.Outlined.History, contentDescription = null)
                        else -> {

                        }
                    }
                },
                label = {
                    when (screen) {
                        CropGuardianScreens.CAMERA -> Text("Cámara")
                        CropGuardianScreens.IMPORT -> Text("Galería")
                        CropGuardianScreens.HISTORY -> Text("Historial")
                        else -> {}
                    }
                },
                selected = currentDestination == screen.name,
                onClick = {
                    navController.navigate(screen.name) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

@Preview
@Composable
fun PreviewCropGuardianScreen(){
    AgroGuardianTheme {
        CropGuardianScreen()
    }
}