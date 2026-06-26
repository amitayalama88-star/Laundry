import { createContext, useContext, useMemo, useState } from "react";
import type { Persona, RoleName, UserResponse } from "../api/types";
import { requestOtp as requestOtpApi, verifyOtp as verifyOtpApi } from "../api/laundroApi";
import { demoAdmin, demoCustomer, demoServicer } from "../lib/demoData";

interface AuthContextValue {
  user: UserResponse | null;
  activePersona: Persona;
  availablePersonas: Persona[];
  setActivePersona: (persona: Persona) => void;
  requestOtp: (email: string, displayName: string) => Promise<string>;
  verifyOtp: (email: string, code: string) => Promise<void>;
  signInDemo: (persona: Persona) => void;
  signOut: () => void;
}

const storageKey = "laundro.web.session";
const AuthContext = createContext<AuthContextValue | null>(null);

const demoUsers: Record<Persona, UserResponse> = {
  customer: demoCustomer,
  servicer: demoServicer,
  admin: demoAdmin
};

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<UserResponse | null>(() => readStoredSession());
  const [activePersona, setActivePersonaState] = useState<Persona>(() =>
    preferredPersona(readStoredSession()?.roles, readStoredSession()?.email)
  );

  const availablePersonas = useMemo(() => personasFor(user), [user]);

  const setActivePersona = (persona: Persona) => {
    if (!availablePersonas.includes(persona)) {
      return;
    }
    setActivePersonaState(persona);
  };

  const signIn = (nextUser: UserResponse) => {
    setUser(nextUser);
    setActivePersonaState(preferredPersona(nextUser.roles, nextUser.email));
    window.localStorage.setItem(storageKey, JSON.stringify(nextUser));
  };

  const value: AuthContextValue = {
    user,
    activePersona,
    availablePersonas,
    setActivePersona,
    requestOtp: async (email, displayName) => {
      const response = await requestOtpApi(email, displayName);
      return response.otp;
    },
    verifyOtp: async (email, code) => {
      const response = await verifyOtpApi(email, code);
      signIn(response);
    },
    signInDemo: (persona) => signIn(demoUsers[persona]),
    signOut: () => {
      setUser(null);
      setActivePersonaState("customer");
      window.localStorage.removeItem(storageKey);
    }
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used inside AuthProvider.");
  }
  return context;
}

function readStoredSession() {
  try {
    const stored = window.localStorage.getItem(storageKey);
    return stored ? (JSON.parse(stored) as UserResponse) : null;
  } catch {
    return null;
  }
}

function personasFor(user: UserResponse | null): Persona[] {
  if (!user) {
    return [];
  }
  if (user.roles.includes("ADMIN") && user.email.toLowerCase() === "admin@laundro.com") {
    return ["admin"];
  }
  if (user.roles.includes("SERVICER")) {
    return ["servicer"];
  }
  return ["customer"];
}

function preferredPersona(roles: RoleName[] = [], email = ""): Persona {
  if (roles.includes("ADMIN") && email.toLowerCase() === "admin@laundro.com") {
    return "admin";
  }
  if (roles.includes("SERVICER")) {
    return "servicer";
  }
  return "customer";
}
