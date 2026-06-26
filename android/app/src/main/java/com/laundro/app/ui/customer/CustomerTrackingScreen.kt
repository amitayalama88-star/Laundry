package com.laundro.app.ui.customer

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.laundro.app.model.CustomerTrackingUiState
import com.laundro.app.model.LifecycleStatus
import com.laundro.app.model.OperationalWindow
import com.laundro.app.model.ServiceTier
import java.time.format.DateTimeFormatter

@Composable
fun CustomerTrackingScreen(
    state: CustomerTrackingUiState,
    onWindowSelected: (OperationalWindow) -> Unit,
    onTierSelected: (ServiceTier) -> Unit,
    onSubmitOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Laundro", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Text("Real-time laundry pickup and delivery", color = MaterialTheme.colorScheme.secondary)
        }

        item {
            OperationalBoundaryCard(state)
        }

        item {
            OrderConfigurator(
                state = state,
                onWindowSelected = onWindowSelected,
                onTierSelected = onTierSelected,
                onSubmitOrder = onSubmitOrder
            )
        }

        item {
            Text("Live tracking", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }

        items(LifecycleStatus.entries.filter { it != LifecycleStatus.CANCELLED }) { status ->
            val event = state.timeline.lastOrNull { it.status == status }
            TimelineRow(
                status = status,
                message = event?.message ?: "Waiting for ${status.name.lowercase().replace('_', ' ')}",
                completed = event != null
            )
        }
    }
}

@Composable
private fun OperationalBoundaryCard(state: CustomerTrackingUiState) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Strict order rules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("20 lbs maximum per order. Drivers must verify the bag weight on site.")
            Text("Submit before 10:00 PM the night before service.")
            Text("Selected date: ${state.selectedDate.format(DateTimeFormatter.ISO_DATE)}")
        }
    }
}

@Composable
private fun OrderConfigurator(
    state: CustomerTrackingUiState,
    onWindowSelected: (OperationalWindow) -> Unit,
    onTierSelected: (ServiceTier) -> Unit,
    onSubmitOrder: () -> Unit
) {
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Create order", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)

            Text("Window", style = MaterialTheme.typography.labelLarge)
            OperationalWindow.entries.forEach { window ->
                ChoiceRow(
                    label = window.label,
                    selected = state.selectedWindow == window,
                    onClick = { onWindowSelected(window) }
                )
            }

            Text("Service tier", style = MaterialTheme.typography.labelLarge)
            ServiceTier.entries.forEach { tier ->
                ChoiceRow(
                    label = "${tier.label} - \$${tier.priceCents / 100}",
                    selected = state.selectedTier == tier,
                    onClick = { onTierSelected(tier) }
                )
            }

            Button(onClick = onSubmitOrder, modifier = Modifier.fillMaxWidth()) {
                Text("Request pickup")
            }
        }
    }
}

@Composable
private fun ChoiceRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val icon = if (selected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked
    val container = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface

    Surface(
        onClick = onClick,
        color = container,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = if (selected) 2.dp else 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null)
            Text(label)
        }
    }
}

@Composable
private fun TimelineRow(status: LifecycleStatus, message: String, completed: Boolean) {
    Card(colors = CardDefaults.cardColors(containerColor = if (completed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
            )
            Column {
                Text(status.name.replace('_', ' '), fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text(message, color = MaterialTheme.colorScheme.secondary)
            }
            Spacer(Modifier.weight(1f))
            AssistChip(onClick = {}, label = { Text(if (completed) "Synced" else "Pending") })
        }
    }
}
