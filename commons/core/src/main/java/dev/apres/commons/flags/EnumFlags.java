package dev.apres.scaffolding.flags;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableList;

/**
 * Simple {@link Flags} implementation based on enums.
 *
 * @param <E> the type of enum used for the flags
 */
public final class EnumFlags<E extends Enum<E>> implements Flags<E> {

  private final Set<E> flags;

  private EnumFlags(@Nonnull Set<E> flags) {
    super();
    this.flags = flags;
  }

  @Override
  public boolean has(@Nonnull E flag) {
    return flags.contains(flag);
  }

  @Nonnull
  @Override
  public Flags<E> add(@Nonnull E flag) {
    if (has(flag)) {
      return this;
    }
    if (flags.isEmpty()) {
      return new EnumFlags<>(EnumSet.of(flag));
    }
    EnumSet<E> newFlags = EnumSet.copyOf(flags);
    newFlags.add(flag);
    return new EnumFlags<>(newFlags);
  }

  @Nonnull
  @Override
  public Flags<E> remove(@Nonnull E flag) {
    if (!has(flag)) {
      return this;
    }
    EnumSet<E> newFlags = EnumSet.copyOf(flags);
    newFlags.remove(flag);
    return new EnumFlags<>(newFlags);
  }

  @Override
  public int hashCode() {
    return Objects.hash(flags);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    EnumFlags<?> enumFlags = (EnumFlags<?>) o;
    return Objects.equals(flags, enumFlags.flags);
  }

  /**
   * Creates a new list of flags with the single provided flag set.
   *
   * @param flag the flag to set
   * @param <E> the type of the flag
   * @return the list of flags
   */
  @Nonnull
  public static <E extends Enum<E>> Flags<E> of(@Nonnull E flag) {
    return new EnumFlags<>(EnumSet.of(flag));
  }

  /**
   * Creates a new list of flags with the provided flags set.
   *
   * @param flag the first flag to set
   * @param others the other flags to set
   * @param <E> the type of the flags
   * @return the list of flags
   */
  @Nonnull
  @SafeVarargs
  public static <E extends Enum<E>> Flags<E> of(@Nonnull E flag, E... others) {
    ImmutableList.Builder<E> flags = ImmutableList.builder();
    flags.add(flag);
    for (E other : others) {
      flags.add(other);
    }
    return new EnumFlags<>(EnumSet.copyOf(flags.build()));
  }

  /**
   * Creates a new empty list of flags.
   *
   * @param <E> the type of the flags
   * @return the list of flags
   */
  @Nonnull
  public static <E extends Enum<E>> Flags<E> empty() {
    return new EnumFlags<E>(Set.of());
  }

}
