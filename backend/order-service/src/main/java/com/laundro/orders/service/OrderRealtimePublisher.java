package com.laundro.orders.service;

import com.laundro.common.events.AuditEvent;
import com.laundro.common.events.OrderEvent;
import com.laundro.common.model.LifecycleStatus;
import com.laundro.orders.domain.Order;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class OrderRealtimePublisher {
    private final SimpMessagingTemplate messagingTemplate;

    public OrderRealtimePublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void publish(Order order, String message, Map<String, Object> metadata) {
        OrderEvent event = OrderEvent.now(
                order.getId(),
                order.getStatus(),
                order.getCustomer().getId(),
                order.getDriver() == null ? null : order.getDriver().getId(),
                order.getServicerId(),
                message,
                metadata
        );

        messagingTemplate.convertAndSend("/topic/orders/" + order.getId(), event);
        messagingTemplate.convertAndSend("/topic/customers/" + order.getCustomer().getId() + "/orders", event);

        if (order.getDriver() != null) {
            messagingTemplate.convertAndSend("/topic/drivers/" + order.getDriver().getId() + "/jobs", event);
        }
        if (order.getServicerId() != null) {
            messagingTemplate.convertAndSend("/topic/servicers/" + order.getServicerId() + "/queue", event);
        }
        if (order.getStatus() == LifecycleStatus.PENDING) {
            messagingTemplate.convertAndSend("/topic/drivers/dispatch-pool", event);
        }

        messagingTemplate.convertAndSend(
                "/topic/admin/events",
                AuditEvent.now("order-service", "ORDER_" + order.getStatus(), message, adminMetadata(order))
        );
    }

    private Map<String, Object> adminMetadata(Order order) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("orderId", order.getId());
        metadata.put("customerId", order.getCustomer().getId());
        if (order.getDriver() != null) {
            metadata.put("driverId", order.getDriver().getId());
        }
        if (order.getServicerId() != null) {
            metadata.put("servicerId", order.getServicerId());
        }
        metadata.put("status", order.getStatus());
        metadata.put("serviceRegion", order.getServiceRegion());
        return metadata;
    }
}
