package dev.apres.scaffolding.range;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAccessor;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.range.Range.Inclusion;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;
import dev.apres.scaffolding.type.TypeException;

class DateRangeTest extends BaseTest implements TestModelObject<DateRange> {

  private static final LocalDate BEFORE = LocalDate.of(2009, 2, 12);
  private static final LocalDate LOWER = LocalDate.of(2009, 2, 13);
  private static final LocalDate INSIDE_1 = LocalDate.of(2009, 2, 14);
  private static final LocalDate INSIDE_2 = LocalDate.of(2009, 2, 15);
  private static final LocalDate UPPER = LocalDate.of(2009, 2, 16);
  private static final LocalDate AFTER = LocalDate.of(2009, 2, 17);
  private static final DateRange EXCLUSIVE = new DateRange(LOWER, UPPER);
  private static final DateRange INCLUSIVE = new DateRange(LOWER, UPPER, EnumFlags.of(Inclusion.LOWER, Inclusion.UPPER));
  private static final DateRange LOWER_INCLUSIVE = new DateRange(LOWER, UPPER, EnumFlags.of(Inclusion.LOWER));
  private static final DateRange UPPER_INCLUSIVE = new DateRange(LOWER, UPPER, EnumFlags.of(Inclusion.UPPER));

  @Override
  public InstanceWrapper<DateRange> instances() {
    return new InstanceWrapper<>(
        () -> new DateRange(LOWER, UPPER, EnumFlags.empty()),
        new DateRange(LocalTime.of(23, 31, 30), LocalTime.of(23, 35, 30), EnumFlags.of(Inclusion.LOWER, Inclusion.UPPER))
    );
  }

  @Override
  public boolean skipEqualsVerifier() {
    return true;
  }

  @Test
  void testInvalidRange() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> new DateRange(UPPER, LOWER));
  }

  @ParameterizedTest
  @MethodSource("contains")
  void testContains(DateRange range, TemporalAccessor value, boolean expected) throws Exception {
    Truth.assertThat(range.contains(value)).isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource("stringValue")
  void testToString(DateRange range, String value) throws Exception {
    Truth.assertThat(range.toString()).isEqualTo(value);
  }

  private static Stream<Arguments> contains() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(EXCLUSIVE, LOWER, false))
        .add(Arguments.of(EXCLUSIVE, INSIDE_1, true))
        .add(Arguments.of(EXCLUSIVE, INSIDE_2, true))
        .add(Arguments.of(EXCLUSIVE, UPPER, false))

        .add(Arguments.of(INCLUSIVE, BEFORE, false))
        .add(Arguments.of(INCLUSIVE, LOWER, true))
        .add(Arguments.of(INCLUSIVE, INSIDE_1, true))
        .add(Arguments.of(INCLUSIVE, INSIDE_2, true))
        .add(Arguments.of(INCLUSIVE, UPPER, true))
        .add(Arguments.of(INCLUSIVE, AFTER, false))

        .add(Arguments.of(LOWER_INCLUSIVE, LOWER, true))
        .add(Arguments.of(LOWER_INCLUSIVE, INSIDE_1, true))
        .add(Arguments.of(LOWER_INCLUSIVE, INSIDE_2, true))
        .add(Arguments.of(LOWER_INCLUSIVE, UPPER, false))

        .add(Arguments.of(UPPER_INCLUSIVE, LOWER, false))
        .add(Arguments.of(UPPER_INCLUSIVE, INSIDE_1, true))
        .add(Arguments.of(UPPER_INCLUSIVE, INSIDE_2, true))
        .add(Arguments.of(UPPER_INCLUSIVE, UPPER, true))
        .build();
  }

  private static Stream<Arguments> stringValue() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(EXCLUSIVE, "]2009-02-13, 2009-02-16["))
        .add(Arguments.of(INCLUSIVE, "[2009-02-13, 2009-02-16]"))
        .add(Arguments.of(LOWER_INCLUSIVE, "[2009-02-13, 2009-02-16["))
        .add(Arguments.of(UPPER_INCLUSIVE, "]2009-02-13, 2009-02-16]"))
        .build();
  }

}
