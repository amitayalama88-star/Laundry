package com.laundro.orders.domain;

import com.laundro.common.model.LifecycleStatus;
import com.laundro.common.model.OperationalWindow;
import com.laundro.common.model.ServiceTier;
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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity(name = "LaundryOrder")
@Table(
        name = "laundry_orders",
        indexes = {
                @Index(name = "idx_orders_status_region", columnList = "status, service_region"),
                @Index(name = "idx_orders_customer_status", columnList = "customer_id, status")
        }
)
public class Order {
    public static final BigDecimal WEIGHT_LIMIT_POUNDS = BigDecimal.valueOf(20);

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id")
    private User driver;

    @Column
    private UUID servicerId;

    @Column(name = "service_region", nullable = false, length = 80)
    private String serviceRegion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 48)
    private LifecycleStatus status = LifecycleStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ServiceTier serviceTier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private OperationalWindow operationalWindow;

    @Column(nullable = false)
    private LocalDate serviceDate;

    @Column(nullable = false)
    private int quotedFeeCents;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal weightLimitPounds = WEIGHT_LIMIT_POUNDS;

    @Column(precision = 5, scale = 2)
    private BigDecimal actualWeightPounds;

    @Column(nullable = false)
    private boolean weightVerified;

    @Column(nullable = false)
    private boolean waitPenaltyApplied;

    @Column(nullable = false)
    private int waitPenaltyCents;

    @Column
    private Instant doorWaitStartedAt;

    @Column
    private Instant doorWaitExpiredAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Order() {
    }

    public Order(
            User customer,
            String serviceRegion,
            ServiceTier serviceTier,
            OperationalWindow operationalWindow,
            LocalDate serviceDate
    ) {
        this.customer = customer;
        this.serviceRegion = serviceRegion;
        this.serviceTier = serviceTier;
        this.operationalWindow = operationalWindow;
        this.serviceDate = serviceDate;
        this.quotedFeeCents = serviceTier.getPriceCents();
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public User getCustomer() {
        return customer;
    }

    public User getDriver() {
        return driver;
    }

    public void setDriver(User driver) {
        this.driver = driver;
    }

    public UUID getServicerId() {
        return servicerId;
    }

    public void setServicerId(UUID servicerId) {
        this.servicerId = servicerId;
    }

    public String getServiceRegion() {
        return serviceRegion;
    }

    public LifecycleStatus getStatus() {
        return status;
    }

    public void setStatus(LifecycleStatus status) {
        this.status = status;
    }

    public ServiceTier getServiceTier() {
        return serviceTier;
    }

    public OperationalWindow getOperationalWindow() {
        return operationalWindow;
    }

    public LocalDate getServiceDate() {
        return serviceDate;
    }

    public int getQuotedFeeCents() {
        return quotedFeeCents;
    }

    public BigDecimal getWeightLimitPounds() {
        return weightLimitPounds;
    }

    public BigDecimal getActualWeightPounds() {
        return actualWeightPounds;
    }

    public void setActualWeightPounds(BigDecimal actualWeightPounds) {
        this.actualWeightPounds = actualWeightPounds;
    }

    public boolean isWeightVerified() {
        return weightVerified;
    }

    public void setWeightVerified(boolean weightVerified) {
        this.weightVerified = weightVerified;
    }

    public boolean isWaitPenaltyApplied() {
        return waitPenaltyApplied;
    }

    public void applyWaitPenalty(int waitPenaltyCents, Instant expiredAt) {
        this.waitPenaltyApplied = true;
        this.waitPenaltyCents = waitPenaltyCents;
        this.doorWaitExpiredAt = expiredAt;
    }

    public int getWaitPenaltyCents() {
        return waitPenaltyCents;
    }

    public Instant getDoorWaitStartedAt() {
        return doorWaitStartedAt;
    }

    public void setDoorWaitStartedAt(Instant doorWaitStartedAt) {
        this.doorWaitStartedAt = doorWaitStartedAt;
    }

    public Instant getDoorWaitExpiredAt() {
        return doorWaitExpiredAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
