package com.laundro.orders.web;

import com.laundro.orders.dto.CreateOrderRequest;
import com.laundro.orders.dto.DriverAcceptRequest;
import com.laundro.orders.dto.LifecycleEventResponse;
import com.laundro.orders.dto.OrderSummaryResponse;
import com.laundro.orders.dto.ServicerClaimRequest;
import com.laundro.orders.dto.WeightVerificationRequest;
import com.laundro.orders.service.OrderLifecycleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderLifecycleService orderLifecycleService;

    public OrderController(OrderLifecycleService orderLifecycleService) {
        this.orderLifecycleService = orderLifecycleService;
    }

    @PostMapping
    public OrderSummaryResponse create(@Valid @RequestBody CreateOrderRequest request) {
        return orderLifecycleService.createOrder(request);
    }

    @GetMapping("/{orderId}/lifecycle")
    public List<LifecycleEventResponse> lifecycle(@PathVariable UUID orderId) {
        return orderLifecycleService.lifecycleHistory(orderId);
    }

    @GetMapping("/{orderId}")
    public OrderSummaryResponse get(@PathVariable UUID orderId) {
        return orderLifecycleService.get(orderId);
    }

    @GetMapping("/customers/{customerId}")
    public List<OrderSummaryResponse> customerOrders(@PathVariable UUID customerId) {
        return orderLifecycleService.customerOrders(customerId);
    }

    @GetMapping("/dispatch-pool")
    public List<OrderSummaryResponse> dispatchPool(@RequestParam(defaultValue = "default") String region) {
        return orderLifecycleService.dispatchPool(region);
    }

    @PostMapping("/{orderId}/accept")
    public OrderSummaryResponse accept(@PathVariable UUID orderId, @Valid @RequestBody DriverAcceptRequest request) {
        return orderLifecycleService.accept(orderId, request.driverId());
    }

    @PostMapping("/{orderId}/weight-verification")
    public OrderSummaryResponse verifyWeight(@PathVariable UUID orderId, @Valid @RequestBody WeightVerificationRequest request) {
        return orderLifecycleService.recordWeightAndPickup(orderId, request.actualWeightPounds());
    }

    @PostMapping("/{orderId}/door-wait-started")
    public OrderSummaryResponse startDoorWait(@PathVariable UUID orderId) {
        return orderLifecycleService.startDoorWaitTimer(orderId);
    }

    @PostMapping("/{orderId}/door-wait-expired")
    public OrderSummaryResponse expireDoorWait(@PathVariable UUID orderId) {
        return orderLifecycleService.expireDoorWaitTimer(orderId);
    }

    @PostMapping("/{orderId}/servicer-claim")
    public OrderSummaryResponse servicerClaim(@PathVariable UUID orderId, @Valid @RequestBody ServicerClaimRequest request) {
        return orderLifecycleService.claimServicerJob(orderId, request.servicerId(), request.source());
    }

    @GetMapping("/servicers/{servicerId}/queue")
    public List<OrderSummaryResponse> servicerQueue(@PathVariable UUID servicerId) {
        return orderLifecycleService.servicerQueue(servicerId);
    }

    @PostMapping("/{orderId}/servicer-ready")
    public OrderSummaryResponse servicerReady(@PathVariable UUID orderId) {
        return orderLifecycleService.servicerReady(orderId);
    }
}
