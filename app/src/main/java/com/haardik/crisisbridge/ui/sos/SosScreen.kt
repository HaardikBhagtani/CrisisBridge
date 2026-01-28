package com.haardik.crisisbridge.ui.sos

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.app.Application
import com.haardik.crisisbridge.mesh.ServiceLocator
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext

@Composable
fun SosScreen() {

    val context = LocalContext.current
    val application = context.applicationContext as Application

    if (!ServiceLocator.isMeshInitialized) {
        Text(
            "Start the mesh network before sending SOS",
            color = MaterialTheme.colorScheme.error
        )
        return
    }
    val meshController = ServiceLocator.meshController

    val viewModel: SosViewModel = viewModel(
        factory = SosViewModelFactory(
            application = application,
            meshController = meshController
        )
    )

    SosScreenContent(viewModel)
}

@Composable
fun SosScreenContent(viewModel: SosViewModel = viewModel()) {

    val medicalCode by viewModel.selectedMedicalCode.observeAsState("BLEEDING")
    val status by viewModel.sosStatus.observeAsState(SosStatus.IDLE)

    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "🚨 SEND SOS",
                style = MaterialTheme.typography.headlineMedium
            )

            Divider()

            Text("Select Medical Emergency")

            MedicalCodeSelector(
                selected = medicalCode,
                onSelect = { viewModel.selectedMedicalCode.postValue(it) }
            )

            Divider()

            Button(
                onClick = { viewModel.sendSos() },
                enabled = status != SosStatus.LOCATING,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    when (status) {
                        SosStatus.IDLE -> "SEND SOS"
                        SosStatus.LOCATING -> "LOCATING..."
                        SosStatus.SENT -> "SOS SENT"
                    }
                )
            }

            if (status == SosStatus.SENT) {
                Text(
                    text = "SOS injected into mesh network.",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun MedicalCodeSelector(
    selected: String,
    onSelect: (String) -> Unit
) {
    val options = listOf(
        "BLEEDING",
        "BREATHING",
        "CARDIAC",
        "OTHER"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { code ->
            Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selected == code,
                    onClick = { onSelect(code) }
                )
                Text(code)
            }
        }
    }
}
