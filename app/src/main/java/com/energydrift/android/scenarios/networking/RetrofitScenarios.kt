package com.energydrift.android.scenarios.networking

import com.energydrift.android.core.IterationMetrics
import com.energydrift.android.core.TestScenario
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

private const val LIBRARY_NAME = "Retrofit+OkHttp"
private const val LIBRARY_VERSION = "2.10.0"

private val JSON_MEDIA_TYPE = "application/json".toMediaType()

// {"padding":"..."} padded to exactly 1024 bytes, matching the mock server's payload style.
private val POST_BODY_BYTES: ByteArray = run {
    val prefix = "{\"padding\":\""
    val suffix = "\"}"
    val padding = "a".repeat(1024 - prefix.length - suffix.length)
    (prefix + padding + suffix).toByteArray()
}

class SequentialGetSmallScenario(baseUrl: String) : TestScenario {
    override val scenarioName = "sequential_get_small"
    override val libraryName = LIBRARY_NAME
    override val libraryVersion = LIBRARY_VERSION
    override val category = "networking"
    private val api = buildNetworkApi(baseUrl)

    override suspend fun setUp() = Unit

    override suspend fun run(): IterationMetrics {
        var bytes = 0L
        repeat(50) {
            bytes += api.getJsonSmall().bytes().size
        }
        return IterationMetrics(bytesTransferred = bytes, itemsProcessed = 50)
    }

    override suspend fun tearDown() = Unit
}

class SequentialGetLargeScenario(baseUrl: String) : TestScenario {
    override val scenarioName = "sequential_get_large"
    override val libraryName = LIBRARY_NAME
    override val libraryVersion = LIBRARY_VERSION
    override val category = "networking"
    private val api = buildNetworkApi(baseUrl)

    override suspend fun setUp() = Unit

    override suspend fun run(): IterationMetrics {
        var bytes = 0L
        repeat(10) {
            bytes += api.getJsonLarge().bytes().size
        }
        return IterationMetrics(bytesTransferred = bytes, itemsProcessed = 10)
    }

    override suspend fun tearDown() = Unit
}

class PostBatchScenario(baseUrl: String) : TestScenario {
    override val scenarioName = "post_batch"
    override val libraryName = LIBRARY_NAME
    override val libraryVersion = LIBRARY_VERSION
    override val category = "networking"
    private val api = buildNetworkApi(baseUrl)

    override suspend fun setUp() = Unit

    override suspend fun run(): IterationMetrics {
        var bytes = 0L
        repeat(50) {
            val body = POST_BODY_BYTES.toRequestBody(JSON_MEDIA_TYPE)
            api.post(body)
            bytes += POST_BODY_BYTES.size
        }
        return IterationMetrics(bytesTransferred = bytes, itemsProcessed = 50)
    }

    override suspend fun tearDown() = Unit
}

class ConcurrentGetScenario(baseUrl: String) : TestScenario {
    override val scenarioName = "concurrent_get"
    override val libraryName = LIBRARY_NAME
    override val libraryVersion = LIBRARY_VERSION
    override val category = "networking"
    private val api = buildNetworkApi(baseUrl)

    override suspend fun setUp() = Unit

    override suspend fun run(): IterationMetrics = coroutineScope {
        val sizes = (1..20).map {
            async { api.getJsonStandard().bytes().size }
        }.awaitAll()
        IterationMetrics(bytesTransferred = sizes.sum().toLong(), itemsProcessed = 20)
    }

    override suspend fun tearDown() = Unit
}

class ImageDownloadScenario(baseUrl: String) : TestScenario {
    override val scenarioName = "image_download"
    override val libraryName = LIBRARY_NAME
    override val libraryVersion = LIBRARY_VERSION
    override val category = "networking"
    private val api = buildNetworkApi(baseUrl)

    override suspend fun setUp() = Unit

    override suspend fun run(): IterationMetrics {
        var bytes = 0L
        repeat(10) {
            bytes += api.getImageMedium().bytes().size
        }
        return IterationMetrics(bytesTransferred = bytes, itemsProcessed = 10)
    }

    override suspend fun tearDown() = Unit
}
