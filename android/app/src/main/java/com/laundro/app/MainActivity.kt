package com.laundro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.laundro.app.model.Persona
import com.laundro.app.ui.customer.CustomerTrackingScreen
import com.laundro.app.ui.driver.DriverJobManagementScreen
import com.laundro.app.ui.theme.LaundroTheme
import com.laundro.app.viewmodel.CustomerViewModel
import com.laundro.app.viewmodel.DriverViewModel

class MainActivity : ComponentActivity() {
    private val customerViewModel: CustomerViewModel by viewModels()
    private val driverViewModel: DriverViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LaundroTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    LaundroApp(customerViewModel, driverViewModel)
                }
            }
        }
    }
}

@Composable
private fun LaundroApp(customerViewModel: CustomerViewModel, driverViewModel: DriverViewModel) {
    var persona by remember { mutableStateOf(Persona.CUSTOMER) }

    Column {
        PersonaSwitcher(persona = persona, onPersonaChanged = { persona = it })

        when (persona) {
            Persona.CUSTOMER -> CustomerTrackingScreen(
                state = customerViewModel.uiState,
                onWindowSelected = customerViewModel::selectWindow,
                onTierSelected = customerViewModel::selectTier,
                onSubmitOrder = customerViewModel::submitOrder,
                modifier = Modifier.weight(1f)
            )

            Persona.DRIVER -> DriverJobManagementScreen(
                state = driverViewModel.uiState,
                onComplianceChanged = driverViewModel::updateCompliance,
                onAcceptJob = driverViewModel::acceptJob,
                onWeightVerified = driverViewModel::verifyWeight,
                onDoorWaitExpired = driverViewModel::expireDoorWait,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PersonaSwitcher(persona: Persona, onPersonaChanged: (Persona) -> Unit) {
    Row(Modifier.padding(16.dp)) {
        Persona.entries.forEach { option ->
            val selected = option == persona
            val action = { onPersonaChanged(option) }
            if (selected) {
                Button(onClick = action, modifier = Modifier.padding(end = 8.dp)) {
                    Text(option.name.lowercase().replaceFirstChar { it.titlecase() })
                }
            } else {
                OutlinedButton(onClick = action, modifier = Modifier.padding(end = 8.dp)) {
                    Text(option.name.lowercase().replaceFirstChar { it.titlecase() })
                }
            }
        }
    }
}
