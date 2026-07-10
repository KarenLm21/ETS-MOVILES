package com.anakaren.bluetoothvideoplayer.network

data class PipedVideoResult(
    val url: String?,
    val title: String?
)

data class PipedStreamResponse(
    val title: String?,
    val videoStreams: List<PipedVideoStream>?
)

data class PipedVideoStream(
    val url: String?,
    val quality: String?,
    val format: String?
)