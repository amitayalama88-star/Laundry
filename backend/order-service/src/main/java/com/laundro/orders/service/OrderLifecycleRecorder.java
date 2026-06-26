package com.laundro.orders.service;

import com.laundro.common.model.LifecycleStatus;
import com.laundro.orders.domain.Order;
import com.laundro.orders.domain.OrderLifecycleEvent;
import com.laundro.orders.repository.OrderLifecycleEventRepository;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrderLifecycleRecorder {
    private final OrderLifecycleEventRepository eventRepository;

    public OrderLifecycleRecorder(OrderLifecycleEventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public void record(Order order, String message, Map<String, Object> metadata) {
        String source = metadata == null ? null : String.valueOf(metadata.getOrDefault("source", "system"));
        eventRepository.save(new OrderLifecycleEvent(order, order.getStatus(), message, source));
    }
}
