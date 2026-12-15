import { Platform } from "react-native";

export type Role = "REQUESTER" | "SERVICE_PROVIDER";
export type User = {
  id: string;
  fullName: string;
  email: string;
  role: Role;
  createdAt: string;
};
export type Session = { user: User; token: string; expiresAt: string };
export type ServiceInput = {
  title: string;
  description: string;
  category: string;
  imageUrl: string;
  priceEstimate: string;
  durationEstimate: string;
};
export type Service = ServiceInput & {
  id: string;
  providerId: string;
  providerName: string;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
};
export type RequestStatus = "PENDING" | "ACCEPTED" | "IN_PROGRESS" | "COMPLETED" | "REJECTED" | "CANCELLED";
export type RequestAction = "accept" | "reject" | "cancel" | "start" | "complete";
export type ServiceRequest = {
  id: string;
  serviceId: string;
  serviceTitle: string;
  requesterId: string;
  requesterName: string;
  providerId: string;
  providerName: string;
  description: string;
  address: string;
  status: RequestStatus;
  paymentMethod: string | null;
  paymentReference: string | null;
  paymentConfirmedAt: string | null;
  createdAt: string;
  updatedAt: string;
};
export type HistoryEvent = {
  id: string;
  newStatus: RequestStatus;
  changedByName: string;
  changedAt: string;
};
export type AppNotification = {
  id: string;
  title: string;
  message: string;
  requestId: string | null;
  createdAt: string;
  readAt: string | null;
};
export type Credentials = { email: string; password: string };
export type Registration = Credentials & { fullName: string; role: Role };

export class ApiError extends Error {
  constructor(message: string, readonly status?: number) {
    super(message);
  }
}

export function errorMessage(error: unknown) {
  return error instanceof ApiError ? error.message : "No pudimos completar la operación. Intenta de nuevo.";
}

export async function fetchApi<T>(
  path: string,
  { method = "GET", body, token }: { method?: string; body?: object; token?: string } = {},
): Promise<T> {
  const localHost = Platform.OS === "android" ? "10.0.2.2" : "localhost";
  const configured = process.env.EXPO_PUBLIC_API_URL?.trim();
  const base = configured || (__DEV__ ? `http://${localHost}:3000/api` : "");
  if (!base || (!__DEV__ && !base.startsWith("https://"))) {
    throw new ApiError("La dirección segura del servidor no está configurada.");
  }

  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), 12_000);
  try {
    const response = await fetch(`${base.replace(/\/+$/, "")}${path}`, {
      method,
      headers: {
        Accept: "application/json",
        ...(body && { "Content-Type": "application/json" }),
        ...(token && { Authorization: `Bearer ${token}` }),
      },
      body: body && JSON.stringify(body),
      signal: controller.signal,
    });
    if (response.status === 204) return undefined as T;
    const payload = await response.json().catch(() => null);
    if (!response.ok) {
      const message = typeof payload?.error === "string" ? payload.error : "El servidor no pudo completar la operación.";
      throw new ApiError(message, response.status);
    }
    if (payload === null) throw new ApiError("El servidor devolvió una respuesta inesperada.");
    return payload as T;
  } catch (error) {
    if (error instanceof ApiError) throw error;
    throw new ApiError("No pudimos conectar con FixFlow. Verifica tu conexión e intenta de nuevo.");
  } finally {
    clearTimeout(timeout);
  }
}

export function entityPath(collection: "services" | "requests", id: string) {
  return `/${collection}/${encodeURIComponent(id)}`;
}
