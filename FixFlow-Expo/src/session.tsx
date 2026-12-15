import * as SecureStore from "expo-secure-store";
import { createContext, useCallback, useContext, useEffect, useRef, useState, type PropsWithChildren } from "react";
import { ApiError, errorMessage, fetchApi, type Credentials, type Registration, type Session, type User } from "./api";

const sessionKey = "fixflow.session";
type StoredSession = Omit<Session, "user">;
type SessionState = { status: "loading" } | { status: "unavailable"; message: string } |
  { status: "signedOut" } | { status: "signedIn"; session: Session };
type SessionContextValue = {
  state: SessionState;
  restore: () => Promise<void>;
  login: (body: Credentials) => Promise<void>;
  register: (body: Registration) => Promise<void>;
  logout: () => Promise<void>;
  request: <T>(path: string, options?: { method?: string; body?: object }) => Promise<T>;
};

const SessionContext = createContext<SessionContextValue | null>(null);

export function SessionProvider({ children }: PropsWithChildren) {
  const [state, setState] = useState<SessionState>({ status: "loading" });
  const active = useRef<Session | null>(null);

  const signOut = useCallback(async () => {
    const previous = active.current;
    active.current = null;
    try {
      await SecureStore.deleteItemAsync(sessionKey);
    } catch (error) {
      active.current = previous;
      throw error;
    }
    setState({ status: "signedOut" });
  }, []);

  const logout = useCallback(async () => {
    const session = active.current;
    await signOut();
    if (session) {
      void fetchApi("/auth/logout", { method: "POST", token: session.token }).catch(() => {});
    }
  }, [signOut]);

  const restore = useCallback(async () => {
    setState({ status: "loading" });
    try {
      const value = await SecureStore.getItemAsync(sessionKey);
      if (!value) {
        setState({ status: "signedOut" });
        return;
      }
      let stored: StoredSession | null = null;
      try {
        stored = JSON.parse(value);
      } catch {
        // A malformed record cannot be used to restore a session.
      }
      if (typeof stored?.token !== "string" || !(Date.parse(stored.expiresAt) > Date.now())) {
        await signOut();
        return;
      }
      const user = await fetchApi<User>("/auth/me", { token: stored.token });
      const session = { ...stored, user };
      active.current = session;
      setState({ status: "signedIn", session });
    } catch (error) {
      if (error instanceof ApiError && error.status === 401) {
        try {
          await signOut();
        } catch (failure) {
          setState({ status: "unavailable", message: errorMessage(failure) });
        }
      } else {
        setState({ status: "unavailable", message: errorMessage(error) });
      }
    }
  }, [signOut]);

  useEffect(() => { void restore(); }, [restore]);

  const authenticate = useCallback(async (path: string, body: Credentials | Registration) => {
    const session = await fetchApi<Session>(path, { method: "POST", body });
    const { token, expiresAt } = session;
    await SecureStore.setItemAsync(sessionKey, JSON.stringify({ token, expiresAt }));
    active.current = session;
    setState({ status: "signedIn", session });
  }, []);

  const request = useCallback(async <T,>(path: string, options?: { method?: string; body?: object }) => {
    const session = active.current;
    if (!session) throw new ApiError("Inicia sesión para continuar.", 401);
    try {
      return await fetchApi<T>(path, { ...options, token: session.token });
    } catch (error) {
      if (error instanceof ApiError && error.status === 401 && active.current === session) {
        await signOut().catch(() => {});
      }
      throw error;
    }
  }, [signOut]);

  return (
    <SessionContext.Provider value={{
      state,
      restore,
      login: (body) => authenticate("/auth/login", body),
      register: (body) => authenticate("/auth/register", body),
      logout,
      request,
    }}>
      {children}
    </SessionContext.Provider>
  );
}

export function useSession() {
  const session = useContext(SessionContext);
  if (!session) throw new Error("SessionProvider is missing");
  return session;
}
