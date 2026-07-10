package com.anakaren.bluetoothvideoplayer.network

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.NewPipe

class PipedVideoRepository(
    private val context: Context
) {

    private val service = ApiClient.retrofit.create(PipedService::class.java)
    private val client = OkHttpClient()

    fun searchAndDownload(query: String): File? {
        val results = service.searchVideos(query).execute().body()
        val firstVideo = results?.firstOrNull() ?: return null

        val videoId = extractVideoId(firstVideo.url) ?: return null

        val streams = service.getStreams(videoId).execute().body()
        val streamUrl = streams
            ?.videoStreams
            ?.firstOrNull { it.url != null && it.format?.contains("mp4", true) == true }
            ?.url
            ?: streams?.videoStreams?.firstOrNull { it.url != null }?.url
            ?: return null

        return downloadVideo(streamUrl, videoId)
    }

    private fun extractVideoId(url: String?): String? {
        if (url == null) return null

        return when {
            url.contains("v=") -> url.substringAfter("v=").substringBefore("&")
            url.contains("/watch/") -> url.substringAfterLast("/")
            url.contains("/shorts/") -> url.substringAfter("/shorts/").substringBefore("?")
            else -> null
        }
    }

    private fun downloadVideo(url: String, videoId: String): File? {
        val request = Request.Builder()
            .url(url)
            .build()

        val response = client.newCall(request).execute()

        if (!response.isSuccessful) return null

        val body = response.body ?: return null

        val file = File(context.cacheDir, "$videoId.mp4")

        FileOutputStream(file).use { output ->
            body.byteStream().use { input ->
                input.copyTo(output)
            }
        }

        return file
    }
}