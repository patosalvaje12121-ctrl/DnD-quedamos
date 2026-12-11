package com.example.dnd_quedamos.features.NFC.ui

import android.nfc.cardemulation.HostApduService
import android.os.Bundle

/** Emulación de tarjeta (HCE): el móvil del máster actúa como un tag NFC y entrega "eventoId:token". */
class MasterNfcEmulationService : HostApduService() {

    companion object {
        // Comando ISO 7816-4 SELECT AID para F222222222
        private val SELECT_APDU = byteArrayOf(
            0x00, 0xA4.toByte(), 0x04, 0x00, 0x05,
            0xF2.toByte(), 0x22, 0x22, 0x22, 0x22
        )
        private val SW_OK = byteArrayOf(0x90.toByte(), 0x00)
        private val SW_NOT_READY = byteArrayOf(0x6A, 0x82.toByte())

        @Volatile
        var payloadActivo: String? = null
    }

    override fun processCommandApdu(commandApdu: ByteArray?, extras: Bundle?): ByteArray {
        if (commandApdu == null) return SW_NOT_READY

        // Si el móvil del jugador envía el SELECT de nuestro AID
        if (commandApdu.size >= SELECT_APDU.size &&
            commandApdu.sliceArray(0 until SELECT_APDU.size).contentEquals(SELECT_APDU)
        ) {
            val payload = payloadActivo ?: return SW_NOT_READY
            // Devolvemos los bytes UTF-8 de "eventoId:token" + código 90 00 (OK)
            return payload.encodeToByteArray() + SW_OK
        }

        return SW_NOT_READY
    }

    override fun onDeactivated(reason: Int) {
        // Se ejecuta cuando los móviles se separan; no borramos payloadActivo para que
        // varios jugadores puedan validar seguidos sin que el máster tenga que reactivarlo.
    }
}