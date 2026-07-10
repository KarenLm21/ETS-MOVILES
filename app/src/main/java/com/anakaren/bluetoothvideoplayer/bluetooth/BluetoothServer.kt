package com.anakaren.bluetoothvideoplayer.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import java.io.IOException

class BluetoothServer(
    private val bluetoothAdapter: BluetoothAdapter
) {
    private var serverSocket: BluetoothServerSocket? = null

    @SuppressLint("MissingPermission")
    fun waitForConnection(): BluetoothSocket? {

        return try {
            serverSocket =
                bluetoothAdapter.listenUsingRfcommWithServiceRecord(
                    BluetoothConstants.APP_NAME,
                    BluetoothConstants.APP_UUID
                )

            val socket = serverSocket?.accept()

            serverSocket?.close()

            socket

        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    fun close() {
        try {
            serverSocket?.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}