package com.haardik.crisisbridge.ui.sos

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.haardik.crisisbridge.mesh.MeshController

class SosViewModelFactory(
    private val application: Application,
    private val meshController: MeshController
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SosViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SosViewModel(application, meshController) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
