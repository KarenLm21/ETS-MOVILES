package com.anakaren.bluetoothvideoplayer.bluetooth

import android.bluetooth.BluetoothSocket
import java.io.*

class BluetoothConnection(
    private val socket: BluetoothSocket,
    private val onMessageReceived: (String) -> Unit,
    private val onFileReceived: (File) -> Unit
) : Thread() {

    private val input = DataInputStream(BufferedInputStream(socket.inputStream))
    private val output = DataOutputStream(BufferedOutputStream(socket.outputStream))

    override fun run() {
        try {
            while (true) {
                when (input.readUTF()) {
                    Protocol.MSG -> {
                        onMessageReceived(input.readUTF())
                    }

                    Protocol.FILE -> {
                        val fileName = input.readUTF()
                        val fileSize = input.readLong()

                        val outputFile = File.createTempFile("received_", "_$fileName")

                        FileOutputStream(outputFile).use { fileOutput ->
                            val buffer = ByteArray(8192)
                            var remaining = fileSize

                            while (remaining > 0) {
                                val read = input.read(
                                    buffer,
                                    0,
                                    minOf(buffer.size.toLong(), remaining).toInt()
                                )

                                if (read == -1) break

                                fileOutput.write(buffer, 0, read)
                                remaining -= read
                            }
                        }

                        onFileReceived(outputFile)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Synchronized
    fun sendMessage(message: String) {
        output.writeUTF(Protocol.MSG)
        output.writeUTF(message)
        output.flush()
    }

    @Synchronized
    fun sendFile(file: File) {
        output.writeUTF(Protocol.FILE)
        output.writeUTF(file.name)
        output.writeLong(file.length())

        FileInputStream(file).use { fileInput ->
            val buffer = ByteArray(8192)
            var read: Int

            while (fileInput.read(buffer).also { read = it } != -1) {
                output.write(buffer, 0, read)
            }
        }

        output.flush()
    }

    fun closeConnection() {
        socket.close()
    }
}