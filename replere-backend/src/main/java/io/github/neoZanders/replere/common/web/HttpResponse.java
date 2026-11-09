package io.github.neoZanders.replere.common.web;

import io.github.neoZanders.replere.common.error.Error;
import io.github.neoZanders.replere.common.result.Result;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public final class HttpResponse<T> extends ResponseEntity<Object> {

  private HttpResponse(Object body, HttpStatus status) {
    super(body, status);
  }

  public static <T> HttpResponse<T> fromResult(Result<T> result, ErrorMapper errorMapper) {
    Objects.requireNonNull(result);
    Objects.requireNonNull(errorMapper);

    if (result.isOk()) {
      return new HttpResponse<>(result.getValue(), HttpStatus.OK);
    }

    return fromErrors(result.getErrors(), errorMapper);
  }

  public static <T> HttpResponse<T> fromError(Error error, ErrorMapper errorMapper) {
    ErrorMapper.MappedError mapped = errorMapper.map(List.of(error));

    return new HttpResponse<>(mapped.response(), mapped.status());
  }

  public static <T> HttpResponse<T> fromErrors(List<Error> errors, ErrorMapper errorMapper) {
    ErrorMapper.MappedError mapped = errorMapper.map(errors);

    return new HttpResponse<>(mapped.response(), mapped.status());
  }
}
