package io.github.neoZanders.stockit.common.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Alphabetical
    INSUFFICIENT_QUANTITY(
            "Insufficient quantity",
            HttpStatus.CONFLICT
    ),

    INVALID_MEASUREMENT(
            "Invalid measurement",
            HttpStatus.BAD_REQUEST
    ),

    ITEM_ALREADY_EXISTS(
            "Item already exists",
            HttpStatus.CONFLICT
    ),

    ITEM_NOT_FOUND(
            "Item not found",
            HttpStatus.NOT_FOUND
    ),

    // Generic HTTP/application errors
    BAD_REQUEST(
            "Bad request",
            HttpStatus.BAD_REQUEST
    ),

    FORBIDDEN(
            "Forbidden",
            HttpStatus.FORBIDDEN
    ),

    INTERNAL_SERVER_ERROR(
            "Internal server error",
            HttpStatus.INTERNAL_SERVER_ERROR
    ),

    NOT_FOUND(
            "Resource not found",
            HttpStatus.NOT_FOUND
    ),

    UNAUTHORIZED(
            "Invalid credentials",
            HttpStatus.UNAUTHORIZED
    );

    private final String message;
    private final HttpStatus status;

    public String getCode() {
        return name();
    }
}
