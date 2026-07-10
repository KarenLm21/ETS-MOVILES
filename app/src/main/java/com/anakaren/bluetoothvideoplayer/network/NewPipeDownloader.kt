package com.anakaren.bluetoothvideoplayer.network

import okhttp3.OkHttpClient
import okhttp3.Request

import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request as ExtractorRequest
import org.schabi.newpipe.extractor.downloader.Response as ExtractorResponse
import java.io.IOException
import java.util.concurrent.TimeUnit

class NewPipeDownloader private constructor() : Downloader() {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    @Throws(IOException::class)
    override fun execute(
        request: ExtractorRequest
    ): ExtractorResponse {

        val builder = Request.Builder()
            .url(request.url())

        request.headers().forEach { (name, values) ->
            values.forEach { value ->
                builder.addHeader(name, value)
            }
        }

        val data = request.dataToSend()

        when (request.httpMethod().uppercase()) {

            "POST" -> {
                builder.post(
                    (data ?: ByteArray(0)).toRequestBody(null)
                )
            }

            "PUT" -> {
                builder.put(
                    (data ?: ByteArray(0)).toRequestBody(null)
                )
            }

            "PATCH" -> {
                builder.patch(
                    (data ?: ByteArray(0)).toRequestBody(null)
                )
            }

            "HEAD" -> {
                builder.head()
            }

            "DELETE" -> {
                if (data != null) {
                    builder.delete(data.toRequestBody(null))
                } else {
                    builder.delete()
                }
            }

            else -> {
                builder.get()
            }
        }

        client.newCall(builder.build()).execute().use { response ->

            return ExtractorResponse(
                response.code,
                response.message,
                response.headers.toMultimap(),
                response.body?.string(),
                response.request.url.toString()
            )
        }
    }

    companion object {

        @Volatile
        private var instance: NewPipeDownloader? = null

        fun getInstance(): NewPipeDownloader {
            return instance ?: synchronized(this) {
                instance ?: NewPipeDownloader().also {
                    instance = it
                }
            }
        }
    }
}