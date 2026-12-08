package com.example.excelsearch

import android.content.Context
import android.net.Uri
import org.apache.poi.openxml4j.util.ZipInputStreamRO
import org.apache.poi.hssf.usermodel.HSSFWorkbook
import org.apache.poi.ss.usermodel.*
import java.io.InputStream
import javax.xml.stream.XMLInputFactory

data class ExcelRow(
    val sheetName: String = "",
    val rowIndex: Int,
    val headers: List<String> = emptyList(),
    val cells: List<String>
)

data class ExcelData(
    val fileName: String,
    val headers: List<String>,
    val rows: List<ExcelRow>
)

object ExcelRepository {

    fun readExcelFile(context: Context, uri: Uri): ExcelData {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Could not open input stream")

        return try {
            // تشخیص نوع فایل
            val isXlsx = uri.toString().endsWith(".xlsx") || 
                         uri.toString().endsWith(".xlsm") ||
                         (inputStream.markSupported && inputStream.read() == 0x50.toByte() && 
                          inputStream.read() == 0x4B.toByte())

            if (isXlsx) {
                readXlsx(inputStream, uri.lastPathSegment ?: "Unknown.xlsx")
            } else {
                readXls(inputStream, uri.lastPathSegment ?: "Unknown.xls")
            }
        } catch (e: Exception) {
            throw RuntimeException("Error reading file: ${e.message}", e)
        } finally {
            inputStream.close()
        }
    }

    private fun readXlsx(inputStream: InputStream, fileName: String): ExcelData {
        val zipInputStream = ZipInputStreamRO(inputStream)
        var firstSheetHeaders: List<String>? = null
        val allRows = mutableListOf<ExcelRow>()
        
        var workbookEntry = zipInputStream.nextEntry
        while (workbookEntry != null) {
            if (workbookEntry.name.startsWith("xl/worksheets/sheet")) {
                val sheetName = extractSheetName(workbookEntry.name)
                val sheetRows = parseSheetXml(zipInputStream, sheetName)
                
                if (firstSheetHeaders == null && sheetRows.isNotEmpty()) {
                    firstSheetHeaders = sheetRows.first().headers
                }
                allRows.addAll(sheetRows)
            }
            workbookEntry = zipInputStream.nextEntry
        }
        
        return ExcelData(fileName, firstSheetHeaders ?: emptyList(), allRows)
    }

    private fun readXls(inputStream: InputStream, fileName: String): ExcelData {
        val workbook = HSSFWorkbook(inputStream)
        val sheet = workbook.getSheetAt(0)
        
        val headers = getHeaders(sheet)
        val rows = mutableListOf<ExcelRow>()
        
        val iterator = sheet.iterator()
        while (iterator.hasNext()) {
            val row = iterator.next()
            val cellsData = getRowCells(row)
            rows.add(ExcelRow("", row.rowNum + 1, headers, cellsData))
        }
        
        workbook.close()
        return ExcelData(fileName, headers, rows)
    }

    private fun extractSheetName(entryName: String): String {
        return entryName.replace("xl/worksheets/sheet", "").replace(".xml", "").trim()
    }

    private fun parseSheetXml(zipInputStream: ZipInputStreamRO, sheetName: String): List<ExcelRow> {
        val rows = mutableListOf<ExcelRow>()
        var currentRow: MutableList<String>? = null
        var rowIndex = 0
        var headers: List<String>? = null

        val parser = XMLInputFactory.newInstance().createXMLParser(zipInputStream)
        
        while (parser.hasNext()) {
            val event = parser.nextEvent()
            when (event) {
                javax.xml.stream.XMLStreamConstants.START_ELEMENT -> {
                    val localName = parser.localName
                    if (localName == "row") {
                        rowIndex++
                        currentRow = mutableListOf()
                    } else if (localName == "c" && currentRow != null) {
                        val cellValue = getCellValue(parser)
                        currentRow?.add(cellValue ?: "")
                    }
                }
                javax.xml.stream.XMLStreamConstants.END_ELEMENT -> {
                    val localName = parser.localName
                    if (localName == "row" && currentRow != null) {
                        if (headers == null && rowIndex == 1) {
                            headers = currentRow!!
                        } else if (rowIndex > 1) {
                            rows.add(ExcelRow(sheetName, rowIndex, headers ?: emptyList(), currentRow!!))
                        }
                        currentRow = null
                    }
                }
            }
        }
        
        return rows
    }

    private fun getCellValue(parser: javax.xml.stream.XMLPullParser): String? {
        var value: String? = null
        while (parser.hasNext()) {
            val event = parser.nextEvent()
            if (event == javax.xml.stream.XMLStreamConstants.CHARACTERS) {
                value = parser.text?.trim()
            } else if (event == javax.xml.stream.XMLStreamConstants.END_ELEMENT) {
                break
            }
        }
        return value
    }

    private fun getHeaders(sheet: Sheet): List<String> {
        val headerRow = sheet.getRow(0)
        if (headerRow == null) return emptyList()
        
        val headers = mutableListOf<String>()
        val lastCellNum = headerRow.lastCellNum
        for (i in 0 until lastCellNum) {
            val cell = headerRow.getCell(i)
            headers.add(getCellValueString(cell) ?: "Column ${i + 1}")
        }
        return headers
    }

    private fun getRowCells(row: Row): List<String> {
        val cells = mutableListOf<String>()
        val lastCellNum = row.lastCellNum
        for (i in 0 until lastCellNum) {
            val cell = row.getCell(i)
            cells.add(getCellValueString(cell) ?: "")
        }
        return cells
    }

    private fun getCellValueString(cell: Cell?): String {
        if (cell == null) return ""
        return when (cell.cellType) {
            CellType.STRING -> cell.stringCellValue
            CellType.NUMERIC -> if (DateUtil.isCellDateFormatted(cell)) {
                cell.dateCellValue.toString()
            } else {
                cell.numericCellValue.toString()
            }
            CellType.BOOLEAN -> cell.booleanCellValue.toString()
            CellType.BLANK -> ""
            else -> ""
        }
    }
}
