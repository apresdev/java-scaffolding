package dev.apres.scaffolding.resolver;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.SimpleMessage;

/**
 * Simple interface to resolve a string with references in it, along with behaviour to apply when a reference is missing.
 */
@FunctionalInterface
public interface Resolver {

  /**
   * {@link MissingReference} throwing an {@link InvalidArgumentException}.
   */
  MissingReference FAIL = (toReplace, key) -> {
    throw new InvalidArgumentException(SimpleMessage.of("Missing replacement value for '{}'", key));
  };
  /**
   * {@link MissingReference} preserving the original value.
   */
  MissingReference PRESERVE = (toReplace, key) -> toReplace;
  /**
   * {@link MissingReference} replacing with an empty string.
   */
  MissingReference EMPTY = (toReplace, key) -> "";

  /**
   * Resolves references in the provided string value, using the given {@link MissingReference} for references that can't be resolved.
   */
  @Nonnull
  Object resolve(@Nonnull String value, @Nonnull MissingReference missingReference);

  /**
   * Resolves references in the provided string value, using {@link #FAIL} for references that can't be resolved.
   */
  @Nonnull
  default Object resolve(@Nonnull String value) {
    return resolve(value, FAIL);
  }

  /**
   * Missing behaviour when a reference to resolve can't be found.
   */
  @FunctionalInterface
  interface MissingReference {

    /**
     * Provides the value to use as replacement for the reference that can't be found.
     *
     * @param toReplace the text to replace
     * @param key the name of the reference extracted from the text to replace
     * @return the value to use as replacement
     */
    String missing(String toReplace, String key);

  }

}
