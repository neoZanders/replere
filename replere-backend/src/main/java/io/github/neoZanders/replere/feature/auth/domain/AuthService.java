package io.github.neoZanders.replere.feature.auth.domain;

import io.github.neoZanders.replere.common.error.Error;
import io.github.neoZanders.replere.common.error.ErrorCode;
import io.github.neoZanders.replere.common.result.Result;
import io.github.neoZanders.replere.common.result.TransactionalResult;
import io.github.neoZanders.replere.feature.auth.api.response.AuthResponse;
import io.github.neoZanders.replere.feature.auth.refreshtoken.*;
import io.github.neoZanders.replere.feature.auth.security.*;
import io.github.neoZanders.replere.feature.user.domain.User;
import io.github.neoZanders.replere.feature.user.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserRepository userRepository;

  private final PasswordEncoder passwordEncoder;

  private final AuthenticationManager authenticationManager;

  private final AccessTokenService accessTokenService;

  private final RefreshTokenService refreshTokenService;

  @Transactional
  public TransactionalResult<AuthResponse> register(String email, String password) {
    String normalizedEmail = User.normalizeEmail(email);
    if (userRepository.existsByEmail(normalizedEmail)) {
      return TransactionalResult.error(Error.of(ErrorCode.EMAIL_TAKEN));
    }
    User user = User.of(normalizedEmail, passwordEncoder.encode(password));
    try {
      userRepository.saveAndFlush(user);
    } catch (DataIntegrityViolationException exception) {
      return TransactionalResult.rollbackFor(Error.of(ErrorCode.EMAIL_TAKEN));
    }
    return TransactionalResult.ok(AuthResponse.of(issueTokens(user)));
  }

  @Transactional
  public TransactionalResult<AuthResponse> login(String email, String password) {
    String normalizedEmail = User.normalizeEmail(email);
    Authentication authentication;
    try {
      authentication =
          authenticationManager.authenticate(
              new UsernamePasswordAuthenticationToken(normalizedEmail, password));
    } catch (AuthenticationException exception) {
      return TransactionalResult.error(Error.of(ErrorCode.INVALID_CREDENTIALS));
    }
    UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
    var maybeUser = userRepository.findById(principal.userId());
    if (maybeUser.isEmpty()) {
      return TransactionalResult.error(Error.of(ErrorCode.INVALID_CREDENTIALS));
    }
    return TransactionalResult.ok(AuthResponse.of(issueTokens(maybeUser.get())));
  }

  @Transactional
  public TransactionalResult<AuthResponse> refresh(String rawRefreshToken) {
    Result<IssuedRefreshToken> rotation = refreshTokenService.rotate(rawRefreshToken);
    if (rotation.isError()) {
      return TransactionalResult.error(rotation.getErrors());
    }
    IssuedRefreshToken refreshToken = rotation.getValue();
    return TransactionalResult.ok(
        AuthResponse.of(
            new AuthTokens(
                accessTokenService.issue(refreshToken.user()),
                refreshToken.value(),
                accessTokenService.expiresInSeconds())));
  }

  @Transactional
  public TransactionalResult<Void> logout(String rawRefreshToken) {
    refreshTokenService.revoke(rawRefreshToken);
    return TransactionalResult.ok();
  }

  private AuthTokens issueTokens(User user) {
    IssuedRefreshToken refreshToken = refreshTokenService.issue(user);
    return new AuthTokens(
        accessTokenService.issue(user),
        refreshToken.value(),
        accessTokenService.expiresInSeconds());
  }
}
