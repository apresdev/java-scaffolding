package dev.apres.scaffolding.concurrent;

import java.util.function.Supplier;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.Null;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

/* default */ class DoubleCheckLockReference<T> implements LazyReference<T> {

  private final Object lock = new Object();
  private final Supplier<? extends T> supplier;
  @SuppressWarnings("PMD.AvoidUsingVolatile")
  private volatile boolean run = true;
  private T result;
  private RuntimeException error;

  /* default */ DoubleCheckLockReference(@Nonnull Supplier<? extends T> supplier) {
    super();
    this.supplier = supplier;
  }

  /* default */ DoubleCheckLockReference(@Nonnull Runnable operation) {
    super();
    this.supplier = () -> {
      operation.run();
      @SuppressWarnings("unchecked") T value = (T) Null.INSTANCE;
      return value;
    };
  }

  @Override
  @Nonnull
  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  public T get() {
    if (run) {
      synchronized (lock) {
        if (run) {
          try {
            result = supplier.get();
            Check.that(result != null)
                .otherwise(() -> SimpleMessage.of("Result of a reference cannot be null"));
          } catch (RuntimeException e) {
            error = e;
          } finally {
            run = false;
          }
        }
      }
    }
    if (error != null) {
      throw error;
    }
    return result;
  }

  @Override
  public void update(@Nonnull Supplier<? extends T> newValue) {
    if (run) {
      synchronized (lock) {
        if (run) {
          throw new UnsupportedBranchException("The value of a lazy-reference can only be updated once it has been computed");
        }
      }
    }
    this.result = newValue.get();
  }

  @Override
  public boolean computed() {
    return !run && error == null;
  }

}
