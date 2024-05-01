package dev.apres.scaffolding.registry;

import java.util.function.Supplier;
import javax.annotation.Nonnull;

/**
 * Wrapper to register a single instance of an object and access it.
 *
 * @param <V> the type of the singleton
 */
public interface SingletonRegistry<V> {

  /**
   * Registers the value for the singleton.
   *
   * <p>If a value is already registered, an {@link dev.apres.scaffolding.exception.InvalidArgumentException} exception will be thrown.
   *
   * @param value the value to register
   */
  void register(@Nonnull V value);

  /**
   * Provides the value for the singleton.
   *
   * <p>If the value has not been registered yet, a {@link dev.apres.scaffolding.exception.InvalidArgumentException} will be thrown.
   *
   * @return the singleton
   */
  @Nonnull
  V get();

  /**
   * Provides the value for the singleton, or returns a provided default value.
   *
   * @param defaultValue the default value to return if none is registered
   * @return the singleton
   */
  @Nonnull
  V getOrDefault(@Nonnull Supplier<? extends V> defaultValue);

}
