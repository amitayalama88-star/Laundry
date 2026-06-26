package com.laundro.orders.domain;

import com.laundro.common.model.LifecycleStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Immutable audit row for each lifecycle transition.
 *
 * The shared {@link LifecycleStatus} enum remains the canonical type; this entity
 * persists every observed transition so clients can rebuild timelines without polling.
 */
@Entity
@Table(
        name = "order_lifecycle_events",
        indexes = {
                @Index(name = "idx_lifecycle_order_occurred", columnList = "order_id, occurred_at")
        }
)
public class OrderLifecycleEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 48)
    private LifecycleStatus status;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(length = 80)
    private String source;

    @Column(nullable = false, updatable = false)
    private Instant occurredAt;

    protected OrderLifecycleEvent() {
    }

    public OrderLifecycleEvent(Order order, LifecycleStatus status, String message, String source) {
        this.order = order;
        this.status = status;
        this.message = message;
        this.source = source;
    }

    @PrePersist
    void onCreate() {
        if (occurredAt == null) {
            occurredAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public LifecycleStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getSource() {
        return source;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
