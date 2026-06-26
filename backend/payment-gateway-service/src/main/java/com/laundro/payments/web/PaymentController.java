package com.laundro.payments.web;

import com.laundro.payments.dto.AdminAdjustmentRequest;
import com.laundro.payments.dto.AuthorizationRequest;
import com.laundro.payments.dto.CompletionSplitRequest;
import com.laundro.payments.dto.TransactionResponse;
import com.laundro.payments.dto.WaitPenaltyRequest;
import com.laundro.payments.service.LedgerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final LedgerService ledgerService;

    public PaymentController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @PostMapping("/orders/{orderId}/authorize")
    public TransactionResponse authorize(@PathVariable UUID orderId, @Valid @RequestBody AuthorizationRequest request) {
        return ledgerService.authorize(orderId, request);
    }

    @PostMapping("/orders/{orderId}/settle")
    public TransactionResponse settle(@PathVariable UUID orderId) {
        return ledgerService.settle(orderId);
    }

    @PostMapping("/orders/{orderId}/complete-split")
    public TransactionResponse completeSplit(@PathVariable UUID orderId, @Valid @RequestBody CompletionSplitRequest request) {
        return ledgerService.completeSplit(orderId, request);
    }

    @PostMapping("/orders/{orderId}/wait-penalty")
    public TransactionResponse waitPenalty(@PathVariable UUID orderId, @Valid @RequestBody WaitPenaltyRequest request) {
        return ledgerService.waitPenalty(orderId, request);
    }

    @PostMapping("/admin/adjustments")
    public TransactionResponse adminAdjustment(@Valid @RequestBody AdminAdjustmentRequest request) {
        return ledgerService.adminAdjustment(request);
    }

    @GetMapping("/orders/{orderId}/ledger")
    public List<TransactionResponse> orderLedger(@PathVariable UUID orderId) {
        return ledgerService.byOrder(orderId);
    }
}
