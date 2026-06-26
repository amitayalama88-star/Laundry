package com.laundro.common.model;

/**
 * The single source of truth for order lifecycle state shared by every client.
 */
public enum LifecycleStatus {
    PENDING,
    DRIVER_ASSIGNED,
    PICKED_UP,
    IN_PROGRESS_AT_LAUNDROMAT,
    OUT_FOR_DELIVERY,
    COMPLETED,
    CANCELLED
}
