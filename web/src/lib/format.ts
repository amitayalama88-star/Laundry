import type { LifecycleStatus, OperationalWindow, ServiceTier } from "../api/types";

export const lifecycleOrder: LifecycleStatus[] = [
  "PENDING",
  "DRIVER_ASSIGNED",
  "PICKED_UP",
  "IN_PROGRESS_AT_LAUNDROMAT",
  "OUT_FOR_DELIVERY",
  "COMPLETED"
];

export function formatMoney(cents: number) {
  return new Intl.NumberFormat("en-US", {
    style: "currency",
    currency: "USD",
    maximumFractionDigits: 0
  }).format(cents / 100);
}

export function formatDate(value: string) {
  return new Intl.DateTimeFormat("en-US", {
    month: "short",
    day: "numeric",
    year: "numeric"
  }).format(new Date(`${value}T12:00:00`));
}

export function formatDateTime(value: string) {
  return new Intl.DateTimeFormat("en-US", {
    month: "short",
    day: "numeric",
    hour: "numeric",
    minute: "2-digit"
  }).format(new Date(value));
}

export function statusLabel(status: LifecycleStatus) {
  return status
    .split("_")
    .map((part) => part.charAt(0) + part.slice(1).toLowerCase())
    .join(" ");
}

export function tierLabel(tier: ServiceTier) {
  return tier === "WASH_AND_FOLD" ? "Wash & Fold" : "Wash Only";
}

export function windowLabel(window: OperationalWindow) {
  return window === "MORNING_PICKUP" ? "7:00 AM - 8:00 AM" : "6:00 PM - 10:00 PM";
}

export function tomorrowIsoDate() {
  const date = new Date();
  date.setDate(date.getDate() + 1);
  return date.toISOString().slice(0, 10);
}
