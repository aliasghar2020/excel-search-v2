package com.example.excelsearch

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: ExcelSearchViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // ایجاد ViewModel
        viewModel = viewModel()

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: ExcelSearchViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // لانچر برای انتخاب فایل
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = uri.lastPathSegment ?: "Unknown.xlsx"
            viewModel.addFile(fileName, uri.toString())
            Toast.makeText(context, "فایل $fileName اضافه شد", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- بخش افزودن فایل ---
        Text(text = "مدیریت فایل‌ها", style = MaterialTheme.typography.headlineSmall)
        
        Button(
            onClick = { filePickerLauncher.launch("*/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = "افزودن فایل")
            Spacer(modifier = Modifier.width(8.dp))
            Text("انتخاب فایل اکسل")
        }

        // لیست فایل‌های موجود
        if (uiState.savedFiles.isNotEmpty()) {
            Text(text = "فایل‌های بارگذاری شده:", style = MaterialTheme.typography.titleMedium)
            LazyColumn {
                items(uiState.savedFiles) { file ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { 
                                viewModel.selectFile(file.uri)
                                Toast.makeText(context, "فایل ${file.name} انتخاب شد", Toast.LENGTH_SHORT).show()
                            },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(file.name, modifier = Modifier.weight(1f))
                            if (uiState.selectedFile?.uri == file.uri) {
                                Text("فعال", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        // --- بخش جستجو (Action اصلی) ---
        if (uiState.selectedFile != null) {
            Divider(thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
            
            Text(text = "جستجو در فایل فعال", style = MaterialTheme.typography.headlineSmall)
            
            // فیلد ورودی متن
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                label = { Text("عبارت جستجو...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "جستجو")
                }
            )

            // دکمه اکشن جستجو
            Button(
                onClick = { viewModel.performSearch() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.Search, contentDescription = "جستجو")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("جستجو")
                }
            }

            // نمایش نتایج
            if (uiState.filteredRows.isNotEmpty()) {
                Text(text = "نتایج جستجو (${uiState.filteredRows.size}):", style = MaterialTheme.typography.titleMedium)
                LazyColumn {
                    items(uiState.filteredRows) { row ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("ردیف: ${row.rowIndex}", style = MaterialTheme.typography.bodySmall)
                                row.cells.forEachIndexed { index, cell ->
                                    Text("${row.headers.getOrElse(index) { "ستون $index" }}: $cell")
                                }
                            }
                        }
                    }
                }
            } else if (uiState.searchQuery.isNotBlank() && uiState.filteredRows.isEmpty()) {
                Text("نتیجه‌ای یافت نشد.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
