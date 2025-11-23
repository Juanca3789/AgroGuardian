package com.dev.jcctech.agroguardian.ui.screen.cropguardian

import android.net.Uri
import java.util.Date
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.runtime.Composable
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import coil.compose.rememberAsyncImagePainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.dev.jcctech.agroguardian.data.db.entity.DiagnosisRecord
import androidx.core.net.toUri

@Composable
fun HistoryScreen(
    records: List<DiagnosisRecord>
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "grid"
    ) {
        composable("grid") {
            HistoryGrid(
                records = records,
                onRecordClick = { record ->
                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("selectedRecord", record)
                    navController.navigate("detail")
                }
            )
        }
        composable("detail") {
            val record = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<DiagnosisRecord>("selectedRecord")

            if (record != null) {
                HistoryDetailScreen(
                    record = record,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun HistoryGrid(
    records: List<DiagnosisRecord>,
    onRecordClick: (DiagnosisRecord) -> Unit
) {
    val grouped = records.groupBy { record ->
        val date = Date(record.timestamp)
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(date)
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        grouped.forEach { (month, monthRecords) ->
            item {
                Text(
                    text = month,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    textAlign = TextAlign.Center
                )
            }
            item {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxWidth(),
                    content = {
                        items(monthRecords) { record ->
                            Image(
                                painter = rememberAsyncImagePainter(record.imageUri.toUri()),
                                contentDescription = record.diagnosis,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .clickable { onRecordClick(record) }
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun HistoryDetailScreen(
    record: DiagnosisRecord,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Image(
            painter = rememberAsyncImagePainter(record.imageUri.toUri()),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = record.diagnosis,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Atrás")
        }
    }
}