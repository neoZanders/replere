package io.github.neoZanders.stockit.integrationtest.auth;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.neoZanders.stockit.feature.auth.api.request.LoginRequest;
import io.github.neoZanders.stockit.feature.auth.api.request.RefreshTokenRequest;
import io.github.neoZanders.stockit.feature.auth.api.request.RegisterRequest;
import io.github.neoZanders.stockit.feature.auth.refreshtoken.RefreshToken;
import io.github.neoZanders.stockit.feature.auth.refreshtoken.RefreshTokenRepository;
import io.github.neoZanders.stockit.feature.user.domain.User;
import io.github.neoZanders.stockit.feature.user.persistence.UserRepository;
import io.github.neoZanders.stockit.integrationtest.IntegrationTestBase;
import io.github.neoZanders.stockit.integrationtest.fixture.RefreshTokenFixture;
import io.github.neoZanders.stockit.integrationtest.fixture.RefreshTokenFixture.CreatedRefreshToken;
import io.github.neoZanders.stockit.integrationtest.fixture.UserFixture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthControllerIntegrationTest extends IntegrationTestBase {
  private static final String REGISTER_ENDPOINT = "/auth/register";

  @Autowired private UserFixture userFixture;

  @Autowired private RefreshTokenFixture refreshTokenFixture;

  @Autowired private UserRepository userRepository;

  @Autowired private RefreshTokenRepository refreshTokenRepository;

  @Autowired private PasswordEncoder passwordEncoder;

  @Test
  void testRegister__validRequest__returnsSuccess() {
    String email = "test@example.com";
    String password = "Password123!";

    RegisterRequest request = new RegisterRequest(email, password);

    asGuest()
        .body(request)
        .post(REGISTER_ENDPOINT)
        .then()
        .assertSuccess()
        .body("accessToken", not(blankOrNullString()))
        .body("refreshToken", not(blankOrNullString()))
        .body("expiresIn", greaterThan(0));

    User user = userRepository.findByEmail(email).orElseThrow();

    assertEquals(email, user.getEmail());

    assertTrue(passwordEncoder.matches(password, user.getPasswordHash()));

    assertEquals(1, refreshTokenRepository.count());
  }

  @Test
  void testRegister__emailAlreadyTaken__returnsConflict() {
    String email = "test@example.com";
    String password = "Password123!";
    userFixture.create(email, password);

    RegisterRequest request = new RegisterRequest(email, password);

    asGuest()
        .body(request)
        .post("/auth/register")
        .then()
        .assertConflict()
        .body("status", equalTo(409))
        .body("errors[0].code", equalTo("EMAIL_TAKEN"));

    assertEquals(1, userRepository.count());
  }

  @Test
  void testLogin__validCredentials__returnsSuccess() {
    String email = "test@example.com";
    String password = "Password123!";
    userFixture.create(email, password);

    LoginRequest request = new LoginRequest(email, password);

    asGuest()
        .body(request)
        .post("/auth/login")
        .then()
        .assertSuccess()
        .body("accessToken", not(blankOrNullString()))
        .body("refreshToken", not(blankOrNullString()))
        .body("expiresIn", greaterThan(0));

    assertEquals(1, refreshTokenRepository.count());
  }

  @Test
  void testLogin__incorrectPassword__returnsUnauthorized() {
    String email = "test@example.com";
    String password = "Password123!";
    userFixture.create(email, password);

    LoginRequest request = new LoginRequest(email, "wrong-password");

    asGuest()
        .body(request)
        .post("/auth/login")
        .then()
        .assertUnauthorized()
        .body("status", equalTo(401))
        .body("errors[0].code", equalTo("INVALID_CREDENTIALS"));

    assertEquals(0, refreshTokenRepository.count());
  }

  @Test
  void testLogin__unknownEmail__returnsUnauthorized() {
    String password = "Password123!";
    LoginRequest request = new LoginRequest("fake@example.com", password);

    asGuest()
        .body(request)
        .post("/auth/login")
        .then()
        .assertUnauthorized()
        .body("status", equalTo(401))
        .body("errors[0].code", equalTo("INVALID_CREDENTIALS"));

    assertEquals(0, refreshTokenRepository.count());
  }

  @Test
  void testRefresh__validRefreshToken__returnsNewTokens() {
    String email = "test@example.com";
    String password = "Password123!";
    User user = userFixture.create(email, password);

    CreatedRefreshToken refreshToken = refreshTokenFixture.createValid(user);

    RefreshTokenRequest request = new RefreshTokenRequest(refreshToken.rawToken());

    asGuest()
        .body(request)
        .post("/auth/refresh")
        .then()
        .assertSuccess()
        .body("accessToken", not(blankOrNullString()))
        .body("refreshToken", not(blankOrNullString()))
        .body("refreshToken", not(equalTo(refreshToken.rawToken())))
        .body("expiresIn", greaterThan(0));

    RefreshToken oldToken =
        refreshTokenRepository.findById(refreshToken.entity().getId()).orElseThrow();

    assertNotNull(oldToken.getRevokedAt());

    assertEquals(2, refreshTokenRepository.count());
  }

  @Test
  void testRefresh__expiredRefreshToken__returnsUnauthorized() {
    String email = "test@example.com";
    String password = "Password123!";
    User user = userFixture.create(email, password);

    CreatedRefreshToken refreshToken = refreshTokenFixture.createExpired(user);

    RefreshTokenRequest request = new RefreshTokenRequest(refreshToken.rawToken());

    asGuest()
        .body(request)
        .post("/auth/refresh")
        .then()
        .assertUnauthorized()
        .body("status", equalTo(401))
        .body("errors[0].code", equalTo("REFRESH_TOKEN_EXPIRED"));

    RefreshToken storedToken =
        refreshTokenRepository.findById(refreshToken.entity().getId()).orElseThrow();

    assertNull(storedToken.getRevokedAt());

    assertEquals(1, refreshTokenRepository.count());
  }

  @Test
  void testRefresh__revokedRefreshToken__returnsUnauthorized() {
    String email = "test@example.com";
    String password = "Password123!";
    User user = userFixture.create(email, password);

    CreatedRefreshToken refreshToken = refreshTokenFixture.createRevoked(user);

    RefreshTokenRequest request = new RefreshTokenRequest(refreshToken.rawToken());

    asGuest()
        .body(request)
        .post("/auth/refresh")
        .then()
        .assertUnauthorized()
        .body("status", equalTo(401))
        .body("errors[0].code", equalTo("REFRESH_TOKEN_REVOKED"));

    assertEquals(1, refreshTokenRepository.count());
  }

  @Test
  void testRefresh__unknownRefreshToken__returnsUnauthorized() {
    RefreshTokenRequest request = new RefreshTokenRequest("unknown-refresh-token");

    asGuest()
        .body(request)
        .post("/auth/refresh")
        .then()
        .assertUnauthorized()
        .body("status", equalTo(401))
        .body("errors[0].code", equalTo("REFRESH_TOKEN_NOT_FOUND"));

    assertEquals(0, refreshTokenRepository.count());
  }

  @Test
  void testLogout__validRefreshToken__returnsSuccessAndRevokesToken() {
    String email = "test@example.com";
    String password = "Password123!";
    User user = userFixture.create(email, password);

    CreatedRefreshToken refreshToken = refreshTokenFixture.createValid(user);

    RefreshTokenRequest request = new RefreshTokenRequest(refreshToken.rawToken());

    asGuest().body(request).post("/auth/logout").then().assertSuccess();

    RefreshToken storedToken =
        refreshTokenRepository.findById(refreshToken.entity().getId()).orElseThrow();

    assertNotNull(storedToken.getRevokedAt());
  }

  @Test
  void testLogout__unknownRefreshToken__returnsSuccess() {
    RefreshTokenRequest request = new RefreshTokenRequest("unknown-refresh-token");

    asGuest().body(request).post("/auth/logout").then().assertSuccess();

    assertEquals(0, refreshTokenRepository.count());
  }
}
