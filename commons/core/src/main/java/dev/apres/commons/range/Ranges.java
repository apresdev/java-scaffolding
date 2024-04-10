package dev.apres.scaffolding.range;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nonnull;

import com.google.common.base.Splitter;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.flags.Flags;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.range.Range.Inclusion;
import dev.apres.scaffolding.type.TypeException;
import dev.apres.scaffolding.type.ValueAndType;
import dev.apres.scaffolding.type.ValueType;
import dev.apres.scaffolding.util.Check;

public final class Ranges {

  private static final char LOWER_INCLUSIVE = '[';
  private static final char LOWER_EXCLUSIVE = ']';
  private static final char UPPER_INCLUSIVE = ']';
  private static final char UPPER_EXCLUSIVE = '[';
  private static final String SEPARATOR = ", ";
  private static final Splitter SPLITTER = Splitter.on(SEPARATOR).trimResults();
  private static final int EXPECTED_BOUNDS = 2;

  private Ranges() {
    throw new AssertionError();
  }

  public static <T> void validate(@Nonnull Comparator<T> comparator, @Nonnull T lowerBound, @Nonnull T upperBound) {
    Check.that(comparator.compare(lowerBound, upperBound) <= 0)
        .otherwise(
            () -> SimpleMessage.of("A range's lower bound ({}) should be lower than its upper bound ({})", lowerBound, upperBound),
            TypeException::new
        );
  }

  @Nonnull
  public static String toString(@Nonnull Range<?> range) {
    return new StringBuilder()
        .append(range.inclusions().has(Inclusion.LOWER) ? LOWER_INCLUSIVE : LOWER_EXCLUSIVE)
        .append(range.lowerBound())
        .append(SEPARATOR)
        .append(range.upperBound())
        .append(range.inclusions().has(Inclusion.UPPER) ? UPPER_INCLUSIVE : UPPER_EXCLUSIVE)
        .toString();
  }

  @Nonnull
  public static Optional<RangeMembers> parse(@Nonnull String value, @Nonnull Iterable<? extends ValueType> candidates) {
    int lastChar = value.length() - 1;
    char first = value.charAt(0);
    char last = value.charAt(lastChar);
    if ((first == LOWER_INCLUSIVE || first == LOWER_EXCLUSIVE)
        && (last == UPPER_INCLUSIVE || last == UPPER_EXCLUSIVE)) {
      List<String> bounds = SPLITTER.splitToList(value.substring(1, lastChar));
      if (bounds.size() == EXPECTED_BOUNDS) {
        return parse(bounds, candidates, first, last);
      }
    }
    return Optional.empty();
  }

  private static Optional<RangeMembers> parse(List<String> bounds, Iterable<? extends ValueType> candidates, char first, char last) {
    Optional<ValueAndType> lower = value(bounds.get(0), candidates);
    if (lower.isPresent()) {
      Optional<ValueAndType> upper = value(bounds.get(1), candidates);
      if (upper.isPresent()) {
        Flags<Inclusion> flags = EnumFlags.empty();
        if (first == LOWER_INCLUSIVE) {
          flags = flags.add(Inclusion.LOWER);
        }
        if (last == UPPER_INCLUSIVE) {
          flags = flags.add(Inclusion.UPPER);
        }
        return Optional.of(new RangeMembers(lower.get(), upper.get(), flags));
      }
    }
    return Optional.empty();
  }

  private static Optional<ValueAndType> value(Object value, Iterable<? extends ValueType> candidates) {
    try {
      return Optional.of(ValueAndType.inferType(value, candidates));
    } catch (TypeException e) {
      return Optional.empty();
    }
  }

  record RangeMembers(@Nonnull ValueAndType lowerBound, @Nonnull ValueAndType upperBound, @Nonnull Flags<Inclusion> inclusions) {}

}
