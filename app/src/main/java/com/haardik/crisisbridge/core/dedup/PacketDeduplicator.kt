package com.haardik.crisisbridge.core.dedup

import java.util.LinkedHashMap

/**
 * Tracks recently seen packets to prevent duplicate processing.
 */
class PacketDeduplicator(
    private val maxSize: Int = 500
) {

    private val seenPackets =
        object : LinkedHashMap<String, Boolean>(maxSize, 0.75f, true) {
            override fun removeEldestEntry(
                eldest: MutableMap.MutableEntry<String, Boolean>
            ): Boolean {
                return size > maxSize
            }
        }

    /**
     * Returns true if packet was already seen.
     * Otherwise marks it as seen and returns false.
     */
    @Synchronized
    fun isDuplicate(packetId: String): Boolean {
        if (seenPackets.containsKey(packetId)) {
            return true
        }
        seenPackets[packetId] = true
        return false
    }
}
