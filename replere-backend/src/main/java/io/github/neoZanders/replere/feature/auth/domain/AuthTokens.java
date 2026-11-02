package io.github.neoZanders.replere.feature.auth.domain;

public record AuthTokens(String accessToken, String refreshToken, long expiresInSeconds) {}
