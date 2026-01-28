package com.haardik.crisisbridge.mesh

import android.content.Context
import android.os.Build
import com.haardik.crisisbridge.gateway.GatewayManager
import com.haardik.crisisbridge.gateway.GatewayUploader
import com.haardik.crisisbridge.util.Constants

/**
 * Simple service locator for shared core instances.
 * Avoids duplicate MeshController creation.
 */
object ServiceLocator {

    private var initialized = false

    lateinit var nearbyService: NearbyService
        private set

    lateinit var connectionManager: ConnectionManager
        private set

    lateinit var meshController: MeshController
        private set

    lateinit var gatewayManager: GatewayManager
        private set

    lateinit var discoveryManager: DiscoveryManager
        private set

    val isMeshInitialized: Boolean
        get() = ::meshController.isInitialized

    fun init(context: Context) {
        if (initialized) return

        nearbyService = NearbyService(context.applicationContext)

        gatewayManager = GatewayManager(GatewayUploader())

        connectionManager = ConnectionManager(
            nearbyService = nearbyService,
            onPayloadReceived = { bytes ->
                meshController.onRawPayloadReceived(bytes)
            }
        )

        meshController = MeshController(
            connectionManager = connectionManager,
            gatewayManager = gatewayManager
        )

        discoveryManager = DiscoveryManager(
            nearbyService = nearbyService,
            serviceId = Constants.SERVICE_ID,
            deviceName = Build.MODEL,
            connectionManager = connectionManager
        )

        // Start mesh
        discoveryManager.startAdvertising(endpointInfo = Build.MODEL)
        discoveryManager.startDiscovery()

        initialized = true
    }

    fun destroy(context: Context) {
        if (!initialized) return

        discoveryManager.stop()
        nearbyService.stopAll()

        initialized = false
    }
}
