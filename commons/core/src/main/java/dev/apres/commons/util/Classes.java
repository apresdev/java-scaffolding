package dev.apres.scaffolding.util;

import java.util.Optional;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.registry.ConcurrentRegistry;
import dev.apres.scaffolding.registry.Registry;

public final class Classes {

  private static final Registry<String, Optional<Class<?>>> LOADED = new ConcurrentRegistry<>("loaded classes");
  private static final Registry<Class<?>, String> SIMPLE_NAMES = new ConcurrentRegistry<>("simple class names");

  private Classes() {
    throw new AssertionError();
  }

  /**
   * Loads a class from the class loader if it exists, without throwing a {@link ClassNotFoundException} if it doesn't.
   *
   * @param name the name of the class to load
   * @return the class, or {@link Optional#empty()} if it doesn't exists
   */
  @Nonnull
  public static Optional<Class<?>> loadIfPresent(@Nonnull String name) {
    return LOADED.getOrCreate(name, () -> internalLoadIfPresent(name));
  }

  /**
   * Invoking {@link Class#getSimpleName()} is surprisingly expensive, and can add up to quite a lot if invoked frequently. This caches the names for
   * faster lookups.
   *
   * @param type the class to get the simple name for
   * @return the simple name
   */
  @Nonnull
  public static String simpleName(@Nonnull Class<?> type) {
    return SIMPLE_NAMES.getOrCreate(type, type::getSimpleName);
  }

  private static Optional<Class<?>> internalLoadIfPresent(String name) {
    try {
      return Optional.of(Class.forName(name, false, Thread.currentThread().getContextClassLoader()));
    } catch (ClassNotFoundException e) {
      // ignore
      return Optional.empty();
    }
  }

}
