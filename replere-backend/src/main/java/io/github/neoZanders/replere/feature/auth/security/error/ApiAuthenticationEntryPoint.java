package io.github.neoZanders.replere.feature.auth.security.error;

import io.github.neoZanders.replere.common.error.Error;
import io.github.neoZanders.replere.common.error.ErrorCode;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApiAuthenticationEntryPoint implements AuthenticationEntryPoint {

  private final io.github
          .neoZanders
          .replere
          .feature
          .auth
          .security
          .error
          .SecurityErrorResponseConstructor
      constructor;

  @Override
  public void commence(
      HttpServletRequest request,
      HttpServletResponse response,
      AuthenticationException authException)
      throws IOException, ServletException {

    constructor.construct(response, Error.of(ErrorCode.UNAUTHORIZED));
  }
}
