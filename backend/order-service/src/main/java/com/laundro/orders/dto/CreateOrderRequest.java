package com.laundro.orders.dto;

import com.laundro.common.model.OperationalWindow;
import com.laundro.common.model.ServiceTier;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record CreateOrderRequest(
        @NotNull UUID customerId,
        @NotBlank String serviceRegion,
        @NotNull ServiceTier serviceTier,
        @NotNull OperationalWindow operationalWindow,
        @NotNull @Future LocalDate serviceDate
) {
}
