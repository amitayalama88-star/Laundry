import { FormEvent, useEffect, useState } from "react";
import { CheckCircle2, Inbox, MessageSquareText, RefreshCw, WashingMachine } from "lucide-react";
import type { OrderEvent, OrderSummary } from "../api/types";
import { claimServicerJob, getServicerQueue, markServicerReady } from "../api/laundroApi";
import { OrderCard } from "../components/OrderCard";
import { useAuth } from "../context/AuthContext";
import { demoOrders, mergeOrderEvent } from "../lib/demoData";
import { formatDateTime } from "../lib/format";
import { useRealtimeTopic } from "../realtime/useRealtimeTopic";

export function ServicerWorkspace() {
  const { user } = useAuth();
  const [queue, setQueue] = useState<OrderSummary[]>([]);
  const [claimOrderId, setClaimOrderId] = useState("");
  const [status, setStatus] = useState<string | null>(null);

  useEffect(() => {
    if (!user) {
      return;
    }

    getServicerQueue(user.id)
      .then(setQueue)
      .catch(() => setQueue(demoOrders.filter((order) => order.status === "IN_PROGRESS_AT_LAUNDROMAT")));
  }, [user]);

  useRealtimeTopic<OrderEvent>(
    user ? `/topic/servicers/${user.id}/queue` : null,
    (event) => {
      setQueue((current) => mergeOrderEvent(current, event).filter((order) => order.status === "IN_PROGRESS_AT_LAUNDROMAT"));
      setStatus(event.message);
    },
    Boolean(user)
  );

  const handleClaim = async (event: FormEvent) => {
    event.preventDefault();
    if (!user || !claimOrderId) {
      return;
    }

    try {
      const claimed = await claimServicerJob(claimOrderId, user.id);
      setQueue((current) => [claimed, ...current.filter((order) => order.id !== claimed.id)]);
      setClaimOrderId("");
      setStatus("Job claimed into the active wash queue.");
    } catch (error) {
      setStatus(error instanceof Error ? error.message : "Unable to claim job.");
    }
  };

  const handleReady = async (orderId: string) => {
    try {
      await markServicerReady(orderId);
      setQueue((current) => current.filter((order) => order.id !== orderId));
      setStatus("Network alerted for evening driver pickup.");
    } catch (error) {
      setQueue((current) => current.filter((order) => order.id !== orderId));
      setStatus(error instanceof Error ? error.message : "Marked ready in local preview.");
    }
  };

  return (
    <div className="workspace-page">
      <header className="page-header">
        <div>
          <p className="eyebrow">Servicer</p>
          <h1>Fulfillment Queue</h1>
        </div>
        <button className="icon-button" onClick={() => window.location.reload()} type="button" title="Refresh">
          <RefreshCw size={19} aria-hidden="true" />
        </button>
      </header>

      <section className="split-layout compact">
        <form className="panel form-stack" onSubmit={handleClaim}>
          <div className="section-title">
            <MessageSquareText size={20} aria-hidden="true" />
            <h2>SMS Claim</h2>
          </div>
          <label>
            Order ID
            <input value={claimOrderId} onChange={(event) => setClaimOrderId(event.target.value)} />
          </label>
          <button className="icon-text-button" type="submit">
            <Inbox size={17} aria-hidden="true" />
            Claim
          </button>
          {status && <p className="status-text">{status}</p>}
        </form>

        <div className="panel stat-strip">
          <div>
            <strong>{queue.length}</strong>
            <span>Active batches</span>
          </div>
          <div>
            <strong>YES</strong>
            <span>Inbound keyword</span>
          </div>
          <div>
            <strong>Live</strong>
            <span>Queue updates</span>
          </div>
        </div>
      </section>

      <section className="kanban">
        <div className="kanban-column">
          <div className="section-title">
            <WashingMachine size={20} aria-hidden="true" />
            <h2>In Wash</h2>
          </div>
          {queue.length === 0 && <p className="empty-state">No claimed batches.</p>}
          {queue.map((order) => (
            <article className="queue-item" key={order.id}>
              <OrderCard order={order} />
              <div className="queue-footer">
                <span className="muted">Updated {formatDateTime(order.updatedAt)}</span>
                <button className="icon-text-button" onClick={() => handleReady(order.id)} type="button">
                  <CheckCircle2 size={17} aria-hidden="true" />
                  Ready
                </button>
              </div>
            </article>
          ))}
        </div>
      </section>
    </div>
  );
}
