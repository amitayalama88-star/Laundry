package com.laundro.orders.repository;

import com.laundro.orders.domain.OrderLifecycleEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderLifecycleEventRepository extends JpaRepository<OrderLifecycleEvent, UUID> {
    List<OrderLifecycleEvent> findByOrder_IdOrderByOccurredAtAsc(UUID orderId);
}
