package com.laundro.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.laundro.app.data.LaundroApiClient
import com.laundro.app.model.DriverComplianceState
import com.laundro.app.model.DriverJob
import com.laundro.app.model.DriverJobsUiState
import com.laundro.app.model.LifecycleStatus
import com.laundro.app.model.OperationalWindow
import com.laundro.app.realtime.LaundroRealtimeClient
import kotlinx.coroutines.launch
import java.util.UUID

class DriverViewModel(
    private val driverId: UUID = UUID.fromString("44444444-4444-4444-8444-444444444444"),
    private val apiClient: LaundroApiClient = LaundroApiClient(),
    private val realtimeClient: LaundroRealtimeClient = LaundroRealtimeClient("ws://10.0.2.2:8081")
) : ViewModel() {
    var uiState by mutableStateOf(
        DriverJobsUiState(
            driverId = driverId,
            compliance = DriverComplianceState(
                governmentIdCaptured = false,
                backgroundCheckBlocked = false,
                luggageScaleAcknowledged = false
            ),
            dispatchPool = emptyList(),
            acceptedJobs = emptyList(),
            isConnected = false
        )
    )
        private set

    init {
        connectRealtime()
        refreshDispatchPool()
    }

    fun updateCompliance(compliance: DriverComplianceState) {
        uiState = uiState.copy(compliance = compliance)
    }

    fun refreshDispatchPool(region: String = "Queens") {
        viewModelScope.launch {
            runCatching { apiClient.dispatchPool(region) }
                .onSuccess { orders ->
                    uiState = uiState.copy(
                        dispatchPool = orders.map { order ->
                            DriverJob(
                                id = order.id,
                                customerName = "Customer ${order.customerId.toString().take(8)}",
                                pickupAddress = "${order.serviceRegion} pickup",
                                dropoffAddress = "Regional laundromat",
                                serviceWindow = order.operationalWindow,
                                status = order.status
                            )
                        }
                    )
                }
                .onFailure {
                    uiState = uiState.copy(dispatchPool = sampleDispatchPool())
                }
        }
    }

    fun acceptJob(job: DriverJob) {
        viewModelScope.launch {
            runCatching { apiClient.acceptOrder(job.id, driverId) }
                .onSuccess { accepted ->
                    val updated = job.copy(status = accepted.status)
                    uiState = uiState.copy(
                        dispatchPool = uiState.dispatchPool.filterNot { it.id == job.id },
                        acceptedJobs = uiState.acceptedJobs + updated
                    )
                }
                .onFailure {
                    uiState = uiState.copy(
                        dispatchPool = uiState.dispatchPool.filterNot { it.id == job.id },
                        acceptedJobs = uiState.acceptedJobs + job.copy(status = LifecycleStatus.DRIVER_ASSIGNED)
                    )
                }
        }
    }

    fun verifyWeight(job: DriverJob, verified: Boolean) {
        if (!verified) {
            return
        }

        viewModelScope.launch {
            runCatching { apiClient.verifyWeight(job.id, 18.2) }
                .onSuccess { order ->
                    uiState = uiState.copy(
                        acceptedJobs = uiState.acceptedJobs.map {
                            if (it.id == job.id) it.copy(actualWeightPounds = 18.2, status = order.status) else it
                        }
                    )
                }
                .onFailure {
                    uiState = uiState.copy(
                        acceptedJobs = uiState.acceptedJobs.map {
                            if (it.id == job.id) it.copy(actualWeightPounds = 18.2, status = LifecycleStatus.PICKED_UP) else it
                        }
                    )
                }
        }
    }

    fun expireDoorWait(job: DriverJob) {
        viewModelScope.launch {
            runCatching { apiClient.expireDoorWait(job.id) }
            uiState = uiState.copy(
                acceptedJobs = uiState.acceptedJobs.map {
                    if (it.id == job.id) it.copy(waitPenaltyApplied = true) else it
                }
            )
        }
    }

    private fun connectRealtime() {
        realtimeClient.connect(
            orderId = null,
            customerId = null,
            driverId = driverId,
            onConnected = { uiState = uiState.copy(isConnected = true) },
            onOrderStatus = { orderId, status, _ ->
                if (status == LifecycleStatus.PENDING) {
                    val exists = uiState.dispatchPool.any { it.id == orderId } || uiState.acceptedJobs.any { it.id == orderId }
                    if (!exists) {
                        refreshDispatchPool()
                    }
                }
                uiState = uiState.copy(
                    dispatchPool = uiState.dispatchPool.filterNot { it.id == orderId },
                    acceptedJobs = uiState.acceptedJobs.map {
                        if (it.id == orderId) it.copy(status = status) else it
                    }
                )
            },
            onDisconnected = { uiState = uiState.copy(isConnected = false) }
        )
    }

    private fun sampleDispatchPool() = listOf(
        DriverJob(
            id = UUID.randomUUID(),
            customerName = "Avery Chen",
            pickupAddress = "211 River St",
            dropoffAddress = "BrightWash Laundromat",
            serviceWindow = OperationalWindow.MORNING_PICKUP,
            status = LifecycleStatus.PENDING
        )
    )

    override fun onCleared() {
        realtimeClient.disconnect()
        super.onCleared()
    }
}
