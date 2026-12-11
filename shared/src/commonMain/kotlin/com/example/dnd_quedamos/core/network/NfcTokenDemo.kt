package com.example.dnd_quedamos.core.network

import okio.ByteString.Companion.encodeUtf8

/** Token NFC del servidor falso: HMAC-SHA256, igual que server/src/utils/nfcToken.ts. */
internal object NfcTokenDemo {
    // Clave secreta simulada del servidor falso
    private const val FAKE_NFC_SECRET = "clave-secreta-fake-server-dnd-2026"

    fun generar(eventoId: Int, masterId: Int): String {
        val mensaje = "evento:$eventoId:master:$masterId".encodeUtf8()
        val key = FAKE_NFC_SECRET.encodeUtf8()
        return mensaje.hmacSha256(key).hex()
    }

    fun validar(tokenRecibido: String, eventoId: Int, masterId: Int): Boolean {
        val esperado = generar(eventoId, masterId)
        return tokenRecibido.equals(esperado, ignoreCase = true)
    }
}