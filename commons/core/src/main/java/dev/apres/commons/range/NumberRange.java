package dev.apres.scaffolding.range;

import java.util.Comparator;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.flags.Flags;
import dev.apres.scaffolding.util.Maths;

/**
 * A {@link Range} for {@link Number}.
 */
public record NumberRange(@Nonnull Number lowerBound, @Nonnull Number upperBound, @Nonnull Flags<Inclusion> inclusions) implements Range<Number> {

  public NumberRange {
    Ranges.validate(comparator(), lowerBound, upperBound);
  }

  public NumberRange(@Nonnull Number lowerBound, @Nonnull Number upperBound) {
    this(lowerBound, upperBound, EnumFlags.empty());
  }

  @Nonnull
  @Override
  public Comparator<Number> comparator() {
    return Maths::compare;
  }

  @Override
  public String toString() {
    return Ranges.toString(this);
  }

}
