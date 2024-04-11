package dev.apres.scaffolding.range;

import java.time.LocalDate;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.flags.EnumFlags;
import dev.apres.scaffolding.range.Range.Inclusion;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.type.ValueAndType;

class IntervalTypeTest extends BaseTest {

  @Test
  void testName() throws Exception {
    Truth.assertThat(IntervalType.INTERVAL_TYPE.name()).isEqualTo("Interval");
  }

  @Test
  void testJavaType() throws Exception {
    Truth.assertThat(IntervalType.INTERVAL_TYPE.javaType()).isEqualTo(DateRange.class);
  }

  @Test
  void testBuild() throws Exception {
    Truth.assertThat(IntervalType.INTERVAL_TYPE.build(TestDates.MOCK_ZDT, TestDates.MOCK_ZDT.plusDays(1)))
        .isEqualTo(new DateRange(TestDates.MOCK_ZDT, TestDates.MOCK_ZDT.plusDays(1)));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("toParse")
  void testParse(String value, DateRange range) throws Exception {
    Truth.assertThat(ValueAndType.inferType(value, IntervalType.INTERVAL_TYPE))
        .isEqualTo(new ValueAndType(range, IntervalType.INTERVAL_TYPE, value));
  }

  @ParameterizedTest
  @MethodSource("invalid")
  void testParseInvalidRange(String value) throws Exception {
    Truth.assertThat(IntervalType.INTERVAL_TYPE.parse(value)).isEmpty();
  }

  private static Stream<Arguments> toParse() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("[2009-02-13, 2009-02-16]", new DateRange(
            LocalDate.of(2009, 2, 13),
            LocalDate.of(2009, 2, 16),
            EnumFlags.of(Inclusion.LOWER, Inclusion.UPPER)
        )))
        .add(Arguments.of("[2009-02-13, 2009-02-16[", new DateRange(
            LocalDate.of(2009, 2, 13),
            LocalDate.of(2009, 2, 16),
            EnumFlags.of(Inclusion.LOWER)
        )))
        .add(Arguments.of("]2009-02-13, 2009-02-16]", new DateRange(
            LocalDate.of(2009, 2, 13),
            LocalDate.of(2009, 2, 16),
            EnumFlags.of(Inclusion.UPPER)
        )))
        .add(Arguments.of("]2009-02-13, 2009-02-16[", new DateRange(
            LocalDate.of(2009, 2, 13),
            LocalDate.of(2009, 2, 16),
            EnumFlags.empty()
        )))
        .build();
  }

  private static Stream<Arguments> invalid() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("[2009-02-13, b]"))
        .add(Arguments.of("[a, b]"))
        .add(Arguments.of("a, b"))
        .add(Arguments.of("[2009-02-13,2009-02-16]"))
        .add(Arguments.of("[2009-02-13, 2009-02-14, 2009-02-15]"))
        .build();
  }

}
