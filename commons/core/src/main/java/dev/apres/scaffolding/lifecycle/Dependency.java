package dev.apres.scaffolding.lifecycle;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Denotes a dependency that the application relies on, that can report its status.
 */
public interface Dependency {

  /**
   * Checks the status of the dependency.
   */
  Status check();

  record Status(
      @Nonnull Class<?> implementation,
      @Nonnull String name,
      boolean healthy,
      @Nullable String message,
      @Nullable Throwable error
  ) {

    public Status(@Nonnull Class<?> implementation, @Nonnull String name, boolean healthy) {
      this(implementation, name, healthy, null, null);
    }

  }

}
