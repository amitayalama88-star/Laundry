import type { LifecycleStatus } from "../api/types";
import { statusLabel } from "../lib/format";

interface BadgeProps {
  status: LifecycleStatus | "ACTIVE" | "SUSPENDED" | "EVICTED" | "LIVE" | "OFFLINE";
}

export function Badge({ status }: BadgeProps) {
  return <span className={`badge badge-${status.toLowerCase().replace(/_/g, "-")}`}>{label(status)}</span>;
}

function label(status: BadgeProps["status"]) {
  if (status === "LIVE" || status === "OFFLINE") {
    return status.toLowerCase();
  }
  if (status === "ACTIVE" || status === "SUSPENDED" || status === "EVICTED") {
    return status.toLowerCase();
  }
  return statusLabel(status);
}
