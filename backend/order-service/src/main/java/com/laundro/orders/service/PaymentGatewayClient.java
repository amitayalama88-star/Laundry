package com.laundro.orders.service;

import com.laundro.orders.domain.Order;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

/**
 * Thin integration boundary to keep ledger decisions inside PaymentGateway-Service.
 */
@Component
public class PaymentGatewayClient {
    private final RestTemplate restTemplate;
    private final String paymentBaseUrl;

    public PaymentGatewayClient(
            RestTemplate restTemplate,
            @Value("${laundro.payments.base-url:http://payment-gateway-service}") String paymentBaseUrl
    ) {
        this.restTemplate = restTemplate;
        this.paymentBaseUrl = paymentBaseUrl;
    }

    public void authorize(Order order) {
        restTemplate.postForEntity(
                paymentBaseUrl + "/api/payments/orders/{orderId}/authorize",
                new AuthorizationRequest(order.getCustomer().getId(), order.getQuotedFeeCents()),
                Void.class,
                order.getId()
        );
    }

    public void settle(Order order) {
        restTemplate.postForEntity(paymentBaseUrl + "/api/payments/orders/{orderId}/settle", null, Void.class, order.getId());
    }

    public void completeSplit(Order order) {
        restTemplate.postForEntity(
                paymentBaseUrl + "/api/payments/orders/{orderId}/complete-split",
                new CompletionSplitRequest(order.getDriver().getId(), order.getServicerId(), order.getQuotedFeeCents()),
                Void.class,
                order.getId()
        );
    }

    public void captureWaitPenalty(Order order) {
        restTemplate.postForEntity(
                paymentBaseUrl + "/api/payments/orders/{orderId}/wait-penalty",
                new WaitPenaltyRequest(order.getCustomer().getId(), order.getDriver().getId(), order.getWaitPenaltyCents()),
                Void.class,
                order.getId()
        );
    }

    private record AuthorizationRequest(UUID customerId, int amountCents) {
    }

    private record CompletionSplitRequest(UUID driverId, UUID servicerId, int amountCents) {
    }

    private record WaitPenaltyRequest(UUID customerId, UUID driverId, int amountCents) {
    }
}
