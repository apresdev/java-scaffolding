package dev.apres.scaffolding.range;

import java.util.Comparator;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.flags.Flags;

/**
 * A {@link Range} for {@link Comparable} values.
 */
public record ComparableRange<C extends Comparable<C>>(
    @Nonnull C lowerBound,
    @Nonnull C upperBound,
    @Nonnull Flags<Inclusion> inclusions
) implements Range<C> {

  public ComparableRange {
    Ranges.validate(comparator(), lowerBound, upperBound);
  }

  public ComparableRange(@Nonnull C lowerBound, @Nonnull C upperBound) {
    this(lowerBound, upperBound, EnumFlags.empty());
  }

  @Nonnull
  @Override
  public Comparator<C> comparator() {
    return Comparable::compareTo;
  }

  @Override
  public String toString() {
    return Ranges.toString(this);
  }

}
