package com.haardik.crisisbridge.ui.home

import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {

    val isMeshRunning by viewModel.isMeshRunning.observeAsState(false)
    val battery by viewModel.batteryPercent.observeAsState(-1)
    val isGateway by viewModel.isGatewayEnabled.observeAsState(false)

    val context = LocalContext.current

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result ->
            val allGranted = result.values.all { it }
            if (allGranted) {
                viewModel.startMesh()
            }
        }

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
                text = "Crisis Bridge",
                style = MaterialTheme.typography.headlineMedium
            )

            Divider()

            Text(text = "Mesh Status: ${if (isMeshRunning) "🟢 ACTIVE" else "🔴 STOPPED"}")
            Text(text = "Battery: ${if (battery >= 0) "$battery%" else "Unknown"}")

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        val permissions = viewModel.requiredMeshPermissions()


                        val missing = permissions.any {
                            ContextCompat.checkSelfPermission(
                                context,
                                it
                            ) != PackageManager.PERMISSION_GRANTED
                        }

                        if (missing) {
                            permissionLauncher.launch(permissions)
                        } else {
                            viewModel.startMesh()
                        }
                    },
                    enabled = !isMeshRunning
                ) {
                    Text("Start Mesh")
                }


                Button(
                    onClick = { viewModel.stopMesh() },
                    enabled = isMeshRunning
                ) {
                    Text("Stop Mesh")
                }
            }

            Divider()

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Gateway Mode")
                Switch(
                    checked = isGateway,
                    onCheckedChange = { viewModel.toggleGateway(it) }
                )
            }

            Divider()

            Text(
                text = "This device can relay emergency packets for others.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
