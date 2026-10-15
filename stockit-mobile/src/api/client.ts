import axios, {
    AxiosError,
    InternalAxiosRequestConfig,
} from "axios";

import {
    clearAccessToken,
    getAccessToken,
    notifySessionExpired,
    setAccessToken,
} from "@/auth/session/session";

import {
    getRefreshToken,
    removeRefreshToken,
    setRefreshToken,
} from "@/auth/session/tokenStore";

import type { AuthTokens } from "@/auth/types/auth";

const API_URL = process.env.EXPO_PUBLIC_API_URL;

if (!API_URL) {
    throw new Error("EXPO_PUBLIC_API_URL is not configured");
}

export const publicClient = axios.create({
    baseURL: API_URL,
    timeout: 10_000,
    headers: {
        "Content-Type": "application/json",
    },
});

export const apiClient = axios.create({
    baseURL: API_URL,
    timeout: 10_000,
    headers: {
        "Content-Type": "application/json",
    },
});

apiClient.interceptors.request.use(
    (config) => {
        const accessToken = getAccessToken();

        if (accessToken) {
            config.headers.Authorization = `Bearer ${accessToken}`;
        }

        return config;
    },
    (error) => Promise.reject(error),
);

type RetryableRequestConfig = InternalAxiosRequestConfig & {
    _retry?: boolean;
};

let refreshPromise: Promise<string | null> | null = null;

async function clearSession(): Promise<void> {
    clearAccessToken();
    await removeRefreshToken();
    notifySessionExpired();
}

export async function refreshSession(): Promise<string | null> {
    if (refreshPromise) {
        return refreshPromise;
    }

    refreshPromise = (async () => {
        const refreshToken = await getRefreshToken();

        if (!refreshToken) {
            return null;
        }

        try {
            const response = await publicClient.post<AuthTokens>(
                "/api/auth/refresh",
                {
                    refreshToken,
                },
            );

            await setRefreshToken(response.data.refreshToken);
            setAccessToken(response.data.accessToken);

            return response.data.accessToken;
        } catch {
            await clearSession();
            return null;
        } finally {
            refreshPromise = null;
        }
    })();

    return refreshPromise;
}

apiClient.interceptors.response.use(
    (response) => response,

    async (error: AxiosError) => {
        const originalRequest =
            error.config as RetryableRequestConfig | undefined;

        if (
            error.response?.status !== 401 ||
            !originalRequest
        ) {
            return Promise.reject(error);
        }

        if (originalRequest._retry) {
            await clearSession();
            return Promise.reject(error);
        }

        originalRequest._retry = true;

        const newAccessToken = await refreshSession();

        if (!newAccessToken) {
            return Promise.reject(error);
        }

        originalRequest.headers.Authorization =
            `Bearer ${newAccessToken}`;

        return apiClient(originalRequest);
    },
);