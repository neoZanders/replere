package io.github.neoZanders.replere.common.result;

import io.github.neoZanders.replere.common.error.Error;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import org.springframework.transaction.NoTransactionException;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

public final class TransactionalResult<T>
    implements io.github.neoZanders.replere.common.result.Result<T> {

  private final io.github.neoZanders.replere.common.result.Result<T> result;

  private TransactionalResult(io.github.neoZanders.replere.common.result.Result<T> result) {
    this.result = Objects.requireNonNull(result, "Result must not be null");
  }

  public static <T> TransactionalResult<T> ok(T value) {
    return new TransactionalResult<>(io.github.neoZanders.replere.common.result.Result.ok(value));
  }

  public static TransactionalResult<Void> ok() {
    return new TransactionalResult<>(io.github.neoZanders.replere.common.result.Result.ok());
  }

  public static <T> TransactionalResult<T> error(Error error) {
    return new TransactionalResult<>(
        io.github.neoZanders.replere.common.result.Result.error(error));
  }

  public static <T> TransactionalResult<T> error(Collection<? extends Error> errors) {
    return new TransactionalResult<>(
        io.github.neoZanders.replere.common.result.Result.error(errors));
  }

  public static <T> TransactionalResult<T> error(Error... errors) {
    return new TransactionalResult<>(
        io.github.neoZanders.replere.common.result.Result.error(errors));
  }

  public static <T> TransactionalResult<T> rollbackFor(Error error) {
    markRollbackOnly();

    return new TransactionalResult<>(
        io.github.neoZanders.replere.common.result.Result.error(error));
  }

  public static <T> TransactionalResult<T> rollbackFor(Collection<? extends Error> errors) {
    markRollbackOnly();

    return new TransactionalResult<>(
        io.github.neoZanders.replere.common.result.Result.error(errors));
  }

  public static <T> TransactionalResult<T> rollbackFor(Error... errors) {
    markRollbackOnly();

    return new TransactionalResult<>(
        io.github.neoZanders.replere.common.result.Result.error(errors));
  }

  public static <T> TransactionalResult<T> from(
      io.github.neoZanders.replere.common.result.Result<T> result) {
    if (result instanceof TransactionalResult<?> transactionalResult) {
      @SuppressWarnings("unchecked")
      TransactionalResult<T> typed = (TransactionalResult<T>) transactionalResult;

      if (typed.isError()) {
        markRollbackOnly();
      }

      return typed;
    }

    if (result.isError()) {
      markRollbackOnly();
    }

    return new TransactionalResult<>(result);
  }

  private static void markRollbackOnly() {
    try {
      TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
    } catch (NoTransactionException exception) {
      throw new IllegalStateException(
          "TransactionalResult.rollbackFor() " + "requires an active Spring transaction",
          exception);
    }
  }

  @Override
  public boolean isOk() {
    return result.isOk();
  }

  @Override
  public boolean isError() {
    return result.isError();
  }

  @Override
  public T getValue() {
    return result.getValue();
  }

  @Override
  public Error getError() {
    return result.getError();
  }

  @Override
  public List<Error> getErrors() {
    return result.getErrors();
  }

  @Override
  public <R> TransactionalResult<R> map(Function<? super T, ? extends R> mapper) {
    return new TransactionalResult<>(result.map(mapper));
  }

  @Override
  public <R> TransactionalResult<R> flatMap(
      Function<? super T, io.github.neoZanders.replere.common.result.Result<R>> mapper) {
    return new TransactionalResult<>(result.flatMap(mapper));
  }

  @Override
  public TransactionalResult<T> then(Consumer<? super T> consumer) {
    result.then(consumer);
    return this;
  }

  @Override
  public TransactionalResult<T> onError(Consumer<? super List<Error>> consumer) {
    result.onError(consumer);
    return this;
  }

  @Override
  public <R> R fold(
      Function<? super T, ? extends R> onSuccess,
      Function<? super List<Error>, ? extends R> onError) {
    return result.fold(onSuccess, onError);
  }

  @Override
  public T orElse(T fallback) {
    return result.orElse(fallback);
  }

  @Override
  public T orElseGet(Supplier<? extends T> supplier) {
    return result.orElseGet(supplier);
  }
}
