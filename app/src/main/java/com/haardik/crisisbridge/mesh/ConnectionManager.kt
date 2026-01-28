package com.haardik.crisisbridge.mesh

import android.util.Log
import com.google.android.gms.nearby.connection.*
import com.haardik.crisisbridge.util.Logger

/**
 * Handles connection lifecycle and payload transmission.
 */
class ConnectionManager(
    private val nearbyService: NearbyService,
    private val onPayloadReceived: (ByteArray) -> Unit
) {

    private val connectionsClient = nearbyService.connectionsClient

    private val connectedEndpoints = mutableSetOf<String>()

    val connectionLifecycleCallback =
        object : ConnectionLifecycleCallback() {

            override fun onConnectionInitiated(
                endpointId: String,
                connectionInfo: ConnectionInfo
            ) {
                Logger.connection("Connection initiated: " +
                        endpointId
                )
                connectionsClient.acceptConnection(
                    endpointId,
                    payloadCallback
                )
            }

            override fun onConnectionResult(
                endpointId: String,
                result: ConnectionResolution
            ) {
                if (result.status.isSuccess) {
                    connectedEndpoints.add(endpointId)
                    Logger.connection("Connected to $endpointId")
                } else {
                    Logger.connection("Connection failed: $endpointId")
                }
            }

            override fun onDisconnected(endpointId: String) {
                connectedEndpoints.remove(endpointId)
                Logger.connection("Disconnected: $endpointId")
            }
        }

    private val payloadCallback =
        object : PayloadCallback() {

            override fun onPayloadReceived(
                endpointId: String,
                payload: Payload
            ) {
                payload.asBytes()?.let {
                    Logger.connection("Received payload from $endpointId")
                    onPayloadReceived(it)
                }
            }

            override fun onPayloadTransferUpdate(
                endpointId: String,
                update: PayloadTransferUpdate
            ) {
                // Not needed for small packets
            }
        }

    fun sendPayload(bytes: ByteArray) {
        val payload = Payload.fromBytes(bytes)
        connectedEndpoints.forEach { endpointId ->
            connectionsClient.sendPayload(endpointId, payload)
        }
    }

    fun disconnectAll() {
        connectedEndpoints.forEach {
            connectionsClient.disconnectFromEndpoint(it)
        }
        connectedEndpoints.clear()
    }
}
