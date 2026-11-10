package io.github.neoZanders.replere.common.result;

import io.github.neoZanders.replere.common.error.Error;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

public sealed interface Result<T> permits Success, Failure, TransactionalResult {

  static <T> Result<T> ok(T value) {
    Objects.requireNonNull(value, "Successful result value must not be null");
    return new Success<>(value);
  }

  static Result<Void> ok() {
    return new Success<>(null);
  }

  static <T> Result<T> error(Error error) {
    Objects.requireNonNull(error, "Error must not be null");
    return new Failure<>(List.of(error));
  }

  static <T> Result<T> error(Collection<? extends Error> errors) {
    return new Failure<>(errors);
  }

  static <T> Result<T> error(Error... errors) {
    Objects.requireNonNull(errors, "Errors must not be null");
    return new Failure<>(List.of(errors));
  }

  static <T> Result<T> fromOptional(Optional<T> maybeValue, Error notFoundError) {
    Objects.requireNonNull(notFoundError, "Error must not be null");
    if (maybeValue.isPresent()) {
      return new Success<>(maybeValue.get());
    } else {
      return new Failure<>(List.of(notFoundError));
    }
  }

  static <T> Result<List<T>> collect(Stream<Result<T>> resultStream) {
    Objects.requireNonNull(resultStream, "Result stream must not be null");
    List<T> values = new ArrayList<>();
    List<Error> errors = new ArrayList<>();
    resultStream.forEach(
        result -> {
          if (result.isOk()) {
            values.add(result.getValue());
          } else {
            errors.addAll(result.getErrors());
          }
        });
    return errors.isEmpty() ? Result.ok(List.copyOf(values)) : Result.error(errors);
  }

  boolean isOk();

  default boolean isError() {
    return !isOk();
  }

  T getValue();

  Error getError();

  List<Error> getErrors();

  <R> Result<R> map(Function<? super T, ? extends R> mapper);

  <R> Result<R> flatMap(Function<? super T, Result<R>> mapper);

  Result<T> then(Consumer<? super T> consumer);

  Result<T> onError(Consumer<? super List<Error>> consumer);

  <R> R fold(
      Function<? super T, ? extends R> onSuccess,
      Function<? super List<Error>, ? extends R> onError);

  T orElse(T fallback);

  T orElseGet(Supplier<? extends T> supplier);
}
