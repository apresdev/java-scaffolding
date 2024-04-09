package dev.apres.scaffolding.lifecycle;

import javax.annotation.Nonnull;

/**
 * Interface able to terminate registered {@link Terminable} when requested.
 */
public interface Terminator extends Runnable {

  /**
   * The priority with which the service will be terminated.
   */
  enum Priority {
    /**
     * Services registered with this priority will be terminated last.
     */
    LOW,
    /**
     * Services registered with this priority will be terminated after the {@link #HIGH} priority and before the {@link #LOW} priority.
     */
    NORMAL,
    /**
     * Services registered with this priority will be terminated first.
     */
    HIGH
  }

  /**
   * Registers the service to be terminated with the given priority.
   */
  void register(@Nonnull Terminable terminable, @Nonnull Priority priority);

  /**
   * Registers the service to be terminated before services of the given type(s).
   */
  void registerBefore(@Nonnull Terminable terminable, Class<?>... after);

  /**
   * Registers the service to be terminated after services of the given type(s).
   */
  void registerAfter(@Nonnull Terminable terminable, Class<?>... before);

  /**
   * Registers the service to be terminated with the {@link Priority#NORMAL} priority.
   */
  default void register(@Nonnull Terminable terminable) {
    register(terminable, Priority.NORMAL);
  }

}
