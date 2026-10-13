package io.github.neoZanders.stockit.common.result;

import io.github.neoZanders.stockit.common.error.Error;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

final class Success<T> implements Result<T> {

    private final T value;

    Success(T value) {
        this.value = value;
    }

    @Override
    public boolean isOk() {
        return true;
    }

    @Override
    public T getValue() {
        return value;
    }

    @Override
    public io.github.neoZanders.stockit.common.error.Error getError() {
        throw new IllegalStateException(
                "Successful result does not contain an error"
        );
    }

    @Override
    public List<io.github.neoZanders.stockit.common.error.Error> getErrors() {
        return List.of();
    }

    @Override
    public <R> Result<R> map(
            Function<? super T, ? extends R> mapper
    ) {
        Objects.requireNonNull(
                mapper,
                "Mapper must not be null"
        );

        return Result.ok(
                mapper.apply(value)
        );
    }

    @Override
    public <R> Result<R> flatMap(
            Function<? super T, Result<R>> mapper
    ) {
        Objects.requireNonNull(
                mapper,
                "Mapper must not be null"
        );

        return Objects.requireNonNull(
                mapper.apply(value),
                "Result mapper must not return null"
        );
    }

    @Override
    public Result<T> then(
            Consumer<? super T> consumer
    ) {
        Objects.requireNonNull(
                consumer,
                "Consumer must not be null"
        );

        consumer.accept(value);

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

        return this;
    }

    @Override
    public <R> R fold(
            Function<? super T, ? extends R> onSuccess,
            Function<? super List<Error>, ? extends R> onError
    ) {
        Objects.requireNonNull(onSuccess);
        Objects.requireNonNull(onError);

        return onSuccess.apply(value);
    }

    @Override
    public T orElse(T fallback) {
        return value;
    }

    @Override
    public T orElseGet(
            Supplier<? extends T> supplier
    ) {
        Objects.requireNonNull(supplier);

        return value;
    }
}
