package com.anakaren.bluetoothvideoplayer.network

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.Request
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.search.SearchInfo
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class YouTubeProvider(
    private val context: Context
) {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    init {
        NewPipe.init(NewPipeDownloader.getInstance())
    }

    fun searchAndDownload(query: String): Result<File> {
        return runCatching {

            val youtubeService = ServiceList.YouTube

            // Busca directamente en YouTube.
            val searchExtractor =
                youtubeService.getSearchExtractor(query)

// Fuerza la carga de la página de resultados
            searchExtractor.fetchPage()

            val searchInfo =
                SearchInfo.getInfo(searchExtractor)
            android.util.Log.d(
                "YOUTUBE_PROVIDER",
                "Resultados encontrados: ${searchInfo.relatedItems.size}"
            )


            // Obtiene el primer resultado que sea un video.
            val firstVideo = searchInfo.relatedItems
                .filterIsInstance<StreamInfoItem>()
                .firstOrNull()
                ?: error("No se encontraron videos para: $query")

            // Obtiene todos los streams disponibles para ese video.
            val streamInfo =
                StreamInfo.getInfo(
                    youtubeService,
                    firstVideo.url
                )

            /*
             * Elegimos un stream que ya incluya audio y video.
             * Preferimos 360p porque pesa menos para Bluetooth.
             */
            val selectedStream =
                streamInfo.videoStreams
                    .filter { stream ->
                        stream.isUrl && !stream.isVideoOnly
                    }
                    .minByOrNull { stream ->
                        resolutionNumber(stream.resolution)
                    }
                    ?: error("No se encontró un stream compatible con audio y video")

            val streamUrl = selectedStream.content

            downloadVideo(
                url = streamUrl,
                videoId = streamInfo.id
            )
        }
    }

    private fun resolutionNumber(resolution: String): Int {
        return resolution
            .lowercase()
            .substringBefore("p")
            .filter { it.isDigit() }
            .toIntOrNull()
            ?: Int.MAX_VALUE
    }

    private fun downloadVideo(
        url: String,
        videoId: String
    ): File {

        val request = Request.Builder()
            .url(url)
            .header(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36"
            )
            .build()

        httpClient.newCall(request).execute().use { response ->

            if (!response.isSuccessful) {
                error("Error HTTP al descargar el video: ${response.code}")
            }

            val body =
                response.body ?: error("El video llegó vacío")

            val safeVideoId =
                videoId.replace(Regex("[^A-Za-z0-9_-]"), "_")

            val outputFile =
                File(context.cacheDir, "$safeVideoId.mp4")

            FileOutputStream(outputFile).use { output ->
                body.byteStream().use { input ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                }
            }

            if (!outputFile.exists() || outputFile.length() == 0L) {
                error("No se pudo guardar el video")
            }

            return outputFile

        }
    }
}