package com.haardik.crisisbridge.ui.home

import android.app.Application
import android.content.Intent
import android.Manifest
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.haardik.crisisbridge.data.BatteryMonitor
import com.haardik.crisisbridge.gateway.GatewayManager
import com.haardik.crisisbridge.gateway.GatewayUploader
import com.haardik.crisisbridge.service.MeshForegroundService
import androidx.core.app.ActivityCompat.requestPermissions

class HomeViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val appContext = application.applicationContext

    private val batteryMonitor = BatteryMonitor(appContext)

    // ---- UI State ----
    val isMeshRunning = MutableLiveData(false)
    val batteryPercent = MutableLiveData<Int>()
    val isGatewayEnabled = MutableLiveData(false)

    // Gateway manager (shared instance for demo)
    private val gatewayManager =
        GatewayManager(GatewayUploader())

    init {
        refreshBattery()
    }

    fun requiredMeshPermissions(): Array<String> {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                arrayOf(
                    Manifest.permission.NEARBY_WIFI_DEVICES,
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            }
            else -> {
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.BLUETOOTH,
                    Manifest.permission.BLUETOOTH_ADMIN

                )
            }
        }
    }


    fun startMesh() {
        val intent = Intent(appContext, MeshForegroundService::class.java)
        appContext.startForegroundService(intent)
        isMeshRunning.postValue(true)
    }

    fun stopMesh() {
        val intent = Intent(appContext, MeshForegroundService::class.java)
        appContext.stopService(intent)
        isMeshRunning.postValue(false)
    }

    fun toggleGateway(enabled: Boolean) {
        gatewayManager.setGatewayEnabled(enabled)
        isGatewayEnabled.postValue(enabled)
    }

    fun refreshBattery() {
        batteryPercent.postValue(
            batteryMonitor.getBatteryPercentage()
        )
    }
}
