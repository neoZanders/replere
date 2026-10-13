package io.github.neoZanders.stockit.common.result;

import io.github.neoZanders.stockit.common.error.Error;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public sealed interface Result<T>
        permits Success, Failure, TransactionalResult {

    static <T> Result<T> ok(T value) {
        Objects.requireNonNull(
                value,
                "Successful result value must not be null"
        );

        return new Success<>(value);
    }

    static Result<Void> ok() {
        return new Success<>(null);
    }

    static <T> Result<T> error(io.github.neoZanders.stockit.common.error.Error error) {
        Objects.requireNonNull(
                error,
                "Error must not be null"
        );

        return new Failure<>(List.of(error));
    }

    static <T> Result<T> error(
            Collection<? extends io.github.neoZanders.stockit.common.error.Error> errors
    ) {
        return new Failure<>(errors);
    }

    static <T> Result<T> error(io.github.neoZanders.stockit.common.error.Error... errors) {
        Objects.requireNonNull(
                errors,
                "Errors must not be null"
        );

        return new Failure<>(List.of(errors));
    }

    boolean isOk();

    default boolean isError() {
        return !isOk();
    }

    T getValue();

    io.github.neoZanders.stockit.common.error.Error getError();

    List<io.github.neoZanders.stockit.common.error.Error> getErrors();

    <R> Result<R> map(
            Function<? super T, ? extends R> mapper
    );

    <R> Result<R> flatMap(
            Function<? super T, Result<R>> mapper
    );

    Result<T> then(
            Consumer<? super T> consumer
    );

    Result<T> onError(
            Consumer<? super List<io.github.neoZanders.stockit.common.error.Error>> consumer
    );

    <R> R fold(
            Function<? super T, ? extends R> onSuccess,
            Function<? super List<Error>, ? extends R> onError
    );

    T orElse(T fallback);

    T orElseGet(
            Supplier<? extends T> supplier
    );
}
