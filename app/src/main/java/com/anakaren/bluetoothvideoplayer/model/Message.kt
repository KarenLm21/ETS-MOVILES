package com.anakaren.bluetoothvideoplayer.model

// Representa un mensaje que se enviará entre el cliente y el servidor.
data class Message(

    // Acción que realizará el receptor (BUSCAR, REPRODUCIR, RESPUESTA, ERROR)
    val action: String,

    // Información asociada a la acción
    val data: String
)