package com.example.excelsearch

object SearchUtils {
    fun normalizeText(text: String): String {
        return text.lowercase()
            .replace("ي", "ی")
            .replace("ك", "ک")
            .replace("\\s+".toRegex(), " ")
            .trim()
    }

    fun rowMatches(row: ExcelRow, normalizedQuery: String): Boolean {
        if (normalizedQuery.isEmpty()) return true
        
        for (cell in row.cells) {
            if (normalizeText(cell).contains(normalizedQuery)) {
                return true
            }
        }
        return false
    }
}
