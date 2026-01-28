package com.haardik.crisisbridge.core.packet

/**
 * Packet priority levels.
 * Higher value = higher priority.
 */
enum class Priority(val level: Int) {
    LOW(1),          // Status updates, non-urgent
    IMPORTANT(2),    // Location, assistance requests
    CRITICAL(3)      // SOS, medical emergencies
}
