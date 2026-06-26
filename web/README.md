# Laundro Web Workspace

React workspace for the customer dashboard, servicer fulfillment board, and admin control panel.

## Local Run

```bash
npm install
npm run dev
```

The Vite dev server proxies:

- `/api` to the order service at `http://localhost:8081`
- `/api/payments` to the payment gateway at `http://localhost:8082`
- `/ws` to the order service STOMP endpoint

Override service URLs with:

```bash
VITE_ORDER_API_BASE_URL=http://localhost:8081
VITE_PAYMENT_API_BASE_URL=http://localhost:8082
VITE_ORDER_WS_URL=ws://localhost:8081/ws
```

## Workspace Shape

- `src/context`: passwordless session state and role-to-portal routing
- `src/api`: REST contracts shared with the Spring services
- `src/realtime`: lightweight STOMP-over-WebSocket client
- `src/customer`: order creation and lifecycle tracking
- `src/servicer`: claimed laundry queue and ready-for-pickup workflow
- `src/admin`: event stream, moderation, and ledger adjustments
