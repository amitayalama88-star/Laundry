import { FormEvent, useEffect, useMemo, useState } from "react";
import { CalendarPlus, RefreshCw, Scale, Sparkles } from "lucide-react";
import type { OperationalWindow, OrderEvent, OrderSummary, ServiceTier } from "../api/types";
import { createOrder, getCustomerOrders } from "../api/laundroApi";
import { OrderCard } from "../components/OrderCard";
import { OrderTimeline } from "../components/OrderTimeline";
import { useAuth } from "../context/AuthContext";
import { demoOrders, mergeOrderEvent } from "../lib/demoData";
import { formatDateTime, formatMoney, tierLabel, tomorrowIsoDate, windowLabel } from "../lib/format";
import { useRealtimeTopic } from "../realtime/useRealtimeTopic";

export function CustomerDashboard() {
  const { user } = useAuth();
  const [orders, setOrders] = useState<OrderSummary[]>([]);
  const [selectedOrderId, setSelectedOrderId] = useState<string | null>(null);
  const [serviceDate, setServiceDate] = useState(tomorrowIsoDate());
  const [serviceTier, setServiceTier] = useState<ServiceTier>("WASH_AND_FOLD");
  const [operationalWindow, setOperationalWindow] = useState<OperationalWindow>("MORNING_PICKUP");
  const [serviceRegion, setServiceRegion] = useState("Queens");
  const [status, setStatus] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (!user) {
      return;
    }

    getCustomerOrders(user.id)
      .then((records) => {
        setOrders(records);
        setSelectedOrderId(records[0]?.id ?? null);
      })
      .catch(() => {
        const records = demoOrders.filter((order) => order.customerId === user.id || user.email === "customer@laundro.com");
        setOrders(records);
        setSelectedOrderId(records[0]?.id ?? null);
      });
  }, [user]);

  useRealtimeTopic<OrderEvent>(
    user ? `/topic/customers/${user.id}/orders` : null,
    (event) => setOrders((current) => mergeOrderEvent(current, event)),
    Boolean(user)
  );

  const selectedOrder = useMemo(
    () => orders.find((order) => order.id === selectedOrderId) ?? orders[0] ?? null,
    [orders, selectedOrderId]
  );

  const handleCreateOrder = async (event: FormEvent) => {
    event.preventDefault();
    if (!user) {
      return;
    }

    setBusy(true);
    setStatus(null);
    try {
      const created = await createOrder({
        customerId: user.id,
        serviceRegion,
        serviceTier,
        operationalWindow,
        serviceDate
      });
      setOrders((current) => [created, ...current]);
      setSelectedOrderId(created.id);
      setStatus("Order dispatched to the driver pool.");
    } catch (error) {
      const fallback = localOrder(user.id, serviceRegion, serviceTier, operationalWindow, serviceDate);
      setOrders((current) => [fallback, ...current]);
      setSelectedOrderId(fallback.id);
      setStatus(error instanceof Error ? error.message : "Backend unavailable. Local preview order created.");
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="workspace-page">
      <header className="page-header">
        <div>
          <p className="eyebrow">Customer</p>
          <h1>Order Dispatch</h1>
        </div>
        <button className="icon-button" onClick={() => window.location.reload()} type="button" title="Refresh">
          <RefreshCw size={19} aria-hidden="true" />
        </button>
      </header>

      <section className="split-layout">
        <form className="panel form-stack" onSubmit={handleCreateOrder}>
          <div className="section-title">
            <CalendarPlus size={20} aria-hidden="true" />
            <h2>New Pickup</h2>
          </div>
          <div className="form-grid two">
            <label>
              Service date
              <input min={tomorrowIsoDate()} value={serviceDate} onChange={(event) => setServiceDate(event.target.value)} type="date" />
            </label>
            <label>
              Region
              <input value={serviceRegion} onChange={(event) => setServiceRegion(event.target.value)} />
            </label>
          </div>
          <label>
            Service tier
            <select value={serviceTier} onChange={(event) => setServiceTier(event.target.value as ServiceTier)}>
              <option value="WASH_ONLY">{tierLabel("WASH_ONLY")} - $60</option>
              <option value="WASH_AND_FOLD">{tierLabel("WASH_AND_FOLD")} - $100</option>
            </select>
          </label>
          <label>
            Operational window
            <select value={operationalWindow} onChange={(event) => setOperationalWindow(event.target.value as OperationalWindow)}>
              <option value="MORNING_PICKUP">Morning pickup, {windowLabel("MORNING_PICKUP")}</option>
              <option value="EVENING_DELIVERY">Evening delivery, {windowLabel("EVENING_DELIVERY")}</option>
            </select>
          </label>
          <div className="weight-banner">
            <Scale size={19} aria-hidden="true" />
            <strong>Strict 20 lb limit</strong>
            <span>Orders close at 10:00 PM the night before service.</span>
          </div>
          <button className="icon-text-button" disabled={busy} type="submit">
            <Sparkles size={17} aria-hidden="true" />
            Submit Order
          </button>
          {status && <p className="status-text">{status}</p>}
        </form>

        <div className="panel">
          <div className="section-title">
            <RefreshCw size={20} aria-hidden="true" />
            <h2>Live Timeline</h2>
          </div>
          {selectedOrder ? (
            <>
              <div className="order-meta">
                <span>{formatMoney(selectedOrder.quotedFeeCents)}</span>
                <span>{selectedOrder.serviceRegion}</span>
                <span>{formatDateTime(selectedOrder.updatedAt)}</span>
              </div>
              <OrderTimeline order={selectedOrder} />
            </>
          ) : (
            <p className="empty-state">No active orders.</p>
          )}
        </div>
      </section>

      <section className="panel">
        <div className="section-title">
          <CalendarPlus size={20} aria-hidden="true" />
          <h2>Customer Orders</h2>
        </div>
        <div className="order-grid">
          {orders.map((order) => (
            <OrderCard
              key={order.id}
              order={order}
              selected={order.id === selectedOrder?.id}
              onSelect={() => setSelectedOrderId(order.id)}
            />
          ))}
        </div>
      </section>
    </div>
  );
}

function localOrder(
  customerId: string,
  serviceRegion: string,
  serviceTier: ServiceTier,
  operationalWindow: OperationalWindow,
  serviceDate: string
): OrderSummary {
  const quotedFeeCents = serviceTier === "WASH_AND_FOLD" ? 10000 : 6000;
  return {
    id: crypto.randomUUID(),
    customerId,
    driverId: null,
    servicerId: null,
    serviceRegion,
    status: "PENDING",
    serviceTier,
    operationalWindow,
    serviceDate,
    quotedFeeCents,
    weightLimitPounds: 20,
    actualWeightPounds: null,
    weightVerified: false,
    waitPenaltyApplied: false,
    waitPenaltyCents: 0,
    doorWaitStartedAt: null,
    doorWaitExpiredAt: null,
    updatedAt: new Date().toISOString()
  };
}
