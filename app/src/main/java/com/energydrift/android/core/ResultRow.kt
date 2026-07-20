package com.energydrift.android.core

/** One CSV row. Column order must match the iOS harness exactly. */
data class ResultRow(
    val scenarioName: String,
    val library: String,
    val version: String,
    val iteration: Int,
    val durationMs: Long,
    val cpuTimeMs: Long,
    val bytesTransferred: Long,
    val itemsProcessed: Int,
    val deviceModel: String,
    val osVersion: String,
    val batteryLevelPct: Int,
    val thermalState: String,
    val timestampIso8601: String
) {
    fun toCsvLine(): String = listOf(
        scenarioName,
        library,
        version,
        iteration.toString(),
        durationMs.toString(),
        cpuTimeMs.toString(),
        bytesTransferred.toString(),
        itemsProcessed.toString(),
        deviceModel,
        osVersion,
        batteryLevelPct.toString(),
        thermalState,
        timestampIso8601
    ).joinToString(",") { it.csvEscaped() }

    companion object {
        const val CSV_HEADER = "scenario_name,library,version,iteration,duration_ms,cpu_time_ms," +
            "bytes_transferred,items_processed,device_model,os_version,battery_level_pct," +
            "thermal_state,timestamp_iso8601"
    }
}

private fun String.csvEscaped(): String =
    if (any { it == ',' || it == '"' || it == '\n' }) {
        "\"" + replace("\"", "\"\"") + "\""
    } else {
        this
    }
