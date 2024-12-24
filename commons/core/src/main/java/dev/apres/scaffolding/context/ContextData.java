package dev.apres.scaffolding.context;

import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.slf4j.MDC;

import dev.apres.scaffolding.property.Property;

/**
 * Wrapper around the data that can be stored in the {@link Context}.
 *
 * <p>Only simple, immutable, data types are allowed to make sure the behaviour is consistent once a value is set.
 */
public interface ContextData {

  /**
   * Provides the value stored under the given key.
   */
  @Nullable
  <T> T get(@Nonnull String key);

  /**
   * Provides the nested {@link ContextData} stored under the given key, creating a new one if needed.
   */
  @Nonnull
  <C extends ContextData> C getOrCreate(@Nonnull String key, @Nonnull Supplier<C> supplier);

  /**
   * Sets a {@link String} value for the given key.
   *
   * <p>The result can be used to also set the value in the {@link org.slf4j.MDC}.
   */
  StringContextValue set(@Nonnull String key, @Nonnull String value);

  /**
   * Sets a {@link Number} value for the given key.
   */
  void set(@Nonnull String key, @Nonnull Number value);

  /**
   * Sets a {@code  boolean} value for the given key.
   */
  void set(@Nonnull String key, boolean value);

  /**
   * Sets a {@link Iterable} value of {@link String}s for the given key.
   */
  void set(@Nonnull String key, @Nonnull Iterable<String> value);

  /**
   * Removes the value for the given key.
   */
  void remove(@Nonnull String key);

  /**
   * Removes all keys from this context data.
   */
  void clear();

  /**
   * Provides a copy of this context data.
   */
  @Nonnull
  ContextData copy();

  /**
   * Provides a copy of this context data under the given prefix.
   *
   * @param prefix the prefix under which the context is nested under
   * @param restore whether the {@link MDC} should be restored while creating the copy
   */
  @Nonnull
  ContextData copy(@Nonnull Property prefix, boolean restore);

  /**
   * Creates a copy of this context data, restoring values in the {@link MDC}.
   */
  @Nonnull
  ContextData restore();

  /**
   * Provides the nested {@link ContextData} stored under the given key, creating a new {@link DefaultContextData} if needed.
   */
  @Nonnull
  default ContextData getOrCreate(@Nonnull String key) {
    return getOrCreate(key, DefaultContextData::new);
  }

  interface StringContextValue {

    /**
     * Adds the key/value pair to the {@link MDC}.
     */
    void addToMdc();

  }

}
