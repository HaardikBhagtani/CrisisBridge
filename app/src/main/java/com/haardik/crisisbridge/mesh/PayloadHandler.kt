package com.haardik.crisisbridge.mesh

import com.haardik.crisisbridge.core.packet.Packet
import com.haardik.crisisbridge.core.packet.PacketSerializer

/**
 * Handles conversion between raw payloads and Packet objects.
 */
class PayloadHandler(
    private val onPacketReceived: (Packet) -> Unit
) {

    /**
     * Called by ConnectionManager when raw bytes arrive.
     */
    fun handleIncomingPayload(bytes: ByteArray) {
        try {
            val packet = PacketSerializer.deserialize(bytes)
            onPacketReceived(packet)
        } catch (e: Exception) {
            // Malformed packet — drop silently
        }
    }

    /**
     * Serializes packet for transmission.
     */
    fun prepareOutgoingPayload(packet: Packet): ByteArray {
        return PacketSerializer.serialize(packet)
    }
}
