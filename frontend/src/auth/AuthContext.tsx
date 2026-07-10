import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from "react";
import { useTranslation } from "react-i18next";
import { api, getStoredToken, setStoredToken, UNAUTHORIZED_EVENT } from "../lib/apiClient";
import type { SupportedLanguage } from "../i18n";

export interface CurrentUser {
  id: string;
  email: string;
  displayName: string;
  avatarUrl: string | null;
  preferredLocale: string;
}

interface AuthContextValue {
  user: CurrentUser | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  loginWithGoogleIdToken: (idToken: string) => Promise<void>;
  logout: () => void;
  updateUser: (user: CurrentUser) => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<CurrentUser | null>(null);
  const [isLoading, setIsLoading] = useState(() => getStoredToken() !== null);
  const { i18n } = useTranslation();

  useEffect(() => {
    const token = getStoredToken();
    if (!token) {
      return;
    }
    api
      .get<CurrentUser>("/api/users/me")
      .then(setUser)
      .catch(() => setStoredToken(null))
      .finally(() => setIsLoading(false));
  }, []);

  useEffect(() => {
    function handleUnauthorized() {
      setUser(null);
    }
    window.addEventListener(UNAUTHORIZED_EVENT, handleUnauthorized);
    return () => window.removeEventListener(UNAUTHORIZED_EVENT, handleUnauthorized);
  }, []);

  const loginWithGoogleIdToken = useCallback(
    async (idToken: string) => {
      const response = await api.post<{ token: string; user: CurrentUser }>("/api/auth/google", {
        idToken,
        locale: i18n.language,
      });
      setStoredToken(response.token);
      setUser(response.user);
      if (response.user.preferredLocale) {
        void i18n.changeLanguage(response.user.preferredLocale.toLowerCase() as SupportedLanguage);
      }
    },
    [i18n],
  );

  const logout = useCallback(() => {
    setStoredToken(null);
    setUser(null);
  }, []);

  const updateUser = useCallback((next: CurrentUser) => setUser(next), []);

  const value = useMemo<AuthContextValue>(
    () => ({ user, isAuthenticated: user !== null, isLoading, loginWithGoogleIdToken, logout, updateUser }),
    [user, isLoading, loginWithGoogleIdToken, logout, updateUser],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
}
