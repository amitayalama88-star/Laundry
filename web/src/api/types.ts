export type UUID = string;

export type RoleName = "CUSTOMER" | "DRIVER" | "SERVICER" | "ADMIN";
export type AccountStatus = "ACTIVE" | "SUSPENDED" | "EVICTED";
export type Persona = "customer" | "servicer" | "admin";

export type LifecycleStatus =
  | "PENDING"
  | "DRIVER_ASSIGNED"
  | "PICKED_UP"
  | "IN_PROGRESS_AT_LAUNDROMAT"
  | "OUT_FOR_DELIVERY"
  | "COMPLETED"
  | "CANCELLED";

export type OperationalWindow = "MORNING_PICKUP" | "EVENING_DELIVERY";
export type ServiceTier = "WASH_ONLY" | "WASH_AND_FOLD";
export type TransactionType =
  | "AUTHORIZATION_HOLD"
  | "SETTLEMENT"
  | "COMPLETION_SPLIT"
  | "WAIT_PENALTY"
  | "ADMIN_ADJUSTMENT"
  | "PARTIAL_REFUND";

export interface UserResponse {
  id: UUID;
  email: string;
  displayName: string;
  accountStatus: AccountStatus;
  roles: RoleName[];
}

export interface CreateOrderPayload {
  customerId: UUID;
  serviceRegion: string;
  serviceTier: ServiceTier;
  operationalWindow: OperationalWindow;
  serviceDate: string;
}

export interface OrderSummary {
  id: UUID;
  customerId: UUID;
  driverId: UUID | null;
  servicerId: UUID | null;
  serviceRegion: string;
  status: LifecycleStatus;
  serviceTier: ServiceTier;
  operationalWindow: OperationalWindow;
  serviceDate: string;
  quotedFeeCents: number;
  weightLimitPounds: number;
  actualWeightPounds: number | null;
  weightVerified: boolean;
  waitPenaltyApplied: boolean;
  waitPenaltyCents: number;
  doorWaitStartedAt: string | null;
  doorWaitExpiredAt: string | null;
  updatedAt: string;
}

export interface OrderEvent {
  eventId: UUID;
  orderId: UUID;
  status: LifecycleStatus;
  customerId: UUID;
  driverId: UUID | null;
  servicerId: UUID | null;
  message: string;
  occurredAt: string;
  metadata: Record<string, unknown>;
}

export interface AuditEvent {
  eventId: UUID;
  sourceService: string;
  eventType: string;
  message: string;
  occurredAt: string;
  metadata: Record<string, unknown>;
}

export interface TransactionResponse {
  id: UUID;
  orderId: UUID | null;
  type: TransactionType;
  amountCents: number;
  idempotencyKey: string;
  memo: string;
  createdAt: string;
  entries: Array<{
    accountCode: string;
    side: "DEBIT" | "CREDIT";
    amountCents: number;
  }>;
}
