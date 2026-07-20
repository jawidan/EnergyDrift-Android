package com.energydrift.android.scenarios.imageloading

import android.content.Context
import com.bumptech.glide.Glide
import com.energydrift.android.core.IterationMetrics
import com.energydrift.android.core.TestScenario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val LIBRARY_NAME = "Glide"
private const val LIBRARY_VERSION = "4.14.0"
private const val TARGET_SIZE = 300

private data class ImageSpec(val path: String, val bytes: Long)

// 20 images mixing small/medium/large with cache-busting IDs, per spec section 5.2.
private val IMAGE_LIST: List<ImageSpec> = (1..20).map { id ->
    val (path, bytes) = when (id % 3) {
        0 -> "/image/large" to 1_048_576L
        1 -> "/image/small" to 51_200L
        else -> "/image/medium" to 204_800L
    }
    ImageSpec("$path?id=$id", bytes)
}

private val LARGE_IMAGE_LIST: List<ImageSpec> = (1..5).map { id ->
    ImageSpec("/image/large?id=$id", 1_048_576L)
}

private fun ImageSpec.url(baseUrl: String) = baseUrl.trimEnd('/') + path

private suspend fun clearGlideCaches(context: Context) {
    withContext(Dispatchers.Main) {
        Glide.get(context).clearMemory()
    }
    withContext(Dispatchers.IO) {
        Glide.get(context).clearDiskCache()
    }
}

private fun loadOne(context: Context, url: String) {
    Glide.with(context)
        .load(url)
        .submit(TARGET_SIZE, TARGET_SIZE)
        .get()
}

class ColdLoadScenario(private val context: Context, private val baseUrl: String) : TestScenario {
    override val scenarioName = "cold_load"
    override val libraryName = LIBRARY_NAME
    override val libraryVersion = LIBRARY_VERSION
    override val category = "image_loading"

    override suspend fun setUp() = clearGlideCaches(context)

    override suspend fun run(): IterationMetrics {
        var bytes = 0L
        for (spec in IMAGE_LIST) {
            loadOne(context, spec.url(baseUrl))
            bytes += spec.bytes
        }
        return IterationMetrics(bytesTransferred = bytes, itemsProcessed = IMAGE_LIST.size)
    }

    override suspend fun tearDown() = Unit
}

class WarmLoadScenario(private val context: Context, private val baseUrl: String) : TestScenario {
    override val scenarioName = "warm_load"
    override val libraryName = LIBRARY_NAME
    override val libraryVersion = LIBRARY_VERSION
    override val category = "image_loading"

    override suspend fun setUp() {
        clearGlideCaches(context)
        for (spec in IMAGE_LIST) {
            loadOne(context, spec.url(baseUrl))
        }
    }

    override suspend fun run(): IterationMetrics {
        var bytes = 0L
        for (spec in IMAGE_LIST) {
            loadOne(context, spec.url(baseUrl))
            bytes += spec.bytes
        }
        return IterationMetrics(bytesTransferred = bytes, itemsProcessed = IMAGE_LIST.size)
    }

    override suspend fun tearDown() = Unit
}

class ConcurrentLoadScenario(private val context: Context, private val baseUrl: String) : TestScenario {
    override val scenarioName = "concurrent_load"
    override val libraryName = LIBRARY_NAME
    override val libraryVersion = LIBRARY_VERSION
    override val category = "image_loading"

    override suspend fun setUp() = clearGlideCaches(context)

    override suspend fun run(): IterationMetrics {
        // submit() enqueues each load on Glide's own executors immediately; get() only awaits
        // completion, so all 20 loads run concurrently rather than one at a time.
        val pending = IMAGE_LIST.map { spec ->
            spec to Glide.with(context).load(spec.url(baseUrl)).submit(TARGET_SIZE, TARGET_SIZE)
        }
        var bytes = 0L
        for ((spec, future) in pending) {
            future.get()
            bytes += spec.bytes
        }
        return IterationMetrics(bytesTransferred = bytes, itemsProcessed = pending.size)
    }

    override suspend fun tearDown() = Unit
}

class LargeImagesScenario(private val context: Context, private val baseUrl: String) : TestScenario {
    override val scenarioName = "large_images"
    override val libraryName = LIBRARY_NAME
    override val libraryVersion = LIBRARY_VERSION
    override val category = "image_loading"

    override suspend fun setUp() = clearGlideCaches(context)

    override suspend fun run(): IterationMetrics {
        var bytes = 0L
        for (spec in LARGE_IMAGE_LIST) {
            loadOne(context, spec.url(baseUrl))
            bytes += spec.bytes
        }
        return IterationMetrics(bytesTransferred = bytes, itemsProcessed = LARGE_IMAGE_LIST.size)
    }

    override suspend fun tearDown() = Unit
}
