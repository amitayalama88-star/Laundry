package com.laundro.orders.web;

import com.laundro.orders.dto.OrderSummaryResponse;
import com.laundro.orders.dto.StatusTransitionRequest;
import com.laundro.orders.service.OrderLifecycleService;
import jakarta.validation.Valid;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.util.UUID;

@Controller
public class OrderLifecycleSocketController {
    private final OrderLifecycleService orderLifecycleService;

    public OrderLifecycleSocketController(OrderLifecycleService orderLifecycleService) {
        this.orderLifecycleService = orderLifecycleService;
    }

    @MessageMapping("/orders/{orderId}/status")
    @SendTo("/topic/orders/{orderId}")
    public OrderSummaryResponse transition(
            @DestinationVariable UUID orderId,
            @Valid StatusTransitionRequest request
    ) {
        return orderLifecycleService.transition(orderId, request.nextStatus(), request.source());
    }
}
