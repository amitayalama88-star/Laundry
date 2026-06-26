package com.laundro.app.model

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

enum class Persona {
    CUSTOMER,
    DRIVER
}

enum class LifecycleStatus {
    PENDING,
    DRIVER_ASSIGNED,
    PICKED_UP,
    IN_PROGRESS_AT_LAUNDROMAT,
    OUT_FOR_DELIVERY,
    COMPLETED,
    CANCELLED
}

enum class ServiceTier(val priceCents: Int, val label: String) {
    WASH_ONLY(6_000, "Wash Only"),
    WASH_AND_FOLD(10_000, "Wash & Fold")
}

enum class OperationalWindow(val label: String) {
    MORNING_PICKUP("7:00 AM - 8:00 AM Morning Pickup"),
    EVENING_DELIVERY("6:00 PM - 10:00 PM Evening Delivery")
}

data class OrderTimelineEvent(
    val status: LifecycleStatus,
    val message: String,
    val occurredAt: Instant
)

data class CustomerTrackingUiState(
    val customerId: UUID,
    val selectedDate: LocalDate,
    val selectedWindow: OperationalWindow,
    val selectedTier: ServiceTier,
    val activeOrderId: UUID?,
    val timeline: List<OrderTimelineEvent>,
    val isConnected: Boolean
)

data class DriverComplianceState(
    val governmentIdCaptured: Boolean,
    val backgroundCheckBlocked: Boolean,
    val luggageScaleAcknowledged: Boolean
) {
    val canReceiveJobs: Boolean
        get() = governmentIdCaptured && !backgroundCheckBlocked && luggageScaleAcknowledged
}

data class DriverJob(
    val id: UUID,
    val customerName: String,
    val pickupAddress: String,
    val dropoffAddress: String,
    val serviceWindow: OperationalWindow,
    val status: LifecycleStatus,
    val actualWeightPounds: Double? = null,
    val waitPenaltyApplied: Boolean = false
)

data class DriverJobsUiState(
    val driverId: UUID,
    val compliance: DriverComplianceState,
    val dispatchPool: List<DriverJob>,
    val acceptedJobs: List<DriverJob>,
    val isConnected: Boolean
)
