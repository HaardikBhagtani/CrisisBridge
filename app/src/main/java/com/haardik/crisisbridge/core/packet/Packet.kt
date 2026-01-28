package com.haardik.crisisbridge.core.packet

import java.util.UUID

/**
 * Represents a unit of data propagated in the mesh network.
 */
data class Packet(
    val packetId: String = UUID.randomUUID().toString(),
    val originId: String,              // Device that created the packet
    val type: PacketType,              // SOS / STATUS
    val priority: Priority,            // Triage priority
    var ttl: Int,                      // Hop-based TTL
    val createdAt: Long = System.currentTimeMillis(),
    val payload: String                // JSON string payload
) {

    /**
     * Determines whether the packet is expired.
     * Expiry is based on TTL or age.
     */
    fun isExpired(
        now: Long,
        maxAgeMs: Long = MAX_PACKET_AGE_MS
    ): Boolean {
        if (ttl <= 0) return true
        if (now - createdAt > maxAgeMs) return true
        return false
    }

    companion object {
        const val MAX_PACKET_AGE_MS = 120_000L // 2 minutes
    }
}
