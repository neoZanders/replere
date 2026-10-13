package io.github.neoZanders.stockit.common.result;

import io.github.neoZanders.stockit.common.error.Error;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

final class Failure<T> implements Result<T> {

    private final List<io.github.neoZanders.stockit.common.error.Error> errors;

    Failure(
            Collection<? extends io.github.neoZanders.stockit.common.error.Error> errors
    ) {
        Objects.requireNonNull(
                errors,
                "Errors must not be null"
        );

        if (errors.isEmpty()) {
            throw new IllegalArgumentException(
                    "Failed result must contain at least one error"
            );
        }

        this.errors = List.copyOf(errors);
    }

    @Override
    public boolean isOk() {
        return false;
    }

    @Override
    public T getValue() {
        throw new IllegalStateException(
                "Failed result does not contain a value"
        );
    }

    @Override
    public io.github.neoZanders.stockit.common.error.Error getError() {
        return errors.getFirst();
    }

    @Override
    public List<io.github.neoZanders.stockit.common.error.Error> getErrors() {
        return errors;
    }

    @Override
    public <R> Result<R> map(
            Function<? super T, ? extends R> mapper
    ) {
        Objects.requireNonNull(
                mapper,
                "Mapper must not be null"
        );

        return Result.error(errors);
    }

    @Override
    public <R> Result<R> flatMap(
            Function<? super T, Result<R>> mapper
    ) {
        Objects.requireNonNull(
                mapper,
                "Mapper must not be null"
        );

        return Result.error(errors);
    }

    @Override
    public Result<T> then(
            Consumer<? super T> consumer
    ) {
        Objects.requireNonNull(
                consumer,
                "Consumer must not be null"
        );

        return this;
    }

    @Override
    public Result<T> onError(
            Consumer<? super List<io.github.neoZanders.stockit.common.error.Error>> consumer
    ) {
        Objects.requireNonNull(
                consumer,
                "Consumer must not be null"
        );

        consumer.accept(errors);

        return this;
    }

    @Override
    public <R> R fold(
            Function<? super T, ? extends R> onSuccess,
            Function<? super List<Error>, ? extends R> onError
    ) {
        Objects.requireNonNull(onSuccess);
        Objects.requireNonNull(onError);

        return onError.apply(errors);
    }

    @Override
    public T orElse(T fallback) {
        return fallback;
    }

    @Override
    public T orElseGet(
            Supplier<? extends T> supplier
    ) {
        Objects.requireNonNull(supplier);

        return supplier.get();
    }
}
