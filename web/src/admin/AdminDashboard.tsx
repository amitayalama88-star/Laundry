import { FormEvent, useState } from "react";
import { Banknote, Ban, CircleDollarSign, RefreshCw, ShieldAlert, Undo2 } from "lucide-react";
import type { AuditEvent, TransactionResponse, TransactionType } from "../api/types";
import {
  createAdminAdjustment,
  moderateUser,
  removeServiceCenter,
  restoreUser
} from "../api/laundroApi";
import { Badge } from "../components/Badge";
import { demoAuditEvents } from "../lib/demoData";
import { formatDateTime, formatMoney } from "../lib/format";
import { useRealtimeTopic } from "../realtime/useRealtimeTopic";
import { useAuth } from "../context/AuthContext";

type ModerationAction = "evict-customer" | "suspend-driver" | "restore-user" | "remove-service-center";

export function AdminDashboard() {
  const { user } = useAuth();
  const [events, setEvents] = useState<AuditEvent[]>(demoAuditEvents);
  const [moderationAction, setModerationAction] = useState<ModerationAction>("evict-customer");
  const [targetId, setTargetId] = useState("");
  const [reason, setReason] = useState("");
  const [adminStatus, setAdminStatus] = useState<string | null>(null);
  const [adjustment, setAdjustment] = useState({
    customerId: "",
    orderId: "",
    type: "ADMIN_ADJUSTMENT" as Extract<TransactionType, "ADMIN_ADJUSTMENT" | "PARTIAL_REFUND">,
    amountCents: 1000,
    memo: "Manual customer support adjustment"
  });
  const [lastTransaction, setLastTransaction] = useState<TransactionResponse | null>(null);

  useRealtimeTopic<AuditEvent>("/topic/admin/events", (event) => {
    setEvents((current) => [event, ...current].slice(0, 40));
  });

  const handleModeration = async (event: FormEvent) => {
    event.preventDefault();
    if (!targetId || !user) {
      return;
    }

    try {
      if (moderationAction === "evict-customer") {
        const response = await moderateUser("customers", targetId, user.email);
        setAdminStatus(`${response.displayName} is ${response.accountStatus.toLowerCase()}.`);
      }
      if (moderationAction === "suspend-driver") {
        const response = await moderateUser("drivers", targetId, user.email);
        setAdminStatus(`${response.displayName} is ${response.accountStatus.toLowerCase()}.`);
      }
      if (moderationAction === "restore-user") {
        const response = await restoreUser(targetId, user.email);
        setAdminStatus(`${response.displayName} is ${response.accountStatus.toLowerCase()}.`);
      }
      if (moderationAction === "remove-service-center") {
        await removeServiceCenter(targetId, reason, user.email);
        setAdminStatus("Service center removed from active lookup.");
      }
    } catch (error) {
      setAdminStatus(error instanceof Error ? error.message : "Moderation command failed.");
    }
  };

  const handleAdjustment = async (event: FormEvent) => {
    event.preventDefault();
    if (!adjustment.customerId) {
      return;
    }

    try {
      const response = await createAdminAdjustment({
        customerId: adjustment.customerId,
        orderId: adjustment.orderId || undefined,
        type: adjustment.type,
        amountCents: adjustment.amountCents,
        memo: adjustment.memo
      });
      setLastTransaction(response);
    } catch (error) {
      setAdminStatus(error instanceof Error ? error.message : "Ledger adjustment failed.");
    }
  };

  return (
    <div className="workspace-page">
      <header className="page-header">
        <div>
          <p className="eyebrow">Admin</p>
          <h1>Control Panel</h1>
        </div>
        <Badge status="LIVE" />
      </header>

      <section className="admin-grid">
        <form className="panel form-stack" onSubmit={handleModeration}>
          <div className="section-title">
            <ShieldAlert size={20} aria-hidden="true" />
            <h2>Moderation</h2>
          </div>
          <label>
            Action
            <select value={moderationAction} onChange={(event) => setModerationAction(event.target.value as ModerationAction)}>
              <option value="evict-customer">Evict customer</option>
              <option value="suspend-driver">Suspend driver</option>
              <option value="restore-user">Restore user</option>
              <option value="remove-service-center">Remove service center</option>
            </select>
          </label>
          <label>
            Target ID
            <input value={targetId} onChange={(event) => setTargetId(event.target.value)} />
          </label>
          <label>
            Reason
            <textarea value={reason} onChange={(event) => setReason(event.target.value)} rows={3} />
          </label>
          <button className="icon-text-button danger" type="submit">
            {moderationAction === "restore-user" ? <Undo2 size={17} /> : <Ban size={17} />}
            Apply
          </button>
          {adminStatus && <p className="status-text">{adminStatus}</p>}
        </form>

        <form className="panel form-stack" onSubmit={handleAdjustment}>
          <div className="section-title">
            <Banknote size={20} aria-hidden="true" />
            <h2>Ledger</h2>
          </div>
          <div className="form-grid two">
            <label>
              Customer ID
              <input
                value={adjustment.customerId}
                onChange={(event) => setAdjustment((current) => ({ ...current, customerId: event.target.value }))}
              />
            </label>
            <label>
              Order ID
              <input
                value={adjustment.orderId}
                onChange={(event) => setAdjustment((current) => ({ ...current, orderId: event.target.value }))}
              />
            </label>
          </div>
          <div className="form-grid two">
            <label>
              Type
              <select
                value={adjustment.type}
                onChange={(event) =>
                  setAdjustment((current) => ({
                    ...current,
                    type: event.target.value as Extract<TransactionType, "ADMIN_ADJUSTMENT" | "PARTIAL_REFUND">
                  }))
                }
              >
                <option value="ADMIN_ADJUSTMENT">Adjustment</option>
                <option value="PARTIAL_REFUND">Partial refund</option>
              </select>
            </label>
            <label>
              Amount in cents
              <input
                min={1}
                value={adjustment.amountCents}
                onChange={(event) => setAdjustment((current) => ({ ...current, amountCents: Number(event.target.value) }))}
                type="number"
              />
            </label>
          </div>
          <label>
            Memo
            <textarea
              value={adjustment.memo}
              onChange={(event) => setAdjustment((current) => ({ ...current, memo: event.target.value }))}
              rows={3}
            />
          </label>
          <button className="icon-text-button" type="submit">
            <CircleDollarSign size={17} aria-hidden="true" />
            Post
          </button>
          {lastTransaction && (
            <p className="status-text">
              {lastTransaction.type} posted for {formatMoney(lastTransaction.amountCents)}.
            </p>
          )}
        </form>
      </section>

      <section className="panel">
        <div className="section-title">
          <RefreshCw size={20} aria-hidden="true" />
          <h2>Audit Stream</h2>
        </div>
        <div className="event-stream">
          {events.map((event) => (
            <article className="event-row" key={event.eventId}>
              <span>
                <strong>{event.eventType}</strong>
                <small>{event.sourceService}</small>
              </span>
              <p>{event.message}</p>
              <time>{formatDateTime(event.occurredAt)}</time>
            </article>
          ))}
        </div>
      </section>
    </div>
  );
}
