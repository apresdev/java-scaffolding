package dev.apres.scaffolding.unit;

import java.time.Duration;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalUnit;
import java.util.Locale;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.test.BaseTest;

class DurationUnitTest extends BaseTest {

  @ParameterizedTest
  @MethodSource("parseTestCases")
  void testParse(String value, Number quantity, DurationUnit unit) throws Exception {
    Truth.assertThat(UnitQuantity.parse(value, DurationUnit.class)).isEqualTo(new UnitQuantity<>(quantity, unit));
  }

  @ParameterizedTest
  @MethodSource("convertTestCases")
  void testConvert(DurationUnit from, DurationUnit to, double expected) throws Exception {
    Truth.assertThat(from.convertTo(1, to).doubleValue()).isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource("temporalFieldTestCases")
  void testTemporalField(DurationUnit unit, TemporalField field) throws Exception {
    Truth.assertThat(unit.temporalField()).isEqualTo(field);
  }

  @ParameterizedTest
  @MethodSource("temporalUnitTestCases")
  void testTemporalUnit(DurationUnit unit, TemporalUnit temporalUnit) throws Exception {
    Truth.assertThat(unit.temporalUnit()).isEqualTo(temporalUnit);
  }

  @ParameterizedTest
  @MethodSource("temporalUnitTestCases")
  void testToDuration(DurationUnit unit, TemporalUnit temporalUnit) throws Exception {
    Truth.assertThat(unit.toDuration()).isEqualTo(Duration.of(1L, temporalUnit));
  }

  @ParameterizedTest
  @MethodSource("temporalUnitTestCases")
  void testValueToDuration(DurationUnit unit, TemporalUnit temporalUnit) throws Exception {
    Truth.assertThat(unit.toDuration(3)).isEqualTo(Duration.of(3L, temporalUnit));
  }

  @Test
  void testToDuration() throws Exception {
    Truth.assertThat(DurationUnit.SECOND.toDuration(2.5)).isEqualTo(Duration.ofMillis(2500));
  }

  @ParameterizedTest
  @MethodSource("userFriendlyTestCases")
  void testUserFriendly(String userFriendly, UnitQuantity<DurationUnit> quantity) throws Exception {
    Truth.assertThat(quantity.userFriendly()).startsWith(userFriendly);
  }

  @ParameterizedTest
  @MethodSource("parseUserFriendlyTestCases")
  void testParseUserFriendlyValue(String userFriendly, UnitQuantity<DurationUnit> quantity) throws Exception {
    Truth.assertThat(UnitQuantity.parse(userFriendly, DurationUnit.class)).isEqualTo(quantity);
  }

  private static Stream<Arguments> parseTestCases() {
    Stream.Builder<Arguments> stream = Stream.builder();
    for (DurationUnit unit : DurationUnit.values()) {
      for (String q : new String[] { "3", "3 ", "3  ", "3.0 " }) {
        stream.add(Arguments.of(q + unit.name(), 3L, unit));
        stream.add(Arguments.of(q + unit.name().toUpperCase(Locale.ROOT), 3L, unit));
        stream.add(Arguments.of(q + unit.name().toLowerCase(Locale.ROOT), 3L, unit));
        stream.add(Arguments.of(q + unit.abbreviation(), 3L, unit));
        if (unit != DurationUnit.MICRO) { // upper micro char is M
          stream.add(Arguments.of(q + unit.abbreviation().toLowerCase(Locale.ROOT), 3L, unit));
        }
      }
    }
    return stream.build();
  }

  private static Stream<Arguments> convertTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(DurationUnit.DAY, DurationUnit.HOUR, 24))
        .add(Arguments.of(DurationUnit.HOUR, DurationUnit.MINUTE, 60))
        .add(Arguments.of(DurationUnit.MINUTE, DurationUnit.SECOND, 60))
        .add(Arguments.of(DurationUnit.SECOND, DurationUnit.MILLI, 1_000))
        .add(Arguments.of(DurationUnit.MILLI, DurationUnit.MICRO, 1_000))
        .add(Arguments.of(DurationUnit.MICRO, DurationUnit.NANO, 1_000))
        .add(Arguments.of(DurationUnit.NANO, DurationUnit.NANO, 1))

        .add(Arguments.of(DurationUnit.DAY, DurationUnit.MILLI, 86_400_000))
        .add(Arguments.of(DurationUnit.DAY, DurationUnit.SECOND, 86_400))
        .add(Arguments.of(DurationUnit.DAY, DurationUnit.MINUTE, 1_440))
        .add(Arguments.of(DurationUnit.MILLI, DurationUnit.SECOND, 0.001))
        .build();
  }

  private static Stream<Arguments> temporalFieldTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(DurationUnit.DAY, ChronoField.DAY_OF_MONTH))
        .add(Arguments.of(DurationUnit.HOUR, ChronoField.HOUR_OF_DAY))
        .add(Arguments.of(DurationUnit.MINUTE, ChronoField.MINUTE_OF_HOUR))
        .add(Arguments.of(DurationUnit.SECOND, ChronoField.SECOND_OF_MINUTE))
        .add(Arguments.of(DurationUnit.MILLI, ChronoField.MILLI_OF_SECOND))
        .add(Arguments.of(DurationUnit.MICRO, ChronoField.MICRO_OF_SECOND))
        .add(Arguments.of(DurationUnit.NANO, ChronoField.NANO_OF_SECOND))
        .build();
  }

  private static Stream<Arguments> temporalUnitTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(DurationUnit.DAY, ChronoUnit.DAYS))
        .add(Arguments.of(DurationUnit.HOUR, ChronoUnit.HOURS))
        .add(Arguments.of(DurationUnit.MINUTE, ChronoUnit.MINUTES))
        .add(Arguments.of(DurationUnit.SECOND, ChronoUnit.SECONDS))
        .add(Arguments.of(DurationUnit.MILLI, ChronoUnit.MILLIS))
        .add(Arguments.of(DurationUnit.MICRO, ChronoUnit.MICROS))
        .add(Arguments.of(DurationUnit.NANO, ChronoUnit.NANOS))
        .build();
  }

  private static Stream<Arguments> userFriendlyTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("1 d", new UnitQuantity<>(86_400, DurationUnit.SECOND)))
        .add(Arguments.of("1 h", new UnitQuantity<>(3600, DurationUnit.SECOND)))
        .add(Arguments.of("12 h", new UnitQuantity<>(0.5, DurationUnit.DAY)))
        .add(Arguments.of("1 h, 1 m, 6 s", new UnitQuantity<>(3666, DurationUnit.SECOND)))
        .add(Arguments.of("1 h, 59 s", new UnitQuantity<>(3659, DurationUnit.SECOND)))
        .add(Arguments.of("12 h, 30 m", new UnitQuantity<>(12.5, DurationUnit.HOUR)))
        .add(Arguments.of("0 ns", new UnitQuantity<>(0, DurationUnit.NANO)))
        .add(Arguments.of("0 ns", new UnitQuantity<>(0, DurationUnit.DAY)))
        .build();
  }

  private static Stream<Arguments> parseUserFriendlyTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("1 h, 1 m, 6 s", new UnitQuantity<>(3666, DurationUnit.SECOND)))
        .add(Arguments.of("1 d, 6 ns", new UnitQuantity<>(24L * 60 * 60 * 1e9 + 6, DurationUnit.NANO)))
        .build();
  }

}
