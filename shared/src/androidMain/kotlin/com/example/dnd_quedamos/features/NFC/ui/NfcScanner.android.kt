package com.example.dnd_quedamos.features.NFC.ui

import android.app.Activity
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.tech.IsoDep
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberNfcScannerState(): NfcScannerState {
    val context = LocalContext.current
    val activity = context as? Activity

    var escuchando by remember { mutableStateOf(false) }
    var emitiendo by remember { mutableStateOf(false) }
    var payloadAEscribir by remember { mutableStateOf<String?>(null) }
    var ultimoTagLeido by remember { mutableStateOf<String?>(null) }
    var tagEscritoConExito by remember { mutableStateOf(false) }
    var errorHardware by remember { mutableStateOf<String?>(null) }
    var ignorarHasta by remember { mutableStateOf(0L) }

    // Asegura detener la emisión HCE si el usuario abandona la pantalla
    DisposableEffect(Unit) {
        onDispose {
            MasterNfcEmulationService.payloadActivo = null
        }
    }

    DisposableEffect(escuchando, payloadAEscribir, activity) {
        val adapter = activity?.let { NfcAdapter.getDefaultAdapter(it) }
        if (!escuchando || activity == null || adapter == null || !adapter.isEnabled) {
            return@DisposableEffect onDispose {}
        }

        val callback = NfcAdapter.ReaderCallback { tag ->
            // Evita procesar el mismo tag dos veces seguidas o leerlo justo tras escribirlo
            if (System.currentTimeMillis() < ignorarHasta) return@ReaderCallback

            val textoEscribir = payloadAEscribir
            if (textoEscribir != null) {
                // MODO ESCRITURA EN TAG FÍSICO (con apertura automática de la app)
                val mimeRecord = NdefRecord.createMime(
                    "application/vnd.dndquedamos.nfc",
                    textoEscribir.encodeToByteArray()
                )
                // El AAR hace que Android abra esta app al acercar el tag
                val aarRecord = NdefRecord.createApplicationRecord(context.packageName)
                val mensaje = NdefMessage(arrayOf(mimeRecord, aarRecord))
                try {
                    val ndef = Ndef.get(tag)
                    val ok = if (ndef != null) {
                        ndef.connect()
                        val writable = ndef.isWritable && ndef.maxSize >= mensaje.toByteArray().size
                        if (writable) ndef.writeNdefMessage(mensaje)
                        ndef.close()
                        writable
                    } else {
                        val formatable = NdefFormatable.get(tag)
                        if (formatable != null) {
                            formatable.connect()
                            formatable.format(mensaje)
                            formatable.close()
                            true
                        } else false
                    }
                    activity.runOnUiThread {
                        if (ok) {
                            val bloqueo = System.currentTimeMillis() + 3000L
                            ignorarHasta = bloqueo
                            NfcIntentHolder.ignorarIntentsHasta = bloqueo

                            tagEscritoConExito = true
                            payloadAEscribir = null
                            escuchando = false // Detiene el lector para no leer lo recién grabado
                        } else {
                            errorHardware = "El tag no es escribible o no tiene espacio suficiente."
                        }
                    }
                } catch (e: Exception) {
                    activity.runOnUiThread {
                        errorHardware = e.message ?: "Error al escribir el tag NFC."
                    }
                }
            } else {
                // MODO LECTURA (TAG FÍSICO NDEF O MÓVIL EMITIENDO POR HCE)
                try {
                    val ndef = Ndef.get(tag)
                    val texto: String? = if (ndef != null) {
                        ndef.connect()
                        val record = ndef.ndefMessage?.records?.firstOrNull()
                        ndef.close()
                        record?.let { r ->
                            val p = r.payload
                            if (r.tnf == NdefRecord.TNF_WELL_KNOWN &&
                                r.type.contentEquals(NdefRecord.RTD_TEXT) &&
                                p.isNotEmpty()
                            ) {
                                // Registro de texto NDEF: el primer byte indica la longitud del código de idioma, que se descarta
                                val langLen = p[0].toInt() and 0x3F
                                p.decodeToString(startIndex = 1 + langLen)
                            } else {
                                p.decodeToString()
                            }
                        }
                    } else {
                        // Sin NDEF puede ser un móvil emitiendo por HCE: se selecciona nuestro AID y se espera un 90 00 (OK)
                        val isoDep = IsoDep.get(tag)
                        if (isoDep != null) {
                            isoDep.connect()
                            val selectCmd = byteArrayOf(
                                0x00, 0xA4.toByte(), 0x04, 0x00, 0x05,
                                0xF2.toByte(), 0x22, 0x22, 0x22, 0x22
                            )
                            val resp = isoDep.transceive(selectCmd)
                            isoDep.close()
                            if (resp.size > 2 &&
                                resp[resp.size - 2] == 0x90.toByte() &&
                                resp[resp.size - 1] == 0x00.toByte()
                            ) {
                                resp.copyOfRange(0, resp.size - 2).decodeToString()
                            } else null
                        } else null
                    }

                    activity.runOnUiThread {
                        if (!texto.isNullOrBlank()) {
                            val bloqueo = System.currentTimeMillis() + 3000L
                            ignorarHasta = bloqueo
                            NfcIntentHolder.ignorarIntentsHasta = bloqueo

                            ultimoTagLeido = texto
                        } else {
                            errorHardware = "El tag NFC está vacío o no tiene formato válido."
                        }
                    }

                } catch (e: Exception) {
                    activity.runOnUiThread {
                        errorHardware = e.message ?: "Error al leer el tag NFC."
                    }
                }
            }
        }

        val flags = NfcAdapter.FLAG_READER_NFC_A or
                NfcAdapter.FLAG_READER_NFC_B or
                NfcAdapter.FLAG_READER_NFC_F or
                NfcAdapter.FLAG_READER_NFC_V
        adapter.enableReaderMode(activity, callback, flags, null)

        onDispose {
            adapter.disableReaderMode(activity)
        }
    }

    return remember(escuchando, emitiendo, ultimoTagLeido, tagEscritoConExito, errorHardware) {
        object : NfcScannerState {
            override val escuchando: Boolean get() = escuchando
            override val emitiendo: Boolean get() = emitiendo
            override val ultimoTagLeido: String? get() = ultimoTagLeido
            override val tagEscritoConExito: Boolean get() = tagEscritoConExito
            override val errorHardware: String? get() = errorHardware

            override fun iniciarLectura() {
                MasterNfcEmulationService.payloadActivo = null
                emitiendo = false
                ultimoTagLeido = null
                tagEscritoConExito = false
                errorHardware = null
                payloadAEscribir = null
                escuchando = true
            }

            override fun iniciarEscritura(payload: String) {
                MasterNfcEmulationService.payloadActivo = null
                emitiendo = false
                ultimoTagLeido = null
                tagEscritoConExito = false
                errorHardware = null
                payloadAEscribir = payload
                escuchando = true
            }

            override fun iniciarEmision(payload: String) {
                escuchando = false
                payloadAEscribir = null
                ultimoTagLeido = null
                tagEscritoConExito = false
                errorHardware = null
                MasterNfcEmulationService.payloadActivo = payload
                emitiendo = true
            }

            override fun detener() {
                escuchando = false
                emitiendo = false
                payloadAEscribir = null
                MasterNfcEmulationService.payloadActivo = null
            }

            override fun limpiarEstado() {
                ultimoTagLeido = null
                tagEscritoConExito = false
                errorHardware = null
            }
        }
    }
}