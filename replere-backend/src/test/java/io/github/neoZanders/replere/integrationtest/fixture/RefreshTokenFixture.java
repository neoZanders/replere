package io.github.neoZanders.replere.integrationtest.fixture;

import io.github.neoZanders.replere.feature.auth.refreshtoken.RefreshToken;
import io.github.neoZanders.replere.feature.auth.refreshtoken.RefreshTokenRepository;
import io.github.neoZanders.replere.feature.user.domain.User;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RefreshTokenFixture {

  private static final int TOKEN_BYTES = 32;

  private final RefreshTokenRepository refreshTokenRepository;
  private final Clock clock;

  private final SecureRandom secureRandom = new SecureRandom();

  public CreatedRefreshToken createValid(User user) {
    Instant now = clock.instant();

    return create(user, now, now.plus(Duration.ofDays(1)), false);
  }

  public CreatedRefreshToken createExpired(User user) {
    Instant now = clock.instant();

    return create(user, now.minus(Duration.ofDays(2)), now.minus(Duration.ofDays(1)), false);
  }

  public CreatedRefreshToken createRevoked(User user) {
    Instant now = clock.instant();

    return create(user, now.minus(Duration.ofHours(1)), now.plus(Duration.ofDays(1)), true);
  }

  private CreatedRefreshToken create(
      User user, Instant createdAt, Instant expiresAt, boolean revoked) {

    String rawToken = generateToken();

    RefreshToken refreshToken = RefreshToken.of(user, hashToken(rawToken), expiresAt, createdAt);

    if (revoked) {
      refreshToken.revoke(clock.instant());
    }

    RefreshToken saved = refreshTokenRepository.saveAndFlush(refreshToken);

    return new CreatedRefreshToken(rawToken, saved);
  }

  private String generateToken() {
    byte[] bytes = new byte[TOKEN_BYTES];
    secureRandom.nextBytes(bytes);

    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  private String hashToken(String rawToken) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");

      byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));

      return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException(exception);
    }
  }

  public record CreatedRefreshToken(String rawToken, RefreshToken entity) {}
}
