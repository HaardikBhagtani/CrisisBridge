package com.haardik.crisisbridge.mesh

import android.content.Context
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.ConnectionsClient

/**
 * Entry point for Nearby Connections.
 * Owns the ConnectionsClient.
 */
class NearbyService(context: Context) {

    val connectionsClient: ConnectionsClient =
        Nearby.getConnectionsClient(context.applicationContext)

    fun stopAll() {
        connectionsClient.stopAdvertising()
        connectionsClient.stopDiscovery()
        connectionsClient.stopAllEndpoints()
    }
}
