package io.github.neoZanders.stockit.feature.auth.security.error;

import io.github.neoZanders.stockit.common.error.Error;
import io.github.neoZanders.stockit.common.error.ErrorCode;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApiAccessDeniedHandler implements AccessDeniedHandler {

  private final SecurityErrorResponseConstructor constructor;

  @Override
  public void handle(
      HttpServletRequest request,
      HttpServletResponse response,
      AccessDeniedException accessDeniedException)
      throws IOException, ServletException {

    constructor.construct(response, Error.of(ErrorCode.FORBIDDEN));
  }
}
