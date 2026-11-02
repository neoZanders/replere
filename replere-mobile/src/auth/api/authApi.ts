import { publicClient } from "@/api/client";
import type {
  AuthTokens,
  LoginRequest,
  LogoutRequest,
  RefreshRequest,
  RegisterRequest,
} from "@/auth/types/auth";

export async function loginRequest(request: LoginRequest): Promise<AuthTokens> {
  const response = await publicClient.post<AuthTokens>("/api/auth/login", request);

  return response.data;
}

export async function registerRequest(request: RegisterRequest): Promise<AuthTokens> {
  const response = await publicClient.post<AuthTokens>("/api/auth/register", request);

  return response.data;
}

export async function refreshRequest(request: RefreshRequest): Promise<AuthTokens> {
  const response = await publicClient.post<AuthTokens>("/api/auth/refresh", request);

  return response.data;
}

export async function logoutRequest(request: LogoutRequest): Promise<void> {
  await publicClient.post("/api/auth/logout", request);
}
