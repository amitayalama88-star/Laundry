# API Sketch

## Order Service

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/api/orders` | Create a customer order and publish it to the dispatch pool. |
| `GET` | `/api/orders/dispatch-pool` | List currently unassigned orders. |
| `POST` | `/api/orders/{orderId}/accept` | Assign a driver and broadcast `DRIVER_ASSIGNED`. |
| `POST` | `/api/orders/{orderId}/weight-verification` | Record actual weight and mark verification. |
| `POST` | `/api/orders/{orderId}/door-wait-expired` | Apply the `$10` wait penalty flag. |
| `POST` | `/api/orders/{orderId}/servicer-ready` | Broadcast `OUT_FOR_DELIVERY`. |

## STOMP

| Destination | Purpose |
| --- | --- |
| `/app/orders/{orderId}/status` | Client-driven status transition request. |
| `/topic/orders/{orderId}` | Canonical order updates. |
| `/topic/drivers/dispatch-pool` | Live available jobs. |
| `/topic/admin/events` | Audit stream. |

## Payment Gateway Service

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/api/payments/orders/{orderId}/authorize` | Hold customer funds. |
| `POST` | `/api/payments/orders/{orderId}/settle` | Move authorized funds to the platform holding account. |
| `POST` | `/api/payments/orders/{orderId}/complete-split` | Split payout to driver and servicer. |
| `POST` | `/api/payments/orders/{orderId}/wait-penalty` | Capture and pay the `$10` wait penalty. |
| `POST` | `/api/payments/admin/adjustments` | Manual admin adjustment or partial refund. |

## Notification Service

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/api/alerts/driver-en-route` | Simulate a vendor SMS notification. |
| `POST` | `/api/webhooks/twilio/inbound` | Simulate inbound vendor replies such as `YES`. |

