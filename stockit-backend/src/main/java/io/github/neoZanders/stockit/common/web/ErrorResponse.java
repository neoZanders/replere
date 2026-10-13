package io.github.neoZanders.stockit.common.web;

import io.github.neoZanders.stockit.common.error.Error;
import org.springframework.http.HttpStatus;

import java.util.List;

public record ErrorResponse(
        int status,
        List<ErrorDetail> errors
) {

    public ErrorResponse {
        errors = List.copyOf(errors);
    }

    public record ErrorDetail(
            String code,
            String message,
            String field
    ) {

        public static ErrorDetail from(io.github.neoZanders.stockit.common.error.Error error) {
            return new ErrorDetail(
                    error.code().getCode(),
                    error.message(),
                    error.field()
            );
        }
    }

    public static ErrorResponse of(
            HttpStatus status,
            List<Error> errors
    ) {
        return new ErrorResponse(
                status.value(),
                errors.stream()
                        .map(ErrorDetail::from)
                        .toList()
        );
    }
}
