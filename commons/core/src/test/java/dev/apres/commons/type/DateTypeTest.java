package dev.apres.scaffolding.type;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAccessor;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.test.BaseTest;

class DateTypeTest extends BaseTest implements TestDates {

  @ParameterizedTest
  @MethodSource("dates")
  void testInferType(TemporalAccessor date, DateType type) throws Exception {
    Truth.assertThat(ValueAndType.inferType(date, DateType.values()))
        .isEqualTo(new ValueAndType(date, type));
  }

  @ParameterizedTest
  @MethodSource("strings")
  void testInferParsed(String date, TemporalAccessor parsed, DateType type) throws Exception {
    Truth.assertThat(ValueAndType.inferType(date, DateType.values()))
        .isEqualTo(new ValueAndType(parsed, type, date));
  }

  @Test
  void testCastZonedDateToLocalDate() throws Exception {
    Truth.assertThat((LocalDate) DateType.DATE.cast(MOCK_ZDT)).isEqualTo(LocalDate.of(2009, 2, 13));
  }

  @Test
  void testCastZonedDateToLocalTime() throws Exception {
    Truth.assertThat((LocalTime) DateType.TIME.cast(MOCK_ZDT)).isEqualTo(LocalTime.of(23, 31, 30, 123_000_000));
  }

  @Test
  void testCastLocalDateToZonedDateTime() throws Exception {
    Truth.assertThat((ZonedDateTime) DateType.ZONED_DATE_TIME.cast(LocalDate.of(2009, 2, 13))).isEqualTo(MOCK_ZDT.truncatedTo(ChronoUnit.DAYS));
  }

  @Test
  void testCastNumberToDate() throws Exception {
    Truth.assertThat((ZonedDateTime) DateType.ZONED_DATE_TIME.cast(EPOCH_MS)).isEqualTo(MOCK_ZDT);
  }

  @Test
  void testCastBadDate() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> DateType.ZONED_DATE_TIME.cast("not a date"));
  }

  private static Stream<Arguments> dates() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(MOCK_ZDT, DateType.ZONED_DATE_TIME))
        .add(Arguments.of(LocalDate.of(2009, 2, 13), DateType.DATE))
        .add(Arguments.of(LocalTime.of(23, 31, 30), DateType.TIME))
        .build();
  }

  private static Stream<Arguments> strings() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(MOCK_DATE, MOCK_ZDT, DateType.ZONED_DATE_TIME))
        .add(Arguments.of(DateTimeFormatter.RFC_1123_DATE_TIME.format(MOCK_ZDT), MOCK_ZDT.truncatedTo(ChronoUnit.SECONDS), DateType.ZONED_DATE_TIME))
        .add(Arguments.of("2009-02-13", LocalDate.of(2009, 2, 13), DateType.DATE))
        .add(Arguments.of("23:31:30", LocalTime.of(23, 31, 30), DateType.TIME))
        .build();
  }

}
