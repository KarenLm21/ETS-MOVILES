package com.anakaren.bluetoothvideoplayer.model

// Representa la información básica de un video.
data class Video(

    // Identificador único del video.
    val id: String,

    // Título del video.
    val title: String,

    // Canal que publicó el video.
    val channel: String,

    // URL o dirección del video.
    val url: String
)