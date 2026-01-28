package com.haardik.crisisbridge.gateway

import android.util.Log
import com.haardik.crisisbridge.core.packet.Packet
import com.haardik.crisisbridge.util.Logger

/**
 * Responsible for delivering SOS packets outside the mesh.
 * This implementation is intentionally simple for demo purposes.
 */
class GatewayUploader {

    /**
     * Uploads an SOS packet.
     * In demo mode, this is logged locally.
     */
    fun uploadSos(packet: Packet) {
        // Simulated upload
        Logger.gateway(
            """
            🚨 SOS RECEIVED 🚨
            Packet ID : ${packet.packetId}
            Origin    : ${packet.originId}
            Payload   : ${packet.payload}
            Timestamp : ${packet.createdAt}
            """.trimIndent()
        )

        // Future:
        // - HTTP POST
        // - Satellite uplink
        // - SMS / LoRa gateway
    }
}
