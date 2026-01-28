package com.haardik.crisisbridge.core.scheduler

import com.haardik.crisisbridge.core.packet.Packet
import com.haardik.crisisbridge.core.packet.Priority
import java.util.ArrayDeque

/**
 * Priority-based packet scheduler with drop logic.
 */
class PriorityScheduler(
    private val maxBufferSize: Int = 30
) {

    private val criticalQueue = ArrayDeque<Packet>()
    private val importantQueue = ArrayDeque<Packet>()
    private val lowQueue = ArrayDeque<Packet>()

    /**
     * Enqueues a packet and applies drop policy if buffer is full.
     * Returns true if packet was accepted.
     */
    @Synchronized
    fun enqueue(packet: Packet): Boolean {
        when (packet.priority) {
            Priority.CRITICAL -> criticalQueue.add(packet)
            Priority.IMPORTANT -> importantQueue.add(packet)
            Priority.LOW -> lowQueue.add(packet)
        }
        return enforceBufferLimit()
    }

    /**
     * Selects the next packet to forward.
     */
    @Synchronized
    fun next(): Packet? {
        return when {
            criticalQueue.isNotEmpty() -> criticalQueue.removeFirst()
            importantQueue.isNotEmpty() -> importantQueue.removeFirst()
            lowQueue.isNotEmpty() -> lowQueue.removeFirst()
            else -> null
        }
    }

    /**
     * Drops packets based on triage rules.
     */
    private fun enforceBufferLimit(): Boolean {
        val totalSize =
            criticalQueue.size +
                    importantQueue.size +
                    lowQueue.size

        if (totalSize <= maxBufferSize) return true

        return when {
            lowQueue.isNotEmpty() -> {
                lowQueue.removeFirst()
                true
            }
            importantQueue.isNotEmpty() -> {
                importantQueue.removeFirst()
                true
            }
            else -> {
                // Only CRITICAL packets left — preserve them
                false
            }
        }
    }

    /**
     * Clears all queues (used during shutdown).
     */
    @Synchronized
    fun clear() {
        criticalQueue.clear()
        importantQueue.clear()
        lowQueue.clear()
    }
}
