# Laundro Architecture

## Objective

Laundro is modeled as a real-time marketplace, not a passive CRUD app. The order service owns the order lifecycle and broadcasts every state transition through STOMP topics. Client applications subscribe to the channels relevant to their persona and update immediately.

## System Components

| Component | Responsibility |
| --- | --- |
| Discovery Service | Eureka registry for Spring Cloud service discovery. |
| Order Service | Authoritative order lifecycle, dispatch pool, weight verification, door-wait penalty flags, and STOMP broadcasts. |
| Payment Gateway Service | Mock immutable double-entry ledger for authorization, settlement, payout splits, wait penalties, refunds, and admin adjustments. |
| Notification Service | Simulated Twilio-style vendor SMS alerts and inbound `YES` auto-accept callbacks. |
| Android App | Multi-persona native shell for customer and driver workflows. |
| Web Workspace | Customer dashboard, servicer Kanban board, and admin control panel behind one React app. |

## Real-Time Broker

The scaffold uses Spring WebSocket with STOMP:

- Clients connect to `/ws`.
- Client commands are sent to `/app/...`.
- Server broadcasts are emitted on `/topic/...`.
- Persona-specific queues can be moved to `/user/queue/...` once production authentication is added.

Key topics:

| Topic | Audience | Purpose |
| --- | --- | --- |
| `/topic/orders/{orderId}` | Anyone authorized for the order | Canonical order lifecycle updates. |
| `/topic/customers/{customerId}/orders` | Customer app and customer web | All updates for a customer. |
| `/topic/drivers/dispatch-pool` | Driver apps | Rolling feed of available regional jobs. |
| `/topic/drivers/{driverId}/jobs` | Assigned driver | Updates for accepted jobs. |
| `/topic/servicers/{servicerId}/queue` | Servicer workspace | Fulfillment queue updates. |
| `/topic/admin/events` | Admin dashboard | Global event stream and audit monitor. |

## Persona Workflows

### Customer

- Passwordless signup/login should issue a six-digit email OTP.
- Order creation must enforce the operational windows:
  - Morning pickup: `7:00 AM - 8:00 AM`
  - Evening delivery: `6:00 PM - 10:00 PM`
- Requests must be submitted before `10:00 PM` on the night before service.
- Service tiers are fixed:
  - `$60` wash only
  - `$100` wash and fold
- A strict `20 lb` weight limit is shown and stored on the order.

### Driver

- Driver onboarding includes a simulated government ID capture, mock background check, and luggage-scale acknowledgment.
- Active dispatch is a live pool of unassigned orders.
- Drivers can accept multiple jobs.
- On-site verification records actual weight and requires `actualWeight <= 20`.
- Expired ten-minute door-wait timers flag a `$10` customer penalty and driver bonus.

### Servicer

- Vendor alerts are simulated through a Twilio-style inbound/outbound layer.
- A vendor reply of `YES` claims the processing job.
- The fulfillment workspace uses a Kanban queue for `IN_PROGRESS_AT_LAUNDROMAT`.
- A ready action transitions orders to `OUT_FOR_DELIVERY`.

### Admin

- Root access is reserved for `admin@laundro.com`.
- Admins monitor the global event stream.
- Moderation operations are modeled for customers, drivers, and service centers.

## Production Hardening Checklist

- Replace simulated OTP with an email provider and signed challenge table.
- Move from simple in-memory STOMP broker to RabbitMQ, ActiveMQ, or another broker relay.
- Add Spring Security resource-server validation and method-level authorization.
- Add Flyway or Liquibase migrations for all service databases.
- Add real object storage for driver ID uploads.
- Replace simulated SMS with Twilio credentials and webhook signature validation.
- Add OpenTelemetry tracing across all service boundaries.
- Enforce ledger immutability with append-only tables and database permissions.

