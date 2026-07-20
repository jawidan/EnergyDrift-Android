package com.energydrift.android.core

import android.content.Context
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Appends CSV rows for one session to app-external storage so they are `adb pull`-able.
 * Buffers rows in memory; only touches disk between iterations and at session end.
 */
class ResultsLogger(
    context: Context,
    library: String,
    version: String
) {
    val fileName: String = "energydrift_${library}_${version}_${sessionTimestamp()}.csv"
    private val file: File = File(context.getExternalFilesDir(null), fileName)
    private val buffer = mutableListOf<ResultRow>()

    init {
        file.writeText(ResultRow.CSV_HEADER + "\n")
    }

    fun append(row: ResultRow) {
        buffer.add(row)
    }

    fun flush() {
        if (buffer.isEmpty()) return
        FileWriter(file, true).use { writer ->
            buffer.forEach { row -> writer.appendLine(row.toCsvLine()) }
        }
        buffer.clear()
    }

    fun closeSession() {
        flush()
    }

    private fun sessionTimestamp(): String =
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
}
