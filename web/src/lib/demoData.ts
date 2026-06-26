import type { AuditEvent, OrderEvent, OrderSummary, UserResponse } from "../api/types";

export const demoCustomer: UserResponse = {
  id: "11111111-1111-4111-8111-111111111111",
  email: "customer@laundro.com",
  displayName: "Mina Customer",
  accountStatus: "ACTIVE",
  roles: ["CUSTOMER"]
};

export const demoServicer: UserResponse = {
  id: "22222222-2222-4222-8222-222222222222",
  email: "servicer@laundro.com",
  displayName: "BrightWash Fulfillment",
  accountStatus: "ACTIVE",
  roles: ["SERVICER"]
};

export const demoAdmin: UserResponse = {
  id: "33333333-3333-4333-8333-333333333333",
  email: "admin@laundro.com",
  displayName: "Laundro Root Admin",
  accountStatus: "ACTIVE",
  roles: ["ADMIN"]
};

export const demoOrders: OrderSummary[] = [
  {
    id: "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa",
    customerId: demoCustomer.id,
    driverId: "44444444-4444-4444-8444-444444444444",
    servicerId: demoServicer.id,
    serviceRegion: "Queens",
    status: "IN_PROGRESS_AT_LAUNDROMAT",
    serviceTier: "WASH_AND_FOLD",
    operationalWindow: "MORNING_PICKUP",
    serviceDate: nextDate(1),
    quotedFeeCents: 10000,
    weightLimitPounds: 20,
    actualWeightPounds: 14.6,
    weightVerified: true,
    waitPenaltyApplied: false,
    waitPenaltyCents: 0,
    doorWaitStartedAt: null,
    doorWaitExpiredAt: null,
    updatedAt: new Date().toISOString()
  },
  {
    id: "bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb",
    customerId: demoCustomer.id,
    driverId: "55555555-5555-4555-8555-555555555555",
    servicerId: null,
    serviceRegion: "Brooklyn",
    status: "DRIVER_ASSIGNED",
    serviceTier: "WASH_ONLY",
    operationalWindow: "MORNING_PICKUP",
    serviceDate: nextDate(2),
    quotedFeeCents: 6000,
    weightLimitPounds: 20,
    actualWeightPounds: null,
    weightVerified: false,
    waitPenaltyApplied: true,
    waitPenaltyCents: 1000,
    doorWaitStartedAt: new Date(Date.now() - 15 * 60 * 1000).toISOString(),
    doorWaitExpiredAt: new Date(Date.now() - 5 * 60 * 1000).toISOString(),
    updatedAt: new Date(Date.now() - 5 * 60 * 1000).toISOString()
  }
];

export const demoAuditEvents: AuditEvent[] = [
  {
    eventId: "dddddddd-dddd-4ddd-8ddd-dddddddddddd",
    sourceService: "order-service",
    eventType: "ORDER_IN_PROGRESS_AT_LAUNDROMAT",
    message: "Servicer claimed the processing job.",
    occurredAt: new Date().toISOString(),
    metadata: { orderId: demoOrders[0].id, serviceRegion: "Queens" }
  }
];

export function mergeOrderEvent(orders: OrderSummary[], event: OrderEvent) {
  return orders.map((order) =>
    order.id === event.orderId
      ? {
          ...order,
          status: event.status,
          driverId: event.driverId,
          servicerId: event.servicerId,
          updatedAt: event.occurredAt
        }
      : order
  );
}

function nextDate(days: number) {
  const date = new Date();
  date.setDate(date.getDate() + days);
  return date.toISOString().slice(0, 10);
}
