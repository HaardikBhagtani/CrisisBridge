package com.haardik.crisisbridge.ui.sos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.haardik.crisisbridge.core.packet.Packet
import com.haardik.crisisbridge.core.packet.PacketType
import com.haardik.crisisbridge.core.packet.Priority
import com.haardik.crisisbridge.data.DeviceInfoProvider
import com.haardik.crisisbridge.data.LocationProvider
import com.haardik.crisisbridge.mesh.MeshController

class SosViewModel(
    application: Application,
    private val meshController: MeshController
) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val deviceInfoProvider = DeviceInfoProvider(appContext)
    private val locationProvider = LocationProvider(appContext)

    // ---- UI State ----
    val selectedMedicalCode = MutableLiveData("BLEEDING")
    val sosStatus = MutableLiveData<SosStatus>(SosStatus.IDLE)

    /**
     * Creates and injects a CRITICAL SOS packet.
     */
    fun sendSos() {
        sosStatus.postValue(SosStatus.LOCATING)

        locationProvider.requestSingleUpdate { location ->
            val payloadJson = buildString {
                append("{")
                append("\"medical_code\":\"${selectedMedicalCode.value}\",")
                if (location != null) {
                    append("\"lat\":${location.latitude},")
                    append("\"lon\":${location.longitude}")
                } else {
                    append("\"lat\":null,\"lon\":null")
                }
                append("}")
            }

            val packet = Packet(
                originId = deviceInfoProvider.getDeviceId(),
                type = PacketType.SOS,
                priority = Priority.CRITICAL,
                ttl = 5,
                payload = payloadJson
            )

            meshController.injectLocalPacket(packet)
            sosStatus.postValue(SosStatus.SENT)
        }
    }
}

enum class SosStatus {
    IDLE,
    LOCATING,
    SENT
}
