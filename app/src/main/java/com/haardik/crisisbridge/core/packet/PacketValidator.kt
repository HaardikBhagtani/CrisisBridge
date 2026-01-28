package com.haardik.crisisbridge.core.packet

/**
 * Validates packets before they enter the mesh pipeline.
 */
object PacketValidator {

    /**
     * Performs structural and semantic validation.
     */
    fun isValid(packet: Packet): Boolean {
        if (packet.packetId.isBlank()) return false
        if (packet.originId.isBlank()) return false
        if (packet.ttl <= 0) return false
        if (packet.payload.isBlank()) return false

        return true
    }
}