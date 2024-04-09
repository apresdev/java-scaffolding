package dev.apres.scaffolding.concurrent;

import java.util.function.Supplier;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.Null;

/**
 * Wrapper around a reference, whose value is computed and invoked exactly once in a concurrent environment, without incurring synchronization costs
 * once computed.
 *
 * <p>The reference can also be updated once computed, in a thread-safe way as well.
 *
 * @param <T> The type of the object referenced
 */
public interface LazyReference<T> extends Supplier<T> {

  /**
   * Provides the computed value, computing it if it hasn't been yet.
   *
   * <p>If the computation throws a {@link RuntimeException}, the error is re-thrown in place of the computed value everytime this method is invoked.
   *
   * @return the computed value
   */
  @Nonnull
  @Override
  T get();

  /**
   * Updates the referenced value using the provided supplier.
   */
  void update(@Nonnull Supplier<? extends T> newValue);

  /**
   * Checks whether the value has already been computed or not.
   *
   * @return {@code true} if the value has been computed, {@code false} otherwise
   */
  boolean computed();

  /**
   * Creates a reference to a value provided by the supplier, that will be invoked exactly once.
   *
   * <p>Implementation relies on a double check locking mechanism, where once the value has been computed, retrieving the value only requires
   * checking the value of a {@code boolean} without any synchronization.
   *
   * @param supplier the supplier of the value
   * @param <T> the type fo the computed value
   * @return the reference to the value to be computed
   * @see <a href="http://www.cs.umd.edu/~pugh/java/memoryModel/DoubleCheckedLocking.html">double check locking</a>
   */
  @Nonnull
  static <T> LazyReference<T> reference(@Nonnull Supplier<? extends T> supplier) {
    return new DoubleCheckLockReference<>(supplier);
  }

  /**
   * {@link LazyReference} for a value that is already computed.
   *
   * <p>This is only be used to provide values that don't require computation using the same {@link LazyReference} interface as values that
   * require computation.
   *
   * @param <T> the type of the computed value
   * @return the reference to the value
   */
  @Nonnull
  static <T> LazyReference<T> computed(@Nonnull T value) {
    return new ComputedReference<>(value);
  }

  /**
   * {@link LazyReference} for an operation that doesn't return any value.
   *
   * @param operation the operation to execute
   * @return the reference to the operation to be executed only once
   */
  @Nonnull
  static LazyReference<Null> operation(@Nonnull Runnable operation) {
    return new DoubleCheckLockReference<>(operation);
  }

}
