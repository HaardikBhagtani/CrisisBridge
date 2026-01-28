package com.haardik.crisisbridge.core.ttl

import com.haardik.crisisbridge.core.packet.Packet

/**
 * Handles TTL decrement and expiry checks.
 * This class is stateless by design.
 */
object TtlManager {

    /**
     * Decrements TTL for a packet when it is relayed.
     * Returns false if packet should be dropped after decrement.
     */
    fun decrement(packet: Packet): Boolean {
        packet.ttl -= 1
        return packet.ttl > 0
    }

    /**
     * Checks if the packet is expired either by TTL or time.
     */
    fun isExpired(packet: Packet, now: Long): Boolean {
        return packet.isExpired(now)
    }
}
