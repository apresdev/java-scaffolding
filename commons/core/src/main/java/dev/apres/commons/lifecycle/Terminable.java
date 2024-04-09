package dev.apres.scaffolding.lifecycle;

import javax.annotation.Nonnull;

/**
 * A service that can be gracefully terminated.
 */
public interface Terminable {

  /**
   * Invoked when the JVM shuts down for the service to stop its work and close resources.
   */
  void terminate();

  /**
   * Implementations should have the dependency injection framework invoke this method by adding the {@link javax.inject.Inject} annotation so that
   * they can register themselves with the terminator, with the priority or constraints needed.
   *
   * <p>Registration should not happen in the constructor, as that requires passing a reference to {@code this} to the terminator, which is never
   * safe to do in the constructor.
   */
  void register(@Nonnull Terminator terminator);

}
