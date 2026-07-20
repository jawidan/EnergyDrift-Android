package com.energydrift.android.core

import android.content.Context
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import android.os.Trace
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.Executors

/**
 * Runs a [TestScenario] for a fixed number of iterations on a dedicated single thread so the
 * library's own work (if synchronous) is attributed to a stable, measurable thread. Library
 * worker threads doing I/O off this thread are expected and consistent with the iOS harness.
 */
class TestRunner(private val context: Context) {

    private val runnerDispatcher = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "TestRunnerThread")
    }.asCoroutineDispatcher()

    suspend fun run(
        scenario: TestScenario,
        iterations: Int,
        resultsLogger: ResultsLogger,
        onProgress: (completed: Int, total: Int) -> Unit = { _, _ -> }
    ) {
        Trace.beginSection("session_${scenario.scenarioName}")
        try {
            withContext(runnerDispatcher) {
                for (iteration in 1..iterations) {
                    scenario.setUp()

                    Trace.beginSection(scenario.scenarioName)
                    val cpuStart = SystemClock.currentThreadTimeMillis()
                    val wallStart = SystemClock.elapsedRealtime()
                    val metrics = scenario.run()
                    val wallEnd = SystemClock.elapsedRealtime()
                    val cpuEnd = SystemClock.currentThreadTimeMillis()
                    Trace.endSection()

                    scenario.tearDown()

                    resultsLogger.append(
                        ResultRow(
                            scenarioName = scenario.scenarioName,
                            library = scenario.libraryName,
                            version = scenario.libraryVersion,
                            iteration = iteration,
                            durationMs = wallEnd - wallStart,
                            cpuTimeMs = cpuEnd - cpuStart,
                            bytesTransferred = metrics.bytesTransferred,
                            itemsProcessed = metrics.itemsProcessed,
                            deviceModel = Build.MODEL,
                            osVersion = Build.VERSION.RELEASE,
                            batteryLevelPct = batteryLevelPct(),
                            thermalState = thermalState(),
                            timestampIso8601 = nowIso8601()
                        )
                    )
                    resultsLogger.flush()
                    onProgress(iteration, iterations)
                }
            }
        } finally {
            Trace.endSection()
        }
    }

    private fun batteryLevelPct(): Int {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    }

    private fun thermalState(): String {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return when (powerManager.currentThermalStatus) {
            PowerManager.THERMAL_STATUS_NONE, PowerManager.THERMAL_STATUS_LIGHT -> "nominal"
            PowerManager.THERMAL_STATUS_MODERATE -> "fair"
            PowerManager.THERMAL_STATUS_SEVERE -> "serious"
            else -> "critical"
        }
    }

    private fun nowIso8601(): String {
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        format.timeZone = TimeZone.getTimeZone("UTC")
        return format.format(Date())
    }
}
