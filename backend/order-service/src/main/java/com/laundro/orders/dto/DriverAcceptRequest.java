package com.laundro.orders.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DriverAcceptRequest(@NotNull UUID driverId) {
}
