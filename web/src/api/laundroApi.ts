import type {
  AccountStatus,
  CreateOrderPayload,
  OrderSummary,
  TransactionResponse,
  TransactionType,
  UserResponse,
  UUID
} from "./types";

const orderApiBaseUrl = import.meta.env.VITE_ORDER_API_BASE_URL ?? "";
const paymentApiBaseUrl = import.meta.env.VITE_PAYMENT_API_BASE_URL ?? "";

async function requestJson<T>(baseUrl: string, path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${baseUrl}${path}`, {
    headers: {
      "Content-Type": "application/json",
      ...(init?.headers ?? {})
    },
    ...init
  });

  if (!response.ok) {
    const body = await response.text();
    throw new Error(body || `${response.status} ${response.statusText}`);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}

export async function requestOtp(email: string, displayName: string) {
  return requestJson<{ message: string; otp: string }>(orderApiBaseUrl, "/api/auth/request-otp", {
    method: "POST",
    body: JSON.stringify({ email, displayName })
  });
}

export async function verifyOtp(email: string, code: string) {
  return requestJson<UserResponse>(orderApiBaseUrl, "/api/auth/verify-otp", {
    method: "POST",
    body: JSON.stringify({ email, code })
  });
}

export async function createOrder(payload: CreateOrderPayload) {
  return requestJson<OrderSummary>(orderApiBaseUrl, "/api/orders", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

export async function getCustomerOrders(customerId: UUID) {
  return requestJson<OrderSummary[]>(orderApiBaseUrl, `/api/orders/customers/${customerId}`);
}

export async function getServicerQueue(servicerId: UUID) {
  return requestJson<OrderSummary[]>(orderApiBaseUrl, `/api/orders/servicers/${servicerId}/queue`);
}

export async function claimServicerJob(orderId: UUID, servicerId: UUID) {
  return requestJson<OrderSummary>(orderApiBaseUrl, `/api/orders/${orderId}/servicer-claim`, {
    method: "POST",
    body: JSON.stringify({ servicerId, source: "servicer-workspace" })
  });
}

export async function markServicerReady(orderId: UUID) {
  return requestJson<OrderSummary>(orderApiBaseUrl, `/api/orders/${orderId}/servicer-ready`, {
    method: "POST"
  });
}

export async function moderateUser(target: "customers" | "drivers", userId: UUID, actingAdminEmail: string) {
  const action = target === "customers" ? "evict" : "suspend";
  return requestJson<{ id: UUID; email: string; displayName: string; accountStatus: AccountStatus }>(
    orderApiBaseUrl,
    `/api/admin/${target}/${userId}/${action}`,
    {
      method: "POST",
      headers: { "X-Laundro-Acting-Email": actingAdminEmail }
    }
  );
}

export async function restoreUser(userId: UUID, actingAdminEmail: string) {
  return requestJson<{ id: UUID; email: string; displayName: string; accountStatus: AccountStatus }>(
    orderApiBaseUrl,
    `/api/admin/users/${userId}/restore`,
    {
      method: "POST",
      headers: { "X-Laundro-Acting-Email": actingAdminEmail }
    }
  );
}

export async function removeServiceCenter(serviceCenterId: UUID, reason: string, actingAdminEmail: string) {
  return requestJson<Record<string, unknown>>(
    orderApiBaseUrl,
    `/api/admin/service-centers/${serviceCenterId}/remove`,
    {
      method: "POST",
      headers: { "X-Laundro-Acting-Email": actingAdminEmail },
      body: JSON.stringify({ reason })
    }
  );
}

export async function createAdminAdjustment(payload: {
  orderId?: UUID;
  customerId: UUID;
  type: Extract<TransactionType, "ADMIN_ADJUSTMENT" | "PARTIAL_REFUND">;
  amountCents: number;
  memo: string;
}) {
  return requestJson<TransactionResponse>(paymentApiBaseUrl, "/api/payments/admin/adjustments", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}
