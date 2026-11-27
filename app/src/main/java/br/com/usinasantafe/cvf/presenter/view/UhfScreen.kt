package br.com.usinasantafe.cvf.presenter.view

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import br.com.usinasantafe.cvf.lib.read.UhfManager
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun UhfScreen(
    uhfManager: UhfManager,
    triggerEvent: StateFlow<Long>
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var connected by remember {
        mutableStateOf(false)
    }

    var reading by remember {
        mutableStateOf(false)
    }

    var status by remember {
        mutableStateOf("Desconectado")
    }

    var epc by remember {
        mutableStateOf("")
    }

    var rssi by remember {
        mutableStateOf("")
    }

    var count by remember {
        mutableStateOf("")
    }

    var textInput by remember {
        mutableStateOf("")
    }

    var barcodeScanned by remember {
        mutableStateOf("")
    }

    /**
     * BroadcastReceiver para capturar o código de barras
     * disparado pelo serviço de scanner do AUTOID (Seuic).
     */
    DisposableEffect(context) {
        val filter = IntentFilter("com.android.server.scannerservice.broadcast")
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                if (intent?.action == "com.android.server.scannerservice.broadcast") {
                    val scanned = intent.getStringExtra("scannerdata")
                        ?: intent.getStringExtra("barcode")
                        ?: intent.getByteArrayExtra("barcode")?.let { String(it) }

                    if (!scanned.isNullOrEmpty()) {
                        barcodeScanned = scanned
                        textInput = scanned
                    }
                }
            }
        }

        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    /**
     * Dispara o leitor de código de barras via comando/broadcast do sistema.
     */
    fun triggerBarcodeScan() {
        val intent = Intent("com.scan.onStartScan")
        context.sendBroadcast(intent)
    }

    /**
     * Evita que dois comandos de leitura UHF
     * sejam executados ao mesmo tempo.
     */
    fun startReading() {
        if (!connected || reading) return

        reading = true
        status = "Lendo..."
        epc = ""
        rssi = ""
        count = ""

        scope.launch {
            val tag = uhfManager.readSingleTag()
            reading = false

            if (tag != null) {
                epc = tag.getEpc()
                rssi = tag.rssi.toString()
                count = tag.count.toString()
                status = "Tag encontrada"
            } else {
                status = "Nenhuma tag detectada"
            }
        }
    }

    /**
     * Escuta o gatilho físico apenas se estiver conectado.
     */
    LaunchedEffect(Unit) {
        var lastEvent = 0L
        triggerEvent.collect { event ->
            if (event == 0L) return@collect

            if (event != lastEvent) {
                lastEvent = event
                startReading()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Text(
            text = "Leitor de Código de Barras",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { triggerBarcodeScan() }
        ) {
            Text(text = "Disparar Leitor de Código de Barras")
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            text = "Código de Barras Lido:",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = barcodeScanned.ifEmpty { "-" },
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(
            modifier = Modifier.height(32.dp)
        )

        Text(
            text = "Leitor UHF",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Text(
            text = "Status: $status",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = !reading,
            onClick = {
                if (!connected) {
                    scope.launch {
                        status = "Conectando..."
                        val result = uhfManager.open()
                        connected = result
                        status = if (result) "Conectado - aguardando gatilho" else "Erro ao conectar"
                    }
                } else {
                    scope.launch {
                        uhfManager.stopInventory()
                        uhfManager.close()
                        connected = false
                        status = "Desconectado"
                    }
                }
            }
        ) {
            Text(
                text = if (connected) "Desconectar" else "Conectar"
            )
        }

        Spacer(
            modifier = Modifier.height(32.dp)
        )

        Text(
            text = "EPC:",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = epc.ifEmpty { "-" },
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            text = "RSSI: ${rssi.ifEmpty { "-" }}"
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = "COUNT: ${count.ifEmpty { "-" }}"
        )

        Spacer(
            modifier = Modifier.height(32.dp)
        )

        Text(
            text =
                if (connected && !reading) {
                    "Pressione o botão físico para ler"
                } else if (reading) {
                    "Aproxime a tag..."
                } else {
                    "Pressione Conectar para iniciar"
                }
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )
    }
}
