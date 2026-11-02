import { createContext, PropsWithChildren, useContext, useEffect, useState } from "react";

import { loginRequest, logoutRequest, refreshRequest, registerRequest } from "@/auth/api/authApi";
import { clearAccessToken, setAccessToken, setSessionExpiredHandler } from "@/auth/session/session";
import { getRefreshToken, removeRefreshToken, setRefreshToken } from "@/auth/session/tokenStore";

type AuthStatus = "loading" | "authenticated" | "unauthenticated";

type AuthContextValue = {
  status: AuthStatus;

  login: (email: string, password: string) => Promise<void>;

  register: (email: string, password: string) => Promise<void>;

  logout: () => Promise<void>;
};

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: PropsWithChildren) {
  const [status, setStatus] = useState<AuthStatus>("loading");

  useEffect(() => {
    async function restoreSession() {
      const refreshToken = await getRefreshToken();

      if (!refreshToken) {
        setStatus("unauthenticated");
        return;
      }

      try {
        const tokens = await refreshRequest({
          refreshToken,
        });

        setAccessToken(tokens.accessToken);
        await setRefreshToken(tokens.refreshToken);

        setStatus("authenticated");
      } catch {
        clearAccessToken();
        await removeRefreshToken();

        setStatus("unauthenticated");
      }
    }

    void restoreSession();
  }, []);

  useEffect(() => {
    setSessionExpiredHandler(() => {
      clearAccessToken();
      void removeRefreshToken();

      setStatus("unauthenticated");
    });

    return () => {
      setSessionExpiredHandler(null);
    };
  }, []);

  async function login(email: string, password: string) {
    const tokens = await loginRequest({
      email,
      password,
    });

    setAccessToken(tokens.accessToken);
    await setRefreshToken(tokens.refreshToken);

    setStatus("authenticated");
  }

  async function register(email: string, password: string) {
    const tokens = await registerRequest({
      email,
      password,
    });

    setAccessToken(tokens.accessToken);
    await setRefreshToken(tokens.refreshToken);

    setStatus("authenticated");
  }

  async function logout() {
    const refreshToken = await getRefreshToken();

    try {
      if (refreshToken) {
        await logoutRequest({
          refreshToken,
        });
      }
    } finally {
      clearAccessToken();
      await removeRefreshToken();

      setStatus("unauthenticated");
    }
  }

  return (
    <AuthContext.Provider
      value={{
        status,
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error("useAuth must be used inside AuthProvider");
  }

  return context;
}
