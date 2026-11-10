package io.github.neoZanders.replere.common.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

  // Alphabetical
  CONFLICTING_MEASUREMENT_TYPES(
      "RequestItem already has another measurement type", HttpStatus.CONFLICT),
  DUPLICATE_ITEM("Duplicate items in request", HttpStatus.BAD_REQUEST),
  EMAIL_TAKEN("Email already taken", HttpStatus.CONFLICT),
  INSUFFICIENT_QUANTITY("Insufficient quantity", HttpStatus.CONFLICT),
  INVALID_COUNT_QUANTITY("Counts must have integer quantity", HttpStatus.BAD_REQUEST),
  INVALID_CREDENTIALS("Invalid email or password", HttpStatus.UNAUTHORIZED),
  INVALID_MEASUREMENT("Invalid measurement", HttpStatus.BAD_REQUEST),
  INVALID_REFRESH_TOKEN("Invalid refresh token", HttpStatus.UNAUTHORIZED),
  ITEM_ALREADY_EXISTS("RequestItem already exists", HttpStatus.CONFLICT),
  ITEM_NOT_FOUND("RequestItem not found", HttpStatus.NOT_FOUND),
  PANTRY_ITEM_NOT_FOUND("Pantry item not found", HttpStatus.NOT_FOUND),
  RECIPE_NOT_FOUND("Recipe not found", HttpStatus.NOT_FOUND),
  REFRESH_TOKEN_EXPIRED("Refresh token expired", HttpStatus.UNAUTHORIZED),
  REFRESH_TOKEN_NOT_FOUND("Refresh token not found", HttpStatus.UNAUTHORIZED),
  REFRESH_TOKEN_REVOKED("Refresh token revoked", HttpStatus.UNAUTHORIZED),
  USER_NOT_FOUND("User not found", HttpStatus.NOT_FOUND),
  // Generic HTTP/application errors
  BAD_REQUEST("Bad request", HttpStatus.BAD_REQUEST),
  FORBIDDEN("Forbidden", HttpStatus.FORBIDDEN),
  INTERNAL_SERVER_ERROR("Internal server error", HttpStatus.INTERNAL_SERVER_ERROR),
  NOT_FOUND("Resource not found", HttpStatus.NOT_FOUND),
  UNAUTHORIZED("Invalid credentials", HttpStatus.UNAUTHORIZED);

  private final String message;

  private final HttpStatus status;

  public String getCode() {
    return name();
  }
}
