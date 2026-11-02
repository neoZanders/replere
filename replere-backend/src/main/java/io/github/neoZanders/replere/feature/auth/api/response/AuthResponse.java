package io.github.neoZanders.replere.feature.auth.api.response;

import io.github.neoZanders.replere.feature.auth.domain.AuthTokens;

public record AuthResponse(String accessToken, String refreshToken, long expiresIn) {

  public static AuthResponse from(AuthTokens tokens) {
    return new AuthResponse(tokens.accessToken(), tokens.refreshToken(), tokens.expiresInSeconds());
  }
}
