package com.haardik.crisisbridge.ui.status

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.viewmodel.compose.viewModel


@Composable
fun StatusScreen(viewModel: StatusViewModel = viewModel()) {

    val selectedStatus by viewModel.selectedStatus.observeAsState("I_AM_SAFE")
    val sendState by viewModel.sendState.observeAsState(StatusSendState.IDLE)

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
                text = "Status Update",
                style = MaterialTheme.typography.headlineMedium
            )

            Divider()

            Text("Select Status")

            StatusSelector(
                selected = selectedStatus,
                onSelect = { viewModel.selectedStatus.postValue(it) }
            )

            Divider()

            Button(
                onClick = { viewModel.sendStatus() },
                enabled = sendState != StatusSendState.SENDING,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    when (sendState) {
                        StatusSendState.IDLE -> "SEND STATUS"
                        StatusSendState.SENDING -> "SENDING..."
                        StatusSendState.SENT -> "STATUS SENT"
                    }
                )
            }

            if (sendState == StatusSendState.SENT) {
                Text(
                    text = "Status injected into mesh (may be dropped).",
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun StatusSelector(
    selected: String,
    onSelect: (String) -> Unit
) {
    val options = listOf(
        "I_AM_SAFE",
        "NEED_FOOD",
        "NEED_WATER",
        "NEED_SHELTER"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { status ->
            Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selected == status,
                    onClick = { onSelect(status) }
                )
                Text(status)
            }
        }
    }
}
