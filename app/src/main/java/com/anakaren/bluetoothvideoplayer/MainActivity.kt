package com.anakaren.bluetoothvideoplayer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothSocket
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import android.net.Uri
import com.anakaren.bluetoothvideoplayer.bluetooth.BluetoothClient
import com.anakaren.bluetoothvideoplayer.bluetooth.BluetoothConnection
import com.anakaren.bluetoothvideoplayer.bluetooth.BluetoothController
import com.anakaren.bluetoothvideoplayer.bluetooth.BluetoothServer
import com.anakaren.bluetoothvideoplayer.bluetooth.Protocol
import com.anakaren.bluetoothvideoplayer.network.YouTubeProvider
import com.anakaren.bluetoothvideoplayer.utils.FavoritesManager
import com.anakaren.bluetoothvideoplayer.utils.HistoryManager

class MainActivity : AppCompatActivity() {

    private lateinit var bluetoothController: BluetoothController
    private var selectedDeviceAddress: String? = null
    private var connection: BluetoothConnection? = null

    private lateinit var txtStatus: TextView
    private lateinit var txtVideoTitle: TextView
    private lateinit var listDevices: ListView
    private lateinit var edtMessage: EditText
    private lateinit var btnFavorites: Button
    private lateinit var btnHistory: Button
    private lateinit var playerView: PlayerView
    private lateinit var player: ExoPlayer
    private lateinit var progress: ProgressBar

    private lateinit var favoritesManager: FavoritesManager
    private lateinit var historyManager: HistoryManager

    private var isServerMode = false

