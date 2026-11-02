package io.github.neoZanders.replere.feature.auth.api;

import io.github.neoZanders.replere.common.web.*;
import io.github.neoZanders.replere.feature.auth.api.request.*;
import io.github.neoZanders.replere.feature.auth.api.response.AuthResponse;
import io.github.neoZanders.replere.feature.auth.domain.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;

  @PostMapping("/register")
  public HttpResponse<AuthResponse> register(
      @RequestBody RegisterRequest request, ErrorMapper errorMapper) {
    return HttpResponse.fromResult(
        authService.register(request.email(), request.password()).map(AuthResponse::from),
        errorMapper);
  }

  @PostMapping("/login")
  public HttpResponse<AuthResponse> login(
      @RequestBody LoginRequest request, ErrorMapper errorMapper) {
    return HttpResponse.fromResult(
        authService.login(request.email(), request.password()).map(AuthResponse::from),
        errorMapper);
  }

  @PostMapping("/refresh")
  public HttpResponse<AuthResponse> refresh(
      @RequestBody RefreshTokenRequest request, ErrorMapper errorMapper) {
    return HttpResponse.fromResult(
        authService.refresh(request.refreshToken()).map(AuthResponse::from), errorMapper);
  }

  @PostMapping("/logout")
  public HttpResponse<Void> logout(
      @RequestBody RefreshTokenRequest request, ErrorMapper errorMapper) {
    return HttpResponse.fromResult(authService.logout(request.refreshToken()), errorMapper);
  }
}
