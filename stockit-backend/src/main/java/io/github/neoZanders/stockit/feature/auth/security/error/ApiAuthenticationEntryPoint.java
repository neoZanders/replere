package io.github.neoZanders.stockit.feature.auth.security.error;

import io.github.neoZanders.stockit.common.error.Error;
import io.github.neoZanders.stockit.common.error.ErrorCode;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApiAuthenticationEntryPoint implements AuthenticationEntryPoint {

  private final SecurityErrorResponseConstructor constructor;

  @Override
  public void commence(
      HttpServletRequest request,
      HttpServletResponse response,
      AuthenticationException authException)
      throws IOException, ServletException {

    constructor.construct(response, Error.of(ErrorCode.UNAUTHORIZED));
  }
}
