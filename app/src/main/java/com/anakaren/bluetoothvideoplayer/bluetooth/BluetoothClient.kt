package com.anakaren.bluetoothvideoplayer.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothSocket
import java.io.IOException

class BluetoothClient(
    private val bluetoothAdapter: BluetoothAdapter
) {

    @SuppressLint("MissingPermission")
    fun connect(address: String): BluetoothSocket? {

        return try {

            val device = bluetoothAdapter.getRemoteDevice(address)

            val socket =
                device.createInsecureRfcommSocketToServiceRecord(
                    BluetoothConstants.APP_UUID
                )

            bluetoothAdapter.cancelDiscovery()

            socket.connect()

            socket

        } catch (e: IOException) {

            android.util.Log.e(
                "BT_CLIENT",
                "Error al conectar",
                e
            )

            e.printStackTrace()

            return null
        }


        }
    }
