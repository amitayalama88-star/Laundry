package com.laundro.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.laundro.app.data.LaundroApiClient
import com.laundro.app.model.CustomerTrackingUiState
import com.laundro.app.model.LifecycleStatus
import com.laundro.app.model.OperationalWindow
import com.laundro.app.model.OrderTimelineEvent
import com.laundro.app.model.ServiceTier
import com.laundro.app.realtime.LaundroRealtimeClient
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class CustomerViewModel(
    private val customerId: UUID = UUID.fromString("11111111-1111-4111-8111-111111111111"),
    private val apiClient: LaundroApiClient = LaundroApiClient(),
    private val realtimeClient: LaundroRealtimeClient = LaundroRealtimeClient("ws://10.0.2.2:8081")
) : ViewModel() {
    var uiState by mutableStateOf(
        CustomerTrackingUiState(
            customerId = customerId,
            selectedDate = LocalDate.now().plusDays(2),
            selectedWindow = OperationalWindow.MORNING_PICKUP,
            selectedTier = ServiceTier.WASH_AND_FOLD,
            activeOrderId = null,
            timeline = emptyList(),
            isConnected = false
        )
    )
        private set

    init {
        connectRealtime()
    }

    fun selectWindow(window: OperationalWindow) {
        uiState = uiState.copy(selectedWindow = window)
    }

    fun selectTier(tier: ServiceTier) {
        uiState = uiState.copy(selectedTier = tier)
    }

    fun submitOrder(serviceRegion: String = "Queens") {
        viewModelScope.launch {
            runCatching {
                apiClient.createOrder(
                    customerId = customerId,
                    serviceRegion = serviceRegion,
                    serviceTier = uiState.selectedTier,
                    operationalWindow = uiState.selectedWindow,
                    serviceDate = uiState.selectedDate
                )
            }.onSuccess { order ->
                uiState = uiState.copy(
                    activeOrderId = order.id,
                    timeline = listOf(
                        OrderTimelineEvent(
                            status = LifecycleStatus.PENDING,
                            message = "Order submitted to the regional dispatch pool.",
                            occurredAt = Instant.now()
                        )
                    )
                )
                connectRealtime(order.id)
            }.onFailure {
                uiState = uiState.copy(
                    activeOrderId = UUID.randomUUID(),
                    timeline = listOf(
                        OrderTimelineEvent(
                            status = LifecycleStatus.PENDING,
                            message = "Offline preview order created.",
                            occurredAt = Instant.now()
                        )
                    )
                )
            }
        }
    }

    private fun connectRealtime(orderId: UUID? = uiState.activeOrderId) {
        realtimeClient.disconnect()
        realtimeClient.connect(
            orderId = orderId,
            customerId = customerId,
            driverId = null,
            onConnected = { uiState = uiState.copy(isConnected = true) },
            onOrderStatus = { _, status, message ->
                val event = OrderTimelineEvent(status = status, message = message, occurredAt = Instant.now())
                uiState = uiState.copy(
                    timeline = mergeTimeline(uiState.timeline, event),
                    activeOrderId = orderId ?: uiState.activeOrderId
                )
            },
            onDisconnected = { uiState = uiState.copy(isConnected = false) }
        )
    }

    private fun mergeTimeline(current: List<OrderTimelineEvent>, incoming: OrderTimelineEvent): List<OrderTimelineEvent> {
        val withoutStatus = current.filterNot { it.status == incoming.status }
        return (withoutStatus + incoming).sortedBy { it.status.ordinal }
    }

    override fun onCleared() {
        realtimeClient.disconnect()
        super.onCleared()
    }
}
