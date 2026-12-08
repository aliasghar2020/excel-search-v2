package com.example.excelsearch

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ExcelSearchScreen()
                }
            }
        }
    }
}

@Composable
fun ExcelSearchScreen(viewModel: ExcelSearchViewModel = viewModel()) {
    val state = viewModel.uiState.value
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "جستجو در اکسل",
            fontSize = 20.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.savedFiles) { file ->
                FilterChip(
                    selected = file.uri == state.selectedFileUri?.toString(),
                    onClick = { viewModel.selectFile(Uri.parse(file.uri)) },
                    label = { Text(file.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { /* Implement File Picker */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ افزودن فایل")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (state.selectedFileName.isNotEmpty()) {
            Text(text = "فایل فعال: ${state.selectedFileName}")
            
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("عبارت جستجو...") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(state.filteredRows) { row ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "${row.sheetName} | Row ${row.rowIndex}: ${row.headers.zip(row.cells).joinToString(", ")}",
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}
