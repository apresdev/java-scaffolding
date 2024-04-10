package dev.apres.scaffolding.range;

import java.time.temporal.TemporalAccessor;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.flags.Flags;
import dev.apres.scaffolding.range.Range.Inclusion;
import dev.apres.scaffolding.type.DateType;
import dev.apres.scaffolding.type.ValueAndType;

/**
 * A {@link RangeType} for {@link TemporalAccessor}.
 */
public record IntervalType() implements RangeType<TemporalAccessor> {

  public static final IntervalType INTERVAL_TYPE = new IntervalType();

  @Nonnull
  @Override
  public Range<TemporalAccessor> build(@Nonnull TemporalAccessor lower, @Nonnull TemporalAccessor upper, @Nonnull Flags<Inclusion> inclusions) {
    return new DateRange(lower, upper, inclusions);
  }

  @Nonnull
  @Override
  public String name() {
    return "Interval";
  }

  @Nonnull
  @Override
  public Class<?> javaType() {
    return DateRange.class;
  }

  @SuppressWarnings("unchecked")
  @Nonnull
  @Override
  public <T> Optional<T> parse(@Nonnull String value) {
    return Ranges.parse(value, List.of(DateType.values()))
        .map(range -> (T) new DateRange(date(range.lowerBound()), date(range.upperBound()), range.inclusions()));
  }

  private TemporalAccessor date(ValueAndType value) {
    return value.type().cast(value.value());
  }

}
