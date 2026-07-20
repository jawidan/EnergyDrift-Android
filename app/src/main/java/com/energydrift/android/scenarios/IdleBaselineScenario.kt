package com.energydrift.android.scenarios

import com.energydrift.android.core.IterationMetrics
import com.energydrift.android.core.TestScenario
import kotlinx.coroutines.delay

/** Captures harness + idle-device overhead for later subtraction. Present on every branch. */
class IdleBaselineScenario : TestScenario {
    override val scenarioName: String = "idle_baseline"
    override val libraryName: String = "none"
    override val libraryVersion: String = "none"
    override val category: String = "baseline"

    override suspend fun setUp() = Unit

    override suspend fun run(): IterationMetrics {
        delay(2000)
        return IterationMetrics()
    }

    override suspend fun tearDown() = Unit
}
