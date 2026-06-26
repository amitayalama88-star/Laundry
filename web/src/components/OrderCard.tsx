import { Clock3, Scale, Shirt } from "lucide-react";
import type { OrderSummary } from "../api/types";
import { formatDate, formatMoney, tierLabel, windowLabel } from "../lib/format";
import { Badge } from "./Badge";

interface OrderCardProps {
  order: OrderSummary;
  selected?: boolean;
  onSelect?: () => void;
}

export function OrderCard({ order, selected = false, onSelect }: OrderCardProps) {
  return (
    <button className={`order-card ${selected ? "selected" : ""}`} onClick={onSelect} type="button">
      <span className="order-card-top">
        <strong>{formatMoney(order.quotedFeeCents)}</strong>
        <Badge status={order.status} />
      </span>
      <span className="order-card-main">
        <span>
          <Shirt size={16} aria-hidden="true" />
          {tierLabel(order.serviceTier)}
        </span>
        <span>
          <Clock3 size={16} aria-hidden="true" />
          {formatDate(order.serviceDate)}, {windowLabel(order.operationalWindow)}
        </span>
        <span>
          <Scale size={16} aria-hidden="true" />
          {order.actualWeightPounds ? `${order.actualWeightPounds} lb verified` : "20 lb strict limit"}
        </span>
      </span>
      <span className="muted">{order.serviceRegion}</span>
    </button>
  );
}
