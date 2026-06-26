# Real-Time State Machine

## Canonical Statuses

| Status | Owner | Trigger |
| --- | --- | --- |
| `PENDING` | Order service | Customer creates a valid order. |
| `DRIVER_ASSIGNED` | Driver app | Driver accepts an available order. |
| `PICKED_UP` | Driver app | Driver confirms pickup and weight verification. |
| `IN_PROGRESS_AT_LAUNDROMAT` | Driver or servicer flow | Laundry is dropped at an accepted service center. |
| `OUT_FOR_DELIVERY` | Servicer workspace | Batch is ready for evening pickup. |
| `COMPLETED` | Driver app | Driver completes customer delivery. |

## Broadcast Contract

Each lifecycle change publishes an `OrderEvent`.

```json
{
  "orderId": "uuid",
  "status": "DRIVER_ASSIGNED",
  "customerId": "uuid",
  "driverId": "uuid",
  "servicerId": "uuid",
  "message": "Driver accepted order",
  "occurredAt": "2026-06-25T12:00:00Z",
  "metadata": {
    "source": "driver-app"
  }
}
```

## Transition Rules

The scaffold keeps transition validation centralized in `OrderLifecycleService`. Production implementations should make the status graph explicit with guard methods for:

- Authenticated persona permissions.
- Required weight verification before pickup completion.
- Wait-penalty idempotency.
- Servicer acceptance before laundromat processing.
- Payment authorization before dispatch.
- Payment settlement before final completion.

