package com.haardik.crisisbridge.core.packet

import com.google.gson.Gson

/**
 * Handles serialization and deserialization of packets.
 */
object PacketSerializer {

    private val gson = Gson()

    fun serialize(packet: Packet): ByteArray {
        return gson.toJson(packet)
            .toByteArray(Charsets.UTF_8)
    }

    fun deserialize(bytes: ByteArray): Packet {
        val json = String(bytes, Charsets.UTF_8)
        return gson.fromJson(json, Packet::class.java)
    }
}
