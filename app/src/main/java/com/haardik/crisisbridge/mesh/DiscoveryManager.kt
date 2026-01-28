package com.haardik.crisisbridge.mesh

import android.util.Log
import com.google.android.gms.nearby.connection.*
import com.haardik.crisisbridge.util.Logger

/**
 * Manages BLE discovery and advertising.
 */
class DiscoveryManager(
    private val nearbyService: NearbyService,
    private val serviceId: String,
    private val deviceName: String,
    private val connectionManager: ConnectionManager
) {

    private val connectionsClient = nearbyService.connectionsClient

    fun startAdvertising(endpointInfo: String) {
        val options = AdvertisingOptions.Builder()
            .setStrategy(Strategy.P2P_CLUSTER)
            .build()

        connectionsClient.startAdvertising(
            endpointInfo,
            serviceId,
            connectionManager.connectionLifecycleCallback,
            options
        ).addOnSuccessListener {
            Logger.discovery("Advertising started")
        }.addOnFailureListener {
            Logger.discovery("Advertising failed")
        }
    }

    fun startDiscovery() {
        val options = DiscoveryOptions.Builder()
            .setStrategy(Strategy.P2P_CLUSTER)
            .build()

        connectionsClient.startDiscovery(
            serviceId,
            endpointDiscoveryCallback,
            options
        ).addOnSuccessListener {
            Logger.discovery("Discovery started")
        }.addOnFailureListener {
            Logger.discovery("Discovery failed")
        }
    }

    fun stop() {
        connectionsClient.stopAdvertising()
        connectionsClient.stopDiscovery()
    }

    private val endpointDiscoveryCallback =
        object : EndpointDiscoveryCallback() {

            override fun onEndpointFound(
                endpointId: String,
                info: DiscoveredEndpointInfo
            ) {
                Logger.discovery("Endpoint found: $endpointId")

                connectionsClient.requestConnection(
                    deviceName,
                    endpointId,
                    connectionManager.connectionLifecycleCallback
                )
            }

            override fun onEndpointLost(endpointId: String) {
                Logger.discovery("Endpoint lost: $endpointId")
            }
        }
}
