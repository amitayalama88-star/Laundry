package com.laundro.app.ui.driver

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.laundro.app.model.DriverComplianceState
import com.laundro.app.model.DriverJob
import com.laundro.app.model.DriverJobsUiState
import kotlinx.coroutines.delay

@Composable
fun DriverJobManagementScreen(
    state: DriverJobsUiState,
    onComplianceChanged: (DriverComplianceState) -> Unit,
    onAcceptJob: (DriverJob) -> Unit,
    onWeightVerified: (DriverJob, Boolean) -> Unit,
    onDoorWaitExpired: (DriverJob) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Driver workspace", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Text(
                if (state.isConnected) "Live dispatch connected" else "Reconnecting to dispatch",
                color = MaterialTheme.colorScheme.secondary
            )
        }

        item {
            ComplianceGateway(
                compliance = state.compliance,
                onComplianceChanged = onComplianceChanged
            )
        }

        item {
            Text("Dispatch pool", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }

        items(state.dispatchPool, key = { it.id }) { job ->
            DispatchJobCard(
                job = job,
                canAccept = state.compliance.canReceiveJobs,
                onAcceptJob = onAcceptJob
            )
        }

        item {
            Text("Accepted jobs", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }

        items(state.acceptedJobs, key = { it.id }) { job ->
            ActiveDriverJobCard(
                job = job,
                onWeightVerified = onWeightVerified,
                onDoorWaitExpired = onDoorWaitExpired
            )
        }
    }
}

@Composable
private fun ComplianceGateway(
    compliance: DriverComplianceState,
    onComplianceChanged: (DriverComplianceState) -> Unit
) {
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        capturedBitmap = bitmap
        onComplianceChanged(compliance.copy(governmentIdCaptured = bitmap != null, backgroundCheckBlocked = false))
    }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Compliance gateway", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Text(if (compliance.governmentIdCaptured) "Government ID captured" else "Government ID required")
                Spacer(Modifier.weight(1f))
                OutlinedButton(onClick = { cameraLauncher.launch(null) }) {
                    Text("Capture")
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Checkbox(
                    checked = compliance.luggageScaleAcknowledged,
                    onCheckedChange = { checked -> onComplianceChanged(compliance.copy(luggageScaleAcknowledged = checked)) }
                )
                Icon(Icons.Default.Scale, contentDescription = null)
                Text("I have a luggage scale")
            }
            Text(
                if (compliance.canReceiveJobs) "Eligible for live dispatch" else "Finish compliance to unlock dispatch",
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun DispatchJobCard(job: DriverJob, canAccept: Boolean, onAcceptJob: (DriverJob) -> Unit) {
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.LocalShipping, contentDescription = null)
                Text(job.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text(job.serviceWindow.label)
            Text("Pickup: ${job.pickupAddress}")
            Text("Drop-off: ${job.dropoffAddress}")
            Button(
                onClick = { onAcceptJob(job) },
                enabled = canAccept,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Accept job")
            }
        }
    }
}

@Composable
private fun ActiveDriverJobCard(
    job: DriverJob,
    onWeightVerified: (DriverJob, Boolean) -> Unit,
    onDoorWaitExpired: (DriverJob) -> Unit
) {
    var weightVerified by rememberSaveable(job.id.toString()) { mutableStateOf(job.actualWeightPounds != null) }
    var timerRunning by rememberSaveable(job.id.toString() + "-timer") { mutableStateOf(false) }
    var remainingSeconds by rememberSaveable(job.id.toString() + "-seconds") { mutableIntStateOf(600) }

    LaunchedEffect(timerRunning, remainingSeconds) {
        if (timerRunning && remainingSeconds > 0) {
            delay(1_000)
            remainingSeconds -= 1
        } else if (timerRunning && remainingSeconds == 0) {
            timerRunning = false
            onDoorWaitExpired(job)
        }
    }

    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(job.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Status: ${job.status.name.replace('_', ' ')}")
            Text("Route: ${job.pickupAddress} -> ${job.dropoffAddress}")

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Text("Weight verified under 20 lbs")
                Spacer(Modifier.weight(1f))
                Switch(
                    checked = weightVerified,
                    onCheckedChange = {
                        weightVerified = it
                        onWeightVerified(job, it)
                    }
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.Timer, contentDescription = null)
                Text("Door wait ${remainingSeconds / 60}:${(remainingSeconds % 60).toString().padStart(2, '0')}")
                Spacer(Modifier.weight(1f))
                OutlinedButton(
                    onClick = { timerRunning = !timerRunning },
                    enabled = !job.waitPenaltyApplied
                ) {
                    Text(if (timerRunning) "Pause" else "Start")
                }
            }

            if (job.waitPenaltyApplied) {
                Text("\$10 customer penalty posted as driver bonus", color = MaterialTheme.colorScheme.tertiary)
            }
        }
    }
}
