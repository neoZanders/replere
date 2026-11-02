package io.github.neoZanders.replere.common.web;

import io.github.neoZanders.replere.common.result.Result;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public final class HttpResponse<T> extends ResponseEntity<Object> {

  private HttpResponse(Object body, HttpStatus status) {
    super(body, status);
  }

  public static <T> HttpResponse<T> fromResult(
      Result<T> result, io.github.neoZanders.replere.common.web.ErrorMapper errorMapper) {
    Objects.requireNonNull(result);
    Objects.requireNonNull(errorMapper);

    if (result.isOk()) {
      return new HttpResponse<>(result.getValue(), HttpStatus.OK);
    }

    io.github.neoZanders.replere.common.web.ErrorMapper.MappedError mapped =
        errorMapper.map(result.getErrors());

    return new HttpResponse<>(mapped.response(), mapped.status());
  }
}
