package io.github.neoZanders.stockit.common.web;

import io.github.neoZanders.stockit.common.error.Error;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public final class ErrorMapper {

    public MappedError map(List<Error> errors) {
        if (errors == null || errors.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot map an empty error list"
            );
        }

        HttpStatus status =
                errors.getFirst()
                        .code()
                        .getStatus();

        return new MappedError(
                status,
                ErrorResponse.of(status, errors)
        );
    }

    public record MappedError(
            HttpStatus status,
            ErrorResponse response
    ) {
    }
}
