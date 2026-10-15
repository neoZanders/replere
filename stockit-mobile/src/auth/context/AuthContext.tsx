import {
    createContext,
    ReactNode,
    useContext,
    useEffect,
    useMemo,
    useState,
} from "react";

import {
    login as loginRequest,
    logout as logoutRequest,
    register as registerRequest,
} from "../api/authApi";

import { refreshSession } from "@/api/client";

import {
    clearAccessToken,
    setAccessToken,
    setSessionExpiredHandler,
} from "../session/session";

import {
    getRefreshToken,
    removeRefreshToken,
    setRefreshToken,
} from "../session/tokenStore";

type AuthStatus =
    | "loading"
    | "authenticated"
    | "unauthenticated";

type AuthContextValue = {
    status: AuthStatus;
    login: (
        email: string,
        password: string,
    ) => Promise<void>;
    register: (
        email: string,
        password: string,
    ) => Promise<void>;
    logout: () => Promise<void>;
};

const AuthContext =
    createContext<AuthContextValue | null>(null);

type AuthProviderProps = {
    children: ReactNode;
};

export function AuthProvider({
                                 children,
                             }: AuthProviderProps) {
    const [status, setStatus] =
        useState<AuthStatus>("loading");

    useEffect(() => {
        setSessionExpiredHandler(() => {
            setStatus("unauthenticated");
        });

        return () => {
            setSessionExpiredHandler(null);
        };
    }, []);

    useEffect(() => {
        async function restoreSession() {
            const refreshToken =
                await getRefreshToken();

            if (!refreshToken) {
                setStatus("unauthenticated");
                return;
            }

            const accessToken =
                await refreshSession();

            if (!accessToken) {
                setStatus("unauthenticated");
                return;
            }

            setStatus("authenticated");
        }

        restoreSession();
    }, []);

    async function login(
        email: string,
        password: string,
    ): Promise<void> {
        const tokens = await loginRequest({
            email,
            password,
        });

        await setRefreshToken(
            tokens.refreshToken,
        );

        setAccessToken(tokens.accessToken);

        setStatus("authenticated");
    }

    async function register(
        email: string,
        password: string,
    ): Promise<void> {
        const tokens = await registerRequest({
            email,
            password,
        });

        await setRefreshToken(
            tokens.refreshToken,
        );

        setAccessToken(tokens.accessToken);

        setStatus("authenticated");
    }

    async function logout(): Promise<void> {
        const refreshToken =
            await getRefreshToken();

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

    const value = useMemo(
        () => ({
            status,
            login,
            register,
            logout,
        }),
        [status],
    );

    return (
        <AuthContext.Provider value={value}>
            {children}
        </AuthContext.Provider>
    );
}

export function useAuth(): AuthContextValue {
    const context = useContext(AuthContext);

    if (!context) {
        throw new Error(
            "useAuth must be used inside AuthProvider",
        );
    }

    return context;
}