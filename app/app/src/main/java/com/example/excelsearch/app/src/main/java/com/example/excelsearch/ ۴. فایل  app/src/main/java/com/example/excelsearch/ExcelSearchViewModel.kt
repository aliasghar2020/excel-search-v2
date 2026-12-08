package com.example.excelsearch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UiState(
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val savedFiles: List<FileInfo> = emptyList(),
    val selectedFile: FileInfo? = null,
    val searchQuery: String = "",
    val filteredRows: List<ExcelRow> = emptyList()
)

data class FileInfo(val name: String, val uri: String)

class ExcelSearchViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // لیست فایل‌های انتخاب شده توسط کاربر
    private var currentFileRows: List<ExcelRow> = emptyList()

    fun addFile(name: String, uri: String) {
        val newFile = FileInfo(name, uri)
        _uiState.value = _uiState.value.copy(savedFiles = _uiState.value.savedFiles + newFile)
    }

    fun selectFile(uri: String) {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = "")
        
        viewModelScope.launch {
            try {
                // شبیه‌سازی خواندن فایل (در واقعیت باید از Repository استفاده کنید)
                // فرض می‌کنیم فایل با موفقیت خوانده شد
                currentFileRows = generateMockData() 
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    selectedFile = _uiState.value.savedFiles.find { it.uri == uri },
                    filteredRows = currentFileRows // نمایش همه ردیف‌ها در ابتدا
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "خطا در خواندن فایل: ${e.message}"
                )
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        performSearch(query)
    }

    private fun performSearch(query: String) {
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(filteredRows = currentFileRows)
            return
        }

        val lowerQuery = query.lowercase()
        val results = currentFileRows.filter { row ->
            row.cells.any { cell -> cell.lowercase().contains(lowerQuery) }
        }
        
        _uiState.value = _uiState.value.copy(filteredRows = results)
    }

    // داده‌های تستی برای نمایش عملکرد
    private fun generateMockData(): List<ExcelRow> {
        return listOf(
            ExcelRow(sheetName = "Sheet1", rowIndex = 0, headers = listOf("نام", "سن"), cells = listOf("علی", "25")),
            ExcelRow(sheetName = "Sheet1", rowIndex = 1, headers = listOf("نام", "سن"), cells = listOf("مریم", "30")),
            ExcelRow(sheetName = "Sheet1", rowIndex = 2, headers = listOf("نام", "سن"), cells = listOf("حسن", "22"))
        )
    }
}
