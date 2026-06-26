import { CheckCircle2, Circle, Truck, WashingMachine } from "lucide-react";
import type { LifecycleStatus, OrderSummary } from "../api/types";
import { lifecycleOrder, statusLabel } from "../lib/format";

interface OrderTimelineProps {
  order: OrderSummary;
}

export function OrderTimeline({ order }: OrderTimelineProps) {
  const currentIndex = lifecycleOrder.indexOf(order.status);

  return (
    <ol className="timeline" aria-label="Order timeline">
      {lifecycleOrder.map((status, index) => {
        const complete = index < currentIndex || order.status === "COMPLETED";
        const active = index === currentIndex;
        return (
          <li className={`timeline-step ${complete ? "complete" : ""} ${active ? "active" : ""}`} key={status}>
            <span className="timeline-icon" aria-hidden="true">
              {iconFor(status, complete || active)}
            </span>
            <span>
              <strong>{statusLabel(status)}</strong>
              <small>{copyFor(status)}</small>
            </span>
          </li>
        );
      })}
    </ol>
  );
}

function iconFor(status: LifecycleStatus, highlighted: boolean) {
  const className = highlighted ? "icon-on" : undefined;
  if (status === "PICKED_UP" || status === "OUT_FOR_DELIVERY" || status === "DRIVER_ASSIGNED") {
    return <Truck size={18} className={className} />;
  }
  if (status === "IN_PROGRESS_AT_LAUNDROMAT") {
    return <WashingMachine size={18} className={className} />;
  }
  if (highlighted) {
    return <CheckCircle2 size={18} className={className} />;
  }
  return <Circle size={18} />;
}

function copyFor(status: LifecycleStatus) {
  switch (status) {
    case "PENDING":
      return "Awaiting driver claim";
    case "DRIVER_ASSIGNED":
      return "Driver is locked to the job";
    case "PICKED_UP":
      return "Weight verification complete";
    case "IN_PROGRESS_AT_LAUNDROMAT":
      return "Servicer is processing";
    case "OUT_FOR_DELIVERY":
      return "Ready for evening delivery";
    case "COMPLETED":
      return "Ledger split finalized";
    default:
      return "";
  }
}
