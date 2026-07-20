package com.energydrift.android.core

/** One measurable unit of work against a library under test, mirroring the iOS harness. */
interface TestScenario {
    val scenarioName: String
    val libraryName: String
    val libraryVersion: String
    val category: String

    suspend fun setUp()

    suspend fun run(): IterationMetrics

    suspend fun tearDown()
}

data class IterationMetrics(
    val bytesTransferred: Long = 0,
    val itemsProcessed: Int = 0
)
