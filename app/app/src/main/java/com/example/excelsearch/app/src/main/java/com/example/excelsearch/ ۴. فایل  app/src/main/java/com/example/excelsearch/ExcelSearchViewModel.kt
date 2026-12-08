package com.example.excelsearch

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class SavedExcelFile(val uri: String, val name: String)

data class ExcelUiState(
    val savedFiles: List<SavedExcelFile> = emptyList(),
    val selectedFileUri: Uri? = null,
    val selectedFileName: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val searchQuery: String = "",
    val headers: List<String> = emptyList(),
    val allRows: List<ExcelRow> = emptyList(),
    val filteredRows: List<ExcelRow> = emptyList(),
    val selectedSheets: Set<String> = emptySet(),
    val hasLoadedFile: Boolean = false
)

class ExcelSearchViewModel(application: Application) : AndroidViewModel(application) {
    val uiState = MutableState(ExcelUiState())

    fun addFile(uri: Uri) {
        // پیاده‌سازی اضافه کردن فایل
    }

    fun selectFile(uri: Uri) {
        // پیاده‌سازی انتخاب فایل
    }

    fun onSearchQueryChanged(query: String) {
        // پیاده‌سازی جستجو
    }
}
