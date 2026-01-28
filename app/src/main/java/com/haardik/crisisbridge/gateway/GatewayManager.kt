package com.haardik.crisisbridge.gateway

import android.util.Log
import com.haardik.crisisbridge.core.packet.Packet
import com.haardik.crisisbridge.util.Logger
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Manages gateway state and gateway-specific behavior.
 */
class GatewayManager(
    private val uploader: GatewayUploader
) {

    private val gatewayEnabled = AtomicBoolean(false)

    /**
     * Enable or disable gateway mode manually.
     * (For demo & judge control)
     */
    fun setGatewayEnabled(enabled: Boolean) {
        gatewayEnabled.set(enabled)
        Logger.gateway("Gateway mode set to $enabled")
    }

    /**
     * Returns true if this device currently acts as a gateway.
     */
    fun isGateway(): Boolean {
        return gatewayEnabled.get()
    }

    /**
     * Handles SOS packets that reach the gateway.
     * This is a terminal operation — packet should NOT be forwarded further.
     */
    fun handleSos(packet: Packet) {
        Logger.gateway("Handling SOS packet ${packet.packetId}")
        uploader.uploadSos(packet)
    }
}
