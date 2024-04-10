package dev.apres.scaffolding.flags;

import javax.annotation.Nonnull;

/**
 * Wrapper around a list of flags to control the code behaviour.
 *
 * @param <F> the type of flags
 */
public interface Flags<F> {

  /**
   * Checks if a flag is set.
   *
   * @param flag the flag to check
   * @return {@code true} if the flag is set, {@code false} otherwise
   */
  boolean has(@Nonnull F flag);

  /**
   * Adds a flag to the list.
   *
   * @param flag the flag to add
   * @return the updated flags
   */
  @Nonnull
  Flags<F> add(@Nonnull F flag);

  /**
   * Removes a flag from the list.
   *
   * @param flag the flag to remove
   * @return the updated flags
   */
  @Nonnull
  Flags<F> remove(@Nonnull F flag);

}
