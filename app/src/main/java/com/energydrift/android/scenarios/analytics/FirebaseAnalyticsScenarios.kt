package com.energydrift.android.scenarios.analytics

import android.content.Context
import com.energydrift.android.core.IterationMetrics
import com.energydrift.android.core.TestScenario
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.delay

private const val LIBRARY_NAME = "Firebase Analytics"
private const val LIBRARY_VERSION = "BOM 32.7.0"
private const val EVENT_NAME = "ed_event"

private fun analyticsFor(context: Context): FirebaseAnalytics = Firebase.analytics

private fun logFixedEvent(analytics: FirebaseAnalytics, index: Int) {
    analytics.logEvent(EVENT_NAME) {
        param("index", index.toLong())
        param("source", "energydrift")
    }
}

private fun logRichEvent(analytics: FirebaseAnalytics, index: Int) {
    analytics.logEvent(EVENT_NAME) {
        param("index", index.toLong())
        param("source", "energydrift")
        for (p in 1..8) {
            param("param_$p", "value_$p")
        }
    }
}

class EventBatchScenario(private val context: Context) : TestScenario {
    override val scenarioName = "event_batch"
    override val libraryName = LIBRARY_NAME
    override val libraryVersion = LIBRARY_VERSION
    override val category = "analytics"

    override suspend fun setUp() = Unit

    override suspend fun run(): IterationMetrics {
        val analytics = analyticsFor(context)
        for (i in 1..100) {
            logFixedEvent(analytics, i)
        }
        return IterationMetrics(bytesTransferred = 0, itemsProcessed = 100)
    }

    override suspend fun tearDown() = Unit
}

class RichEventsScenario(private val context: Context) : TestScenario {
    override val scenarioName = "rich_events"
    override val libraryName = LIBRARY_NAME
    override val libraryVersion = LIBRARY_VERSION
    override val category = "analytics"

    override suspend fun setUp() = Unit

    override suspend fun run(): IterationMetrics {
        val analytics = analyticsFor(context)
        for (i in 1..50) {
            logRichEvent(analytics, i)
        }
        return IterationMetrics(bytesTransferred = 0, itemsProcessed = 50)
    }

    override suspend fun tearDown() = Unit
}

class UserPropertiesScenario(private val context: Context) : TestScenario {
    override val scenarioName = "user_properties"
    override val libraryName = LIBRARY_NAME
    override val libraryVersion = LIBRARY_VERSION
    override val category = "analytics"

    override suspend fun setUp() = Unit

    override suspend fun run(): IterationMetrics {
        val analytics = analyticsFor(context)
        for (i in 1..20) {
            analytics.setUserProperty("ed_property_$i", "value_$i")
        }
        for (i in 1..50) {
            logFixedEvent(analytics, i)
        }
        return IterationMetrics(bytesTransferred = 0, itemsProcessed = 70)
    }

    override suspend fun tearDown() = Unit
}

class BackgroundSyncScenario(private val context: Context) : TestScenario {
    override val scenarioName = "background_sync"
    override val libraryName = LIBRARY_NAME
    override val libraryVersion = LIBRARY_VERSION
    override val category = "analytics"

    override suspend fun setUp() = Unit

    override suspend fun run(): IterationMetrics {
        val analytics = analyticsFor(context)
        for (i in 1..100) {
            logFixedEvent(analytics, i)
        }
        // Intentional: captures the deferred-upload window inside the timed section.
        delay(60_000)
        return IterationMetrics(bytesTransferred = 0, itemsProcessed = 100)
    }

    override suspend fun tearDown() = Unit
}
