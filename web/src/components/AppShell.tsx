import { Home, LogOut, ShieldCheck, Store, Waves } from "lucide-react";
import type { Persona } from "../api/types";
import { useAuth } from "../context/AuthContext";
import { Badge } from "./Badge";

const personaConfig: Record<Persona, { label: string; icon: React.ReactNode }> = {
  customer: { label: "Customer", icon: <Home size={18} aria-hidden="true" /> },
  servicer: { label: "Servicer", icon: <Store size={18} aria-hidden="true" /> },
  admin: { label: "Admin", icon: <ShieldCheck size={18} aria-hidden="true" /> }
};

export function AppShell({ children }: { children: React.ReactNode }) {
  const { user, activePersona, availablePersonas, setActivePersona, signOut } = useAuth();

  return (
    <div className="workspace-shell">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-mark" aria-hidden="true">
            <Waves size={24} />
          </span>
          <span>
            <strong>Laundro</strong>
            <small>Live Ops</small>
          </span>
        </div>

        <nav className="persona-nav" aria-label="Workspace portals">
          {availablePersonas.map((persona) => (
            <button
              className={activePersona === persona ? "active" : ""}
              key={persona}
              onClick={() => setActivePersona(persona)}
              type="button"
            >
              {personaConfig[persona].icon}
              <span>{personaConfig[persona].label}</span>
            </button>
          ))}
        </nav>

        <div className="sidebar-user">
          <Badge status={user?.accountStatus ?? "OFFLINE"} />
          <strong>{user?.displayName}</strong>
          <small>{user?.email}</small>
          <button className="icon-text-button secondary" onClick={signOut} type="button">
            <LogOut size={17} aria-hidden="true" />
            Sign out
          </button>
        </div>
      </aside>
      <main className="workspace-main">{children}</main>
    </div>
  );
}
