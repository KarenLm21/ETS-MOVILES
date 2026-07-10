package com.anakaren.bluetoothvideoplayer.bluetooth

import java.util.UUID

// Constantes utilizadas para la comunicación Bluetooth.
object BluetoothConstants {

    // Nombre que identificará nuestra aplicación Bluetooth.
    const val APP_NAME = "BluetoothVideoPlayer"

    // Identificador único del servicio Bluetooth.
    val APP_UUID: UUID =
        UUID.fromString("12345678-1234-1234-1234-123456789ABC")
}