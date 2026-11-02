package io.github.neoZanders.replere.feature.auth.refreshtoken;

import io.github.neoZanders.replere.common.error.Error;
import io.github.neoZanders.replere.common.error.ErrorCode;
import io.github.neoZanders.replere.common.result.Result;
import io.github.neoZanders.replere.feature.auth.security.JwtProperties;
import io.github.neoZanders.replere.feature.user.domain.User;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

  private static final int TOKEN_BYTES = 32;

  private final io.github.neoZanders.replere.feature.auth.refreshtoken.RefreshTokenRepository
      refreshTokenRepository;
  private final JwtProperties jwtProperties;
  private final Clock clock;

  private final SecureRandom secureRandom = new SecureRandom();

  public io.github.neoZanders.replere.feature.auth.refreshtoken.IssuedRefreshToken issue(
      User user) {
    Instant now = clock.instant();

    String rawToken = generateToken();
    String tokenHash = hashToken(rawToken);

    io.github.neoZanders.replere.feature.auth.refreshtoken.RefreshToken refreshToken =
        io.github.neoZanders.replere.feature.auth.refreshtoken.RefreshToken.of(
            user, tokenHash, now.plus(jwtProperties.refreshTokenTtl()), now);

    refreshTokenRepository.save(refreshToken);

    return new io.github.neoZanders.replere.feature.auth.refreshtoken.IssuedRefreshToken(
        user, rawToken);
  }

  public Result<io.github.neoZanders.replere.feature.auth.refreshtoken.IssuedRefreshToken> rotate(
      String rawToken) {
    if (rawToken == null || rawToken.isBlank()) {
      return Result.error(Error.of(ErrorCode.INVALID_REFRESH_TOKEN));
    }

    String tokenHash = hashToken(rawToken);

    var maybeToken = refreshTokenRepository.findByTokenHashWithUserForUpdate(tokenHash);

    if (maybeToken.isEmpty()) {
      return Result.error(Error.of(ErrorCode.REFRESH_TOKEN_NOT_FOUND));
    }

    io.github.neoZanders.replere.feature.auth.refreshtoken.RefreshToken current = maybeToken.get();
    Instant now = clock.instant();

    if (current.isRevoked()) {
      return Result.error(Error.of(ErrorCode.REFRESH_TOKEN_REVOKED));
    }

    if (current.isExpired(now)) {
      return Result.error(Error.of(ErrorCode.REFRESH_TOKEN_EXPIRED));
    }

    current.revoke(now);

    return Result.ok(issue(current.getUser()));
  }

  public void revoke(String rawToken) {
    if (rawToken == null || rawToken.isBlank()) {
      return;
    }

    String tokenHash = hashToken(rawToken);

    refreshTokenRepository
        .findByTokenHash(tokenHash)
        .ifPresent(token -> token.revoke(clock.instant()));
  }

  public void revokeAllForUser(UUID userId) {
    refreshTokenRepository.revokeAllByUserId(userId, clock.instant());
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
      throw new IllegalStateException("SHA-256 is unavailable", exception);
    }
  }
}