    private val requestPermissionsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            setupBluetooth()
        }

    private val enableBluetoothLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            setupBluetooth()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bluetoothController = BluetoothController(this)

        txtStatus = findViewById(R.id.txtStatus)
        txtVideoTitle = findViewById(R.id.txtVideoTitle)
        listDevices = findViewById(R.id.listDevices)
        edtMessage = findViewById(R.id.edtMessage)
        playerView = findViewById(R.id.playerView)
        progress = findViewById(R.id.progress)
        btnFavorites = findViewById(R.id.btnFavorites)
        btnHistory = findViewById(R.id.btnHistory)

        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        favoritesManager = FavoritesManager(this)
        historyManager = HistoryManager(this)

        findViewById<Button>(R.id.btnServer).setOnClickListener {
            startServer()
        }

        findViewById<Button>(R.id.btnConnect).setOnClickListener {
            connectToDevice()
        }

        findViewById<Button>(R.id.btnSend).setOnClickListener {
            sendMessage()
        }

        btnFavorites.setOnClickListener {
            val favorites = favoritesManager.getFavorites()

            AlertDialog.Builder(this)
                .setTitle("Favoritos")
                .setMessage(
                    if (favorites.isEmpty()) {
                        "Aún no hay favoritos."
                    } else {
                        favorites.joinToString("\n")
                    }
                )
                .setPositiveButton("Cerrar", null)
                .show()
        }

        btnHistory.setOnClickListener {
            val history = historyManager.getHistory()

            AlertDialog.Builder(this)
                .setTitle("Historial")
                .setMessage(
                    if (history.isEmpty()) {
                        "Aún no hay historial."
                    } else {
                        history.joinToString("\n")
                    }
                )
                .setPositiveButton("Cerrar", null)
                .show()
        }

        setupBluetooth()
    }

    private fun setupBluetooth() {
        if (!bluetoothController.isBluetoothAvailable()) {
            Toast.makeText(
                this,
                "Este dispositivo no tiene Bluetooth",
                Toast.LENGTH_LONG
            ).show()
            finish()
            return
        }

        if (!bluetoothController.hasBluetoothPermissions()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                requestPermissionsLauncher.launch(
                    arrayOf(
                        Manifest.permission.BLUETOOTH_CONNECT,
                        Manifest.permission.BLUETOOTH_SCAN
                    )
                )
            }
            return
        }

        if (!bluetoothController.isBluetoothEnabled()) {
            enableBluetoothLauncher.launch(
                Intent(android.bluetooth.BluetoothAdapter.ACTION_REQUEST_ENABLE)
            )
            return
        }

        loadPairedDevices()
    }

    @SuppressLint("MissingPermission")
    private fun loadPairedDevices() {
        val adapter = bluetoothController.getBluetoothAdapter() ?: return
        val devices = adapter.bondedDevices.toList()

        val names = devices.map {
            "${it.name ?: "Sin nombre"}\n${it.address}"
        }

        listDevices.adapter =
            ArrayAdapter(this, android.R.layout.simple_list_item_1, names)

        expandListView(listDevices)

        listDevices.setOnItemClickListener { _, _, position, _ ->
            selectedDeviceAddress = devices[position].address
            txtStatus.text =
                "Dispositivo seleccionado: ${devices[position].name ?: "Sin nombre"}"
        }
    }

    private fun expandListView(listView: ListView) {
        val adapter = listView.adapter ?: return

        var totalHeight = 0

        for (position in 0 until adapter.count) {
            val item = adapter.getView(position, null, listView)
            item.measure(
                View.MeasureSpec.makeMeasureSpec(
                    resources.displayMetrics.widthPixels,
                    View.MeasureSpec.AT_MOST
                ),
                View.MeasureSpec.UNSPECIFIED
            )
            totalHeight += item.measuredHeight
        }

        val params = listView.layoutParams
        params.height =
            totalHeight + (listView.dividerHeight * (adapter.count - 1).coerceAtLeast(0))
        listView.layoutParams = params
        listView.requestLayout()
    }

    private fun startServer() {
        val adapter = bluetoothController.getBluetoothAdapter()

        if (adapter == null) {
            Toast.makeText(
                this,
                "No se pudo acceder al Bluetooth",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        isServerMode = true
        txtStatus.text = "Servidor esperando conexión..."

        Thread {
            val server = BluetoothServer(adapter)
            val socket = server.waitForConnection()

            if (socket != null) {
                startConnection(socket, "Servidor conectado")
            } else {
                runOnUiThread {
                    txtStatus.text = "Error esperando conexión"
                }
            }
        }.start()
    }

    private fun connectToDevice() {
        val adapter = bluetoothController.getBluetoothAdapter()

        if (adapter == null) {
            Toast.makeText(
                this,
                "No se pudo acceder al Bluetooth",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val address = selectedDeviceAddress

        if (address == null) {
            Toast.makeText(
                this,
                "Selecciona un dispositivo primero",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        isServerMode = false
        txtStatus.text = "Conectando..."

        Thread {
            val client = BluetoothClient(adapter)
            val socket = client.connect(address)

            if (socket != null) {
                startConnection(socket, "Cliente conectado")
            } else {
                runOnUiThread {
                    txtStatus.text = "No se pudo conectar"
                }
            }
        }.start()
    }

    private fun startConnection(socket: BluetoothSocket, status: String) {
        connection = BluetoothConnection(
            socket,
            { message ->
                val parts = message.split("|", limit = 2)

                when (parts[0]) {
                    Protocol.SEARCH -> {
                        val query = parts.getOrNull(1)

                        if (query.isNullOrBlank()) {
                            connection?.sendMessage(
                                "${Protocol.ERROR}|Búsqueda vacía"
                            )
                            return@BluetoothConnection
                        }

                        if (!isServerMode) {
                            return@BluetoothConnection
                        }

                        runOnUiThread {
                            txtStatus.text = "Buscando video..."
                            progress.visibility = View.VISIBLE
                        }

                        Thread {
                            val provider = YouTubeProvider(applicationContext)

                            provider.searchAndDownload(query)
                                .onSuccess { videoFile ->
                                    runOnUiThread {
                                        txtStatus.text = "Enviando video..."
                                    }

                                    connection?.sendFile(videoFile)

                                    runOnUiThread {
                                        txtStatus.text = "Servidor conectado"
                                        progress.visibility = View.GONE
                                    }
                                }
                                .onFailure { error ->
                                    android.util.Log.e(
                                        "YOUTUBE_PROVIDER",
                                        "Error buscando video",
                                        error
                                    )

                                    connection?.sendMessage(
                                        "${Protocol.ERROR}|${error.message ?: "Error de YouTube"}"
                                    )

                                    runOnUiThread {
                                        txtStatus.text = "Error obteniendo video"
                                        progress.visibility = View.GONE
                                    }
                                }
                        }.start()
                    }

                    Protocol.ERROR -> {
                        val error = parts.getOrNull(1) ?: "Error desconocido"

                        runOnUiThread {
                            txtStatus.text = error
                            progress.visibility = View.GONE
                        }
                    }
                }
            },
            { file ->
                runOnUiThread {
                    txtVideoTitle.text = file.nameWithoutExtension
                    txtStatus.text = "Reproduciendo"
                    progress.visibility = View.GONE
                    historyManager.add(file.nameWithoutExtension)
                    playVideo(Uri.fromFile(file).toString())
                }
            }
        )

        connection?.start()

        runOnUiThread {
            txtStatus.text = status
        }
    }

    private fun sendMessage() {
        val search = edtMessage.text.toString().trim()

        if (search.isBlank()) {
            Toast.makeText(
                this,
                "Escribe el nombre del video",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (connection == null) {
            Toast.makeText(
                this,
                "Primero conecta los dispositivos",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        connection?.sendMessage("${Protocol.SEARCH}|$search")
        txtStatus.text = "Búsqueda enviada"
        progress.visibility = View.VISIBLE
        edtMessage.text.clear()
    }

    private fun playVideo(url: String) {
        val mediaItem = MediaItem.fromUri(url)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()
    }

    override fun onDestroy() {
        connection?.closeConnection()
        player.release()
        super.onDestroy()
    }
}