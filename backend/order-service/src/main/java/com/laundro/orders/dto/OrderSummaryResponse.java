package com.laundro.orders.dto;

import com.laundro.common.model.LifecycleStatus;
import com.laundro.common.model.OperationalWindow;
import com.laundro.common.model.ServiceTier;
import com.laundro.orders.domain.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record OrderSummaryResponse(
        UUID id,
        UUID customerId,
        UUID driverId,
        UUID servicerId,
        String serviceRegion,
        LifecycleStatus status,
        ServiceTier serviceTier,
        OperationalWindow operationalWindow,
        LocalDate serviceDate,
        int quotedFeeCents,
        BigDecimal weightLimitPounds,
        BigDecimal actualWeightPounds,
        boolean weightVerified,
        boolean waitPenaltyApplied,
        int waitPenaltyCents,
        Instant doorWaitStartedAt,
        Instant doorWaitExpiredAt,
        Instant updatedAt
) {
    public static OrderSummaryResponse from(Order order) {
        return new OrderSummaryResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getDriver() == null ? null : order.getDriver().getId(),
                order.getServicerId(),
                order.getServiceRegion(),
                order.getStatus(),
                order.getServiceTier(),
                order.getOperationalWindow(),
                order.getServiceDate(),
                order.getQuotedFeeCents(),
                order.getWeightLimitPounds(),
                order.getActualWeightPounds(),
                order.isWeightVerified(),
                order.isWaitPenaltyApplied(),
                order.getWaitPenaltyCents(),
                order.getDoorWaitStartedAt(),
                order.getDoorWaitExpiredAt(),
                order.getUpdatedAt()
        );
    }
}
