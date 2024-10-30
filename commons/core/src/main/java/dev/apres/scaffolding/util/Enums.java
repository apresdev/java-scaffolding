package dev.apres.scaffolding.util;

import java.util.Optional;
import javax.annotation.Nonnull;

/**
 * A utility class for working with enums
 */
public final class Enums {

  /**
   * Hide the constructor of this utility class.
   */
  private Enums() {
    throw new AssertionError();
  }

  /**
   * Returns an optional enum constant for the given type, using entry.name().  The algorithm will attempt both a case-sensitive and a
   * case-insensitive comparison, prioritize case-sensitivity over case-insensitivity. If the constant does not exist, {@link Optional#empty()} is
   * returned.
   *
   * <p>A common use case is for parsing user input or falling back to a default enum constant. For example,
   * {@code Enums.fromName(Country.class, countryInput).orElse(Country.DEFAULT);}
   *
   * @param enumClass The enum class.
   * @param name The name of the enumerated name to lookup.
   * @param <T> The enumerated class type.
   * @return an {@link Optional<T>} containing the enum matching the given name, or {@link Optional#empty()} if no enumerated name matched.
   */
  @Nonnull
  public static <T extends Enum<T>> Optional<T> fromName(@Nonnull final Class<T> enumClass, @Nonnull final String name) {
    Check.notNull(enumClass, "class");
    Check.notEmpty(name, "name");

    // First, attempt a case-sensitive comparison.  Note, we need to loop twice in order to prevent and accidental case-insensitive match for
    // occurring before a potential case-sensitive match occurs (i.e. if a case-insensitive match occurs first in the enum).
    for (final var entry : enumClass.getEnumConstants()) {
      if (entry.name().equals(name)) {
        return Optional.of(entry);
      }
    }

    // If we don't make a case-sensitive match then attempt a case-insensitive comparison.
    for (final var entry : enumClass.getEnumConstants()) {
      if (entry.name().equalsIgnoreCase(name)) {
        return Optional.of(entry);
      }
    }

    // Neither case-sensitive nor case-insensitive matches, so return empty.
    return Optional.empty();

  }

}
