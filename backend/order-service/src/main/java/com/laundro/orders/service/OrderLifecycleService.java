package com.laundro.orders.service;

import com.laundro.common.model.LifecycleStatus;
import com.laundro.orders.domain.AccountStatus;
import com.laundro.orders.domain.Order;
import com.laundro.orders.domain.User;
import com.laundro.orders.dto.CreateOrderRequest;
import com.laundro.orders.dto.LifecycleEventResponse;
import com.laundro.orders.dto.OrderSummaryResponse;
import com.laundro.orders.repository.OrderLifecycleEventRepository;
import com.laundro.orders.repository.OrderRepository;
import com.laundro.orders.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class OrderLifecycleService {
    private static final int WAIT_PENALTY_CENTS = 1_000;
    private static final LocalTime NIGHT_BEFORE_CUTOFF = LocalTime.of(22, 0);
    private static final Map<LifecycleStatus, Set<LifecycleStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(LifecycleStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(LifecycleStatus.PENDING, Set.of(LifecycleStatus.DRIVER_ASSIGNED, LifecycleStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(LifecycleStatus.DRIVER_ASSIGNED, Set.of(LifecycleStatus.PICKED_UP, LifecycleStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(LifecycleStatus.PICKED_UP, Set.of(LifecycleStatus.IN_PROGRESS_AT_LAUNDROMAT));
        ALLOWED_TRANSITIONS.put(LifecycleStatus.IN_PROGRESS_AT_LAUNDROMAT, Set.of(LifecycleStatus.OUT_FOR_DELIVERY));
        ALLOWED_TRANSITIONS.put(LifecycleStatus.OUT_FOR_DELIVERY, Set.of(LifecycleStatus.COMPLETED));
        ALLOWED_TRANSITIONS.put(LifecycleStatus.COMPLETED, Set.of());
        ALLOWED_TRANSITIONS.put(LifecycleStatus.CANCELLED, Set.of());
    }

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderLifecycleEventRepository lifecycleEventRepository;
    private final OrderRealtimePublisher realtimePublisher;
    private final OrderLifecycleRecorder lifecycleRecorder;
    private final PaymentGatewayClient paymentGatewayClient;
    private final NotificationClient notificationClient;
    private final Clock clock;
    private final ZoneId operationsZone;

    public OrderLifecycleService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            OrderLifecycleEventRepository lifecycleEventRepository,
            OrderRealtimePublisher realtimePublisher,
            OrderLifecycleRecorder lifecycleRecorder,
            PaymentGatewayClient paymentGatewayClient,
            NotificationClient notificationClient,
            Clock clock,
            @Value("${laundro.operations.zone-id:America/New_York}") String operationsZone
    ) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.lifecycleEventRepository = lifecycleEventRepository;
        this.realtimePublisher = realtimePublisher;
        this.lifecycleRecorder = lifecycleRecorder;
        this.paymentGatewayClient = paymentGatewayClient;
        this.notificationClient = notificationClient;
        this.clock = clock;
        this.operationsZone = ZoneId.of(operationsZone);
    }

    @Transactional
    public OrderSummaryResponse createOrder(CreateOrderRequest request) {
        validateNightBeforeCutoff(request.serviceDate());
        User customer = requireActiveUser(request.customerId());

        Order order = orderRepository.save(new Order(
                customer,
                request.serviceRegion(),
                request.serviceTier(),
                request.operationalWindow(),
                request.serviceDate()
        ));

        paymentGatewayClient.authorize(order);
        publishLifecycle(order, "Customer requested a new laundry order.", Map.of("source", "customer-app"));
        return OrderSummaryResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> dispatchPool(String region) {
        return orderRepository.findRegionalDispatchPool(region, LifecycleStatus.PENDING)
                .stream()
                .map(OrderSummaryResponse::from)
                .toList();
    }

    @Transactional
    public OrderSummaryResponse accept(UUID orderId, UUID driverId) {
        Order order = requireOrder(orderId);
        User driver = requireActiveUser(driverId);
        requireCurrent(order, LifecycleStatus.PENDING);

        order.setDriver(driver);
        transition(order, LifecycleStatus.DRIVER_ASSIGNED);
        paymentGatewayClient.settle(order);
        publishLifecycle(order, "Driver accepted the order.", Map.of("source", "driver-app"));
        return OrderSummaryResponse.from(order);
    }

    @Transactional
    public OrderSummaryResponse recordWeightAndPickup(UUID orderId, BigDecimal actualWeightPounds) {
        Order order = requireOrder(orderId);
        requireCurrent(order, LifecycleStatus.DRIVER_ASSIGNED);
        if (actualWeightPounds.compareTo(Order.WEIGHT_LIMIT_POUNDS) > 0) {
            throw new IllegalArgumentException("Orders must be under the strict 20 lb limit.");
        }

        order.setActualWeightPounds(actualWeightPounds);
        order.setWeightVerified(true);
        transition(order, LifecycleStatus.PICKED_UP);
        publishLifecycle(
                order,
                "Driver verified weight and picked up the order.",
                Map.of("source", "driver-app", "actualWeightPounds", actualWeightPounds)
        );
        notificationClient.notifyDriverEnRoute(order, 18);
        return OrderSummaryResponse.from(order);
    }

    @Transactional
    public OrderSummaryResponse startDoorWaitTimer(UUID orderId) {
        Order order = requireOrder(orderId);
        order.setDoorWaitStartedAt(Instant.now(clock));
        publishLifecycle(order, "Driver started the 10-minute door-wait timer.", Map.of("source", "driver-app"));
        return OrderSummaryResponse.from(order);
    }

    @Transactional
    public OrderSummaryResponse expireDoorWaitTimer(UUID orderId) {
        Order order = requireOrder(orderId);
        if (!order.isWaitPenaltyApplied()) {
            order.applyWaitPenalty(WAIT_PENALTY_CENTS, Instant.now(clock));
            paymentGatewayClient.captureWaitPenalty(order);
        }
        publishLifecycle(
                order,
                "Door-wait timer expired and the $10 penalty was applied.",
                Map.of("source", "driver-app", "penaltyCents", WAIT_PENALTY_CENTS)
        );
        return OrderSummaryResponse.from(order);
    }

    @Transactional
    public OrderSummaryResponse claimServicerJob(UUID orderId, UUID servicerId, String source) {
        Order order = requireOrder(orderId);
        requireCurrent(order, LifecycleStatus.PICKED_UP);

        order.setServicerId(servicerId);
        transition(order, LifecycleStatus.IN_PROGRESS_AT_LAUNDROMAT);
        publishLifecycle(order, "Servicer claimed the processing job.", Map.of("source", source));
        return OrderSummaryResponse.from(order);
    }

    @Transactional
    public OrderSummaryResponse servicerReady(UUID orderId) {
        Order order = requireOrder(orderId);
        requireCurrent(order, LifecycleStatus.IN_PROGRESS_AT_LAUNDROMAT);
        transition(order, LifecycleStatus.OUT_FOR_DELIVERY);
        publishLifecycle(order, "Servicer marked the batch ready for evening pickup.", Map.of("source", "servicer-workspace"));
        return OrderSummaryResponse.from(order);
    }

    @Transactional
    public OrderSummaryResponse transition(UUID orderId, LifecycleStatus nextStatus, String source) {
        Order order = requireOrder(orderId);
        if (nextStatus == LifecycleStatus.COMPLETED) {
            if (order.getDriver() == null || order.getServicerId() == null) {
                throw new IllegalStateException("Completion requires assigned driver and servicer.");
            }
            transition(order, nextStatus);
            paymentGatewayClient.completeSplit(order);
        } else {
            transition(order, nextStatus);
        }
        publishLifecycle(order, "Order transitioned to " + nextStatus + ".", Map.of("source", source == null ? "unknown" : source));
        return OrderSummaryResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<LifecycleEventResponse> lifecycleHistory(UUID orderId) {
        requireOrder(orderId);
        return lifecycleEventRepository.findByOrder_IdOrderByOccurredAtAsc(orderId)
                .stream()
                .map(LifecycleEventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderSummaryResponse get(UUID orderId) {
        return OrderSummaryResponse.from(requireOrder(orderId));
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> customerOrders(UUID customerId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(OrderSummaryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> servicerQueue(UUID servicerId) {
        return orderRepository.findByServicerIdAndStatusOrderByUpdatedAtAsc(servicerId, LifecycleStatus.IN_PROGRESS_AT_LAUNDROMAT)
                .stream()
                .map(OrderSummaryResponse::from)
                .toList();
    }

    private void validateNightBeforeCutoff(java.time.LocalDate serviceDate) {
        LocalDateTime now = LocalDateTime.now(clock.withZone(operationsZone));
        LocalDateTime cutoff = serviceDate.minusDays(1).atTime(NIGHT_BEFORE_CUTOFF);
        if (!now.isBefore(cutoff)) {
            throw new IllegalArgumentException("Orders must be submitted before 10:00 PM the night before service.");
        }
    }

    private void publishLifecycle(Order order, String message, Map<String, Object> metadata) {
        lifecycleRecorder.record(order, message, metadata);
        realtimePublisher.publish(order, message, metadata);
    }

    private void transition(Order order, LifecycleStatus nextStatus) {
        Set<LifecycleStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(order.getStatus(), Set.of());
        if (!allowed.contains(nextStatus)) {
            throw new IllegalStateException("Cannot transition order from " + order.getStatus() + " to " + nextStatus + ".");
        }
        order.setStatus(nextStatus);
    }

    private void requireCurrent(Order order, LifecycleStatus expected) {
        if (order.getStatus() != expected) {
            throw new IllegalStateException("Expected order to be " + expected + " but found " + order.getStatus() + ".");
        }
    }

    private Order requireOrder(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
    }

    private User requireActiveUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("User is not active: " + userId);
        }
        return user;
    }
}
