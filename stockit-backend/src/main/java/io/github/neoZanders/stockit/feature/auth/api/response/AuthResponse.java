package io.github.neoZanders.stockit.feature.auth.api.response;

import io.github.neoZanders.stockit.feature.auth.domain.AuthTokens;

public record AuthResponse(String accessToken, String refreshToken, long expiresIn) {

  public static AuthResponse from(AuthTokens tokens) {
    return new AuthResponse(tokens.accessToken(), tokens.refreshToken(), tokens.expiresInSeconds());
  }
}
