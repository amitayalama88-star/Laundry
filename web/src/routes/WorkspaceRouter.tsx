import { FormEvent, useState } from "react";
import { KeyRound, Loader2, ShieldCheck, Store, UserRound } from "lucide-react";
import { AdminDashboard } from "../admin/AdminDashboard";
import { AppShell } from "../components/AppShell";
import { Badge } from "../components/Badge";
import { useAuth } from "../context/AuthContext";
import { CustomerDashboard } from "../customer/CustomerDashboard";
import { ServicerWorkspace } from "../servicer/ServicerWorkspace";

export function WorkspaceRouter() {
  const { user, activePersona } = useAuth();

  if (!user) {
    return <LoginScreen />;
  }

  return (
    <AppShell>
      {activePersona === "customer" && <CustomerDashboard />}
      {activePersona === "servicer" && <ServicerWorkspace />}
      {activePersona === "admin" && <AdminDashboard />}
    </AppShell>
  );
}

function LoginScreen() {
  const { requestOtp, verifyOtp, signInDemo } = useAuth();
  const [email, setEmail] = useState("customer@laundro.com");
  const [displayName, setDisplayName] = useState("Mina Customer");
  const [otp, setOtp] = useState("");
  const [issuedOtp, setIssuedOtp] = useState<string | null>(null);
  const [status, setStatus] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const handleRequest = async (event: FormEvent) => {
    event.preventDefault();
    setBusy(true);
    setStatus(null);
    try {
      const code = await requestOtp(email, displayName);
      setIssuedOtp(code);
      setOtp(code);
    } catch (error) {
      setStatus(error instanceof Error ? error.message : "OTP request failed.");
    } finally {
      setBusy(false);
    }
  };

  const handleVerify = async () => {
    setBusy(true);
    setStatus(null);
    try {
      await verifyOtp(email, otp);
    } catch (error) {
      setStatus(error instanceof Error ? error.message : "OTP verification failed.");
    } finally {
      setBusy(false);
    }
  };

  return (
    <main className="login-layout">
      <section className="login-panel">
        <div className="brand login-brand">
          <span className="brand-mark" aria-hidden="true">
            <KeyRound size={24} />
          </span>
          <span>
            <strong>Laundro</strong>
            <small>Unified Workspace</small>
          </span>
        </div>

        <form className="form-stack" onSubmit={handleRequest}>
          <label>
            Email
            <input value={email} onChange={(event) => setEmail(event.target.value)} type="email" required />
          </label>
          <label>
            Display name
            <input value={displayName} onChange={(event) => setDisplayName(event.target.value)} required />
          </label>
          <button className="icon-text-button" disabled={busy} type="submit">
            {busy ? <Loader2 className="spin" size={17} /> : <KeyRound size={17} />}
            Request OTP
          </button>
        </form>

        {issuedOtp && (
          <div className="inline-callout">
            <Badge status="LIVE" />
            <strong>{issuedOtp}</strong>
          </div>
        )}

        <div className="form-stack">
          <label>
            6-digit OTP
            <input value={otp} inputMode="numeric" onChange={(event) => setOtp(event.target.value)} />
          </label>
          <button className="icon-text-button" disabled={busy || otp.length < 6} onClick={handleVerify} type="button">
            <ShieldCheck size={17} />
            Verify
          </button>
        </div>

        {status && <p className="error-text">{status}</p>}

        <div className="demo-row" aria-label="Demo sessions">
          <button className="secondary" onClick={() => signInDemo("customer")} type="button">
            <UserRound size={17} />
            Customer
          </button>
          <button className="secondary" onClick={() => signInDemo("servicer")} type="button">
            <Store size={17} />
            Servicer
          </button>
          <button className="secondary" onClick={() => signInDemo("admin")} type="button">
            <ShieldCheck size={17} />
            Admin
          </button>
        </div>
      </section>
    </main>
  );
}
