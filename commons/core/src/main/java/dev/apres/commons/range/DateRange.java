package dev.apres.scaffolding.range;

import java.time.ZonedDateTime;
import java.time.temporal.TemporalAccessor;
import java.util.Comparator;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.flags.Flags;
import dev.apres.scaffolding.type.DateType;

/**
 * A {@link Range} for {@link TemporalAccessor} (dates or times).
 */
public record DateRange(
    @Nonnull TemporalAccessor lowerBound,
    @Nonnull TemporalAccessor upperBound,
    @Nonnull Flags<Inclusion> inclusions
) implements Range<TemporalAccessor> {

  public DateRange {
    Ranges.validate(comparator(), lowerBound, upperBound);
  }

  public DateRange(@Nonnull TemporalAccessor lowerBound, @Nonnull TemporalAccessor upperBound) {
    this(lowerBound, upperBound, EnumFlags.empty());
  }

  @Nonnull
  @Override
  public Comparator<TemporalAccessor> comparator() {
    return this::compare;
  }

  @Override
  public String toString() {
    return Ranges.toString(this);
  }

  private int compare(TemporalAccessor date, TemporalAccessor other) {
    ZonedDateTime left = DateType.ZONED_DATE_TIME.cast(date);
    ZonedDateTime right = DateType.ZONED_DATE_TIME.cast(other);
    if (left.isBefore(right)) {
      return -1;
    }
    if (left.isAfter(right)) {
      return 1;
    }
    return 0;
  }

}
