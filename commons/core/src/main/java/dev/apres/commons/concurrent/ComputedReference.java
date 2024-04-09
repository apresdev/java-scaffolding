package io.lavyzon.commons.concurrent;

import java.util.function.Supplier;
import javax.annotation.Nonnull;

import io.lavyzon.commons.exception.UnsupportedBranchException;

/* default */ class ComputedReference<T> implements LazyReference<T> {

  private final T value;

  /* default */ ComputedReference(@Nonnull T value) {
    super();
    this.value = value;
  }

  @Override
  @Nonnull
  public T get() {
    return value;
  }

  @Override
  public void update(@Nonnull Supplier<? extends T> newValue) {
    throw new UnsupportedBranchException("The value of a fixed lazy-reference cannot be updated");
  }

  @Override
  public boolean computed() {
    return true;
  }

}
