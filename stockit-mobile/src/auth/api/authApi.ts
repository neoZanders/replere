import { publicClient } from "../../api/client";

import type {
    AuthTokens,
    LoginRequest,
    LogoutRequest,
    RegisterRequest,
} from "@/auth/types/auth";

export async function login(
    request: LoginRequest,
): Promise<AuthTokens> {
    const response = await publicClient.post<AuthTokens>(
        "/api/auth/login",
        request,
    );

    return response.data;
}

export async function register(
    request: RegisterRequest,
): Promise<AuthTokens> {
    const response = await publicClient.post<AuthTokens>(
        "/api/auth/register",
        request,
    );

    return response.data;
}

export async function logout(
    request: LogoutRequest,
): Promise<void> {
    await publicClient.post(
        "/api/auth/logout",
        request,
    );
}