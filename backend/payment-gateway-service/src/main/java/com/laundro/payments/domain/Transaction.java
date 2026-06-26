package com.laundro.payments.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "ledger_transactions",
        indexes = {
                @Index(name = "idx_ledger_tx_order_type", columnList = "order_id, type"),
                @Index(name = "idx_ledger_tx_idempotency", columnList = "idempotency_key", unique = true)
        }
)
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "order_id", nullable = false, updatable = false)
    private UUID orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 40)
    private TransactionType type;

    @Column(nullable = false, updatable = false)
    private int amountCents;

    @Column(name = "idempotency_key", nullable = false, updatable = false, length = 180)
    private String idempotencyKey;

    @Column(nullable = false, updatable = false, length = 500)
    private String memo;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = false)
    private List<LedgerEntry> entries = new ArrayList<>();

    protected Transaction() {
    }

    public Transaction(UUID orderId, TransactionType type, int amountCents, String idempotencyKey, String memo) {
        this.orderId = orderId;
        this.type = type;
        this.amountCents = amountCents;
        this.idempotencyKey = idempotencyKey;
        this.memo = memo;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public void addEntry(Account account, LedgerSide side, int amountCents) {
        entries.add(new LedgerEntry(this, account, side, amountCents));
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public TransactionType getType() {
        return type;
    }

    public int getAmountCents() {
        return amountCents;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getMemo() {
        return memo;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<LedgerEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}
