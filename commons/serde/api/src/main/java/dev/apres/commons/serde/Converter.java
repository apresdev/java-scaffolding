package io.lavyzon.commons.serde;

import javax.annotation.Nonnull;

import io.lavyzon.commons.type.TypeWrapper;

/**
 * Converts a Java object from one type to another.
 */
public interface Converter {

  /**
   * Converts {@code source} into an instance of the target type.
   */
  @Nonnull
  <O> O convert(@Nonnull Object source, @Nonnull TypeWrapper target);

}
