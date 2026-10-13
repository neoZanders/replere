package io.github.neoZanders.stockit.common.web;

import io.github.neoZanders.stockit.common.result.Result;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Objects;

public final class HttpResponse<T>
        extends ResponseEntity<Object> {

    private HttpResponse(
            Object body,
            HttpStatus status
    ) {
        super(body, status);
    }

    public static <T> HttpResponse<T> fromResult(
            Result<T> result,
            ErrorMapper errorMapper
    ) {
        Objects.requireNonNull(result);
        Objects.requireNonNull(errorMapper);

        if (result.isOk()) {
            return new HttpResponse<>(
                    result.getValue(),
                    HttpStatus.OK
            );
        }

        ErrorMapper.MappedError mapped =
                errorMapper.map(result.getErrors());

        return new HttpResponse<>(
                mapped.response(),
                mapped.status()
        );
    }
}
