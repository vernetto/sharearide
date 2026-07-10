const API_BASE_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080";
const TOKEN_STORAGE_KEY = "sharearide.token";

export function getStoredToken(): string | null {
  return localStorage.getItem(TOKEN_STORAGE_KEY);
}

export function setStoredToken(token: string | null): void {
  if (token) {
    localStorage.setItem(TOKEN_STORAGE_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_STORAGE_KEY);
  }
}

/** Fired when a request comes back 401 so AuthContext can clear its state without a circular import. */
export const UNAUTHORIZED_EVENT = "sharearide:unauthorized";

export interface ApiFieldError {
  field: string;
  message: string;
}

export class ApiError extends Error {
  constructor(
    public readonly status: number,
    public readonly code: string,
    message: string,
    public readonly fieldErrors: ApiFieldError[] = [],
  ) {
    super(message);
    this.name = "ApiError";
  }
}

interface RequestOptions {
  method?: "GET" | "POST" | "PATCH" | "PUT" | "DELETE";
  body?: unknown;
  params?: Record<string, string | number | boolean | undefined | null>;
}

async function request<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const url = new URL(path, API_BASE_URL);
  if (options.params) {
    for (const [key, value] of Object.entries(options.params)) {
      if (value !== undefined && value !== null) {
        url.searchParams.set(key, String(value));
      }
    }
  }

  const token = getStoredToken();
  const headers: Record<string, string> = {
    "Accept-Language": localStorage.getItem("i18nextLng") ?? "en",
  };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  if (options.body !== undefined) {
    headers["Content-Type"] = "application/json";
  }

  const response = await fetch(url.toString(), {
    method: options.method ?? "GET",
    headers,
    body: options.body !== undefined ? JSON.stringify(options.body) : undefined,
  });

  if (response.status === 401) {
    setStoredToken(null);
    window.dispatchEvent(new Event(UNAUTHORIZED_EVENT));
  }

  if (!response.ok) {
    const raw = await response.text();
    let code = "UNKNOWN";
    let message = response.statusText;
    let fieldErrors: ApiFieldError[] = [];
    if (raw) {
      try {
        const parsed = JSON.parse(raw) as { code?: string; message?: string; fieldErrors?: ApiFieldError[] };
        code = parsed.code ?? code;
        message = parsed.message ?? message;
        fieldErrors = parsed.fieldErrors ?? [];
      } catch {
        // Non-JSON error body (e.g. a proxy error page) - fall back to the raw status text.
      }
    }
    throw new ApiError(response.status, code, message, fieldErrors);
  }

  if (response.status === 204) {
    return undefined as T;
  }
  const text = await response.text();
  return (text ? JSON.parse(text) : undefined) as T;
}

export const api = {
  get: <T>(path: string, params?: RequestOptions["params"]) => request<T>(path, { params }),
  post: <T>(path: string, body?: unknown) => request<T>(path, { method: "POST", body }),
  patch: <T>(path: string, body?: unknown) => request<T>(path, { method: "PATCH", body }),
  put: <T>(path: string, body?: unknown) => request<T>(path, { method: "PUT", body }),
  delete: <T>(path: string) => request<T>(path, { method: "DELETE" }),
};
