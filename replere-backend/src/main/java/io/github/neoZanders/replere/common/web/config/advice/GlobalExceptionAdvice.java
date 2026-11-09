package io.github.neoZanders.replere.common.web.config.advice;

import io.github.neoZanders.replere.common.error.Error;
import io.github.neoZanders.replere.common.error.ErrorCode;
import io.github.neoZanders.replere.common.web.ErrorMapper;
import io.github.neoZanders.replere.common.web.HttpResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionAdvice {

  private final ErrorMapper errorMapper;

  @ExceptionHandler({
    AuthenticationCredentialsNotFoundException.class,
    InsufficientAuthenticationException.class,
    UsernameNotFoundException.class
  })
  public HttpResponse<Error> handleAuthenticationProblems(AuthenticationException ex) {
    return HttpResponse.fromError(Error.of(ErrorCode.UNAUTHORIZED, ex.getMessage()), errorMapper);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public HttpResponse<Error> handleConstraintViolation(ConstraintViolationException ex) {
    var validationErrors =
        ex.getConstraintViolations().stream()
            .map(
                constraintViolation ->
                    Error.of(
                        ErrorCode.BAD_REQUEST,
                        constraintViolation.getMessage(),
                        constraintViolation.getPropertyPath().toString()))
            .toList();

    return HttpResponse.fromErrors(validationErrors, errorMapper);
  }
}
