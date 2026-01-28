package com.haardik.crisisbridge.mesh

import android.util.Log
import com.haardik.crisisbridge.core.dedup.PacketDeduplicator
import com.haardik.crisisbridge.core.packet.Packet
import com.haardik.crisisbridge.core.packet.PacketType
import com.haardik.crisisbridge.core.packet.PacketValidator
import com.haardik.crisisbridge.core.scheduler.PriorityScheduler
import com.haardik.crisisbridge.core.ttl.TtlManager
import com.haardik.crisisbridge.gateway.GatewayManager
import com.haardik.crisisbridge.util.Logger

/**
 * Central brain that connects core logic with mesh transport.
 */
class MeshController(
    private val connectionManager: ConnectionManager,
    private val gatewayManager: GatewayManager
) {

    private val deduplicator = PacketDeduplicator()
    private val scheduler = PriorityScheduler()

    private val payloadHandler = PayloadHandler { packet ->
        onPacketReceived(packet)
    }

    /**
     * Entry point for raw payloads coming from the mesh.
     */
    fun onRawPayloadReceived(bytes: ByteArray) {
        payloadHandler.handleIncomingPayload(bytes)
    }

    /**
     * Called when a new packet arrives (local or remote).
     */
    private fun onPacketReceived(packet: Packet) {
        val now = System.currentTimeMillis()

        // 1️⃣ Structural validation
        if (!PacketValidator.isValid(packet)) {
            log("INVALID PACKET DROPPED")
            return
        }

        // 2️⃣ De-duplication
        if (deduplicator.isDuplicate(packet.packetId)) {
            log("DUPLICATE DROPPED ${packet.packetId}")
            return
        }

        // 3️⃣ Expiry check
        if (TtlManager.isExpired(packet, now)) {
            log("EXPIRED DROPPED ${packet.packetId}")
            return
        }

        // 4️⃣ Gateway handling (before TTL decrement)
        if (gatewayManager.isGateway() && packet.type == PacketType.SOS) {
            gatewayManager.handleSos(packet)
            log("SOS DELIVERED TO GATEWAY")
            return
        }

        // 5️⃣ TTL decrement for relay
        if (!TtlManager.decrement(packet)) {
            log("TTL EXHAUSTED ${packet.packetId}")
            return
        }

        // 6️⃣ Enqueue into priority scheduler
        val accepted = scheduler.enqueue(packet)
        if (!accepted) {
            log("BUFFER FULL — PACKET REJECTED")
            return
        }

        // 7️⃣ Forward immediately
        forwardNext()
    }

    /**
     * Sends the highest-priority packet in the scheduler.
     */
    private fun forwardNext() {
        val packet = scheduler.next() ?: return
        val bytes = payloadHandler.prepareOutgoingPayload(packet)

        connectionManager.sendPayload(bytes)

        log("FORWARDED ${packet.type} TTL=${packet.ttl}")
    }

    /**
     * Injects a locally-created packet (e.g., SOS from UI).
     */
    fun injectLocalPacket(packet: Packet) {
        onPacketReceived(packet)
    }

    private fun log(message: String) {
        Logger.mesh(message)
    }
}
