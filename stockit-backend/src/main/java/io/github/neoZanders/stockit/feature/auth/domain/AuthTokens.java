package io.github.neoZanders.stockit.feature.auth.domain;

public record AuthTokens(String accessToken, String refreshToken, long expiresInSeconds) {}
