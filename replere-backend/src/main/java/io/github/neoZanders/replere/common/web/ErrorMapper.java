package io.github.neoZanders.replere.common.web;

import io.github.neoZanders.replere.common.error.Error;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public final class ErrorMapper {

  public MappedError map(List<Error> errors) {
    if (errors == null || errors.isEmpty()) {
      throw new IllegalArgumentException("Cannot map an empty error list");
    }

    HttpStatus status = errors.getFirst().code().getStatus();

    return new MappedError(
        status, io.github.neoZanders.replere.common.web.ErrorResponse.of(status, errors));
  }

  public record MappedError(HttpStatus status, ErrorResponse response) {}
}
