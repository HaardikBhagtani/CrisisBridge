package com.haardik.crisisbridge.ui.status

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.haardik.crisisbridge.core.packet.Packet
import com.haardik.crisisbridge.core.packet.PacketType
import com.haardik.crisisbridge.core.packet.Priority
import com.haardik.crisisbridge.data.DeviceInfoProvider
import com.haardik.crisisbridge.mesh.ServiceLocator

class StatusViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val deviceInfoProvider = DeviceInfoProvider(appContext)

    // ---- UI State ----
    val selectedStatus = MutableLiveData("I_AM_SAFE")
    val sendState = MutableLiveData<StatusSendState>(StatusSendState.IDLE)

    /**
     * Sends a LOW-priority status update into the mesh.
     * These packets are allowed to be dropped.
     */
    fun sendStatus() {
        sendState.postValue(StatusSendState.SENDING)

        val payloadJson = buildString {
            append("{")
            append("\"status\":\"${selectedStatus.value}\"")
            append("}")
        }

        val packet = Packet(
            originId = deviceInfoProvider.getDeviceId(),
            type = PacketType.STATUS,
            priority = Priority.LOW,
            ttl = 3, // intentionally small
            payload = payloadJson
        )

        ServiceLocator.meshController.injectLocalPacket(packet)
        sendState.postValue(StatusSendState.SENT)
    }
}

enum class StatusSendState {
    IDLE,
    SENDING,
    SENT
}
