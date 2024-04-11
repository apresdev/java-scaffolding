package dev.apres.scaffolding.range;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.flags.Flags;
import dev.apres.scaffolding.range.Range.Inclusion;
import dev.apres.scaffolding.type.ValueType;

/**
 * A {@link ValueType} to represent {@link Range} values.
 */
public interface RangeType<C> extends ValueType {

  /**
   * Builds a range represented by this type for the given lower and upper bounds, and inclusion flags.
   */
  @Nonnull
  Range<C> build(@Nonnull C lower, @Nonnull C upper, @Nonnull Flags<Inclusion> inclusions);

  /**
   * Builds a range represented by this type for the given lower (exclusive) and upper (exclusive) bounds.
   */
  @Nonnull
  default Range<C> build(@Nonnull C lower, @Nonnull C upper) {
    return build(lower, upper, EnumFlags.empty());
  }

}
