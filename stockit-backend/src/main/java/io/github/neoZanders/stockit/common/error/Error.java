package io.github.neoZanders.stockit.common.error;

import java.util.Objects;

public record Error(
        ErrorCode code,
        String message,
        String field
) {

    public Error {
        Objects.requireNonNull(code, "Error code must not be null");
        Objects.requireNonNull(message, "Error message must not be null");
    }

    public static Error of(ErrorCode code) {
        return new Error(
                code,
                code.getMessage(),
                null
        );
    }

    public static Error of(
            ErrorCode code,
            String message
    ) {
        return new Error(
                code,
                message,
                null
        );
    }

    public static Error of(
            ErrorCode code,
            String message,
            String field
    ) {
        return new Error(
                code,
                message,
                field
        );
    }

    public static Error forField(
            ErrorCode code,
            String field
    ) {
        return new Error(
                code,
                code.getMessage(),
                field
        );
    }
}
