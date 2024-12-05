package dev.apres.scaffolding.collection;

import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.util.Classes;

/**
 * A utility class for working with {@link List} objects.  This contains extensions to the guava Lists helper.
 */
public final class Lists {

  /** Hide the constructor of this utility class. */
  private Lists() {
    throw new AssertionError();
  }

  /**
   * Casts a raw {@link List} into a {@code List<T>}.
   *
   * <p>This is useful when working with third-party libraries that return raw types.
   *
   * @param <T> The item type.
   * @param clazz The class to cast all items to.
   * @param items The raw list.
   * @return The typed list.
   * @throws dev.apres.scaffolding.exception.InvalidArgumentException if any of the list items cannot be properly cast.
   */
  @SuppressWarnings({ "rawtypes", "unchecked", "PMD.ReturnEmptyCollectionRatherThanNull" })
  public static <T> List<T> cast(@Nonnull final Class<T> clazz, @Nullable final List items) {

    if (items == null) {
      return null;
    }

    for (var item : items) {
      Classes.cast(clazz, item);
    }

    return (List<T>) items;

  }

}
