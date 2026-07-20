package com.energydrift.android.scenarios.networking

import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

internal interface NetworkApi {
    @GET("/json/small")
    suspend fun getJsonSmall(): ResponseBody

    @GET("/json/standard")
    suspend fun getJsonStandard(): ResponseBody

    @GET("/json/large")
    suspend fun getJsonLarge(): ResponseBody

    @GET("/image/medium")
    suspend fun getImageMedium(): ResponseBody

    @POST("/post")
    suspend fun post(@Body body: RequestBody): ResponseBody
}

/** Client with no HTTP cache, disabled per-request via Cache-Control, so every request hits the server. */
internal fun buildNetworkApi(baseUrl: String): NetworkApi {
    val client = OkHttpClient.Builder()
        .cache(null)
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("Cache-Control", "no-cache")
                    .build()
            )
        }
        .build()

    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .build()
        .create(NetworkApi::class.java)
}
