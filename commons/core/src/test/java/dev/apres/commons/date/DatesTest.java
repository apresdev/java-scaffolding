package dev.apres.scaffolding.date;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.SignStyle;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;

class DatesTest extends BaseTest implements TestDates {

  private static final DateTimeFormatter TIMESTAMP_FORMATTER = new DateTimeFormatterBuilder()
      .appendValue(ChronoField.INSTANT_SECONDS, 1, 14, SignStyle.NEVER)
      .appendValue(ChronoField.MILLI_OF_SECOND, 3)
      .toFormatter();

  private Dates dates;

  @BeforeEach
  void beforeEach() throws Exception {
    dates = new Dates(CLOCK);
  }

  @Test
  void testEpoch() throws Exception {
    Truth.assertThat(dates.epoch().toEpochMilli()).isEqualTo(EPOCH_MS);
  }

  @Test
  void testEpochMs() throws Exception {
    Truth.assertThat(dates.epochMs()).isEqualTo(EPOCH_MS);
  }

  @Test
  void testNow() throws Exception {
    Truth.assertThat(dates.now())
        .isEqualTo(ZonedDateTime.ofInstant(Instant.ofEpochMilli(EPOCH_MS), Dates.DEFAULT_TIME_ZONE));
  }

  @Test
  void testFromEpochMs() throws Exception {
    Truth.assertThat(dates.fromEpochMs(EPOCH_MS))
        .isEqualTo(ZonedDateTime.ofInstant(Instant.ofEpochMilli(EPOCH_MS), Dates.DEFAULT_TIME_ZONE));
  }

  @Test
  void testFromEpochMsWithTimeZone() throws Exception {
    Truth.assertThat(dates.fromEpochMs(EPOCH_MS, EST).toInstant().toEpochMilli()).isEqualTo(EPOCH_MS);
  }

  @Test
  void testFromEpochMsCustomDefaultTimeZone() throws Exception {
    dates = new Dates(CLOCK, EST);
    Truth.assertThat(dates.fromEpochMs(EPOCH_MS))
        .isEqualTo(ZonedDateTime.ofInstant(Instant.ofEpochMilli(EPOCH_MS), EST));
  }

  @Test
  void testToEpochMs() throws Exception {
    Truth.assertThat(dates.toEpochMs(dates.now())).isEqualTo(EPOCH_MS);
  }

  @Test
  void testToZone() throws Exception {
    Truth.assertThat(dates.toZone(dates.now(), EST))
        .isEqualTo(ZonedDateTime.ofInstant(Instant.ofEpochMilli(EPOCH_MS), EST));
  }

  @Test
  void testFormat() throws Exception {
    Truth.assertThat(dates.format(dates.now())).isEqualTo(MOCK_DATE);
  }

  @Test
  void testFormatTimestamp() throws Exception {
    Truth.assertThat(dates.format(EPOCH_MS)).isEqualTo(MOCK_DATE);
  }

  @Test
  void testFormatWithZeroMillis() throws Exception {
    Truth.assertThat(dates.format(1_234_567_890_000L)).isEqualTo("2009-02-13T23:31:30.000Z");
  }

  @Test
  void testFormatWithTimeZone() throws Exception {
    Truth.assertThat(dates.format(dates.fromEpochMs(EPOCH_MS, EST))).isEqualTo("2009-02-13T18:31:30.123-05:00");
  }

  @Test
  void testFormatWithStringPattern() throws Exception {
    Truth.assertThat(dates.format(dates.now(), "yy-MM-dd")).isEqualTo("09-02-13");
  }

  @Test
  void testFormatWithBadStringPattern() throws Exception {
    Assertions.assertThrows(IllegalArgumentException.class, () -> dates.format(dates.now(), "bad"));
  }

  @Test
  void testFormatWithFormatter() throws Exception {
    Truth.assertThat(dates.format(dates.now(), dates.formatterFor("MMM dd YYYY HH:mm"))).isEqualTo("Feb 13 2009 23:31");
  }

  @Test
  void testFormatWithNanos() throws Exception {
    Truth.assertThat(dates.format(dates.now().withNano(123_456_789))).isEqualTo("2009-02-13T23:31:30.123456789Z");
  }

  @Test
  void testFormatAsTimestamp() throws Exception {
    Truth.assertThat(dates.format(dates.now(), new DateTimeFormatterBuilder()
        .appendValue(ChronoField.INSTANT_SECONDS, 1, 14, SignStyle.NEVER)
        .appendValue(ChronoField.MILLI_OF_SECOND, 3)
        .toFormatter())).isEqualTo("1234567890123");
  }

  @Test
  void testParse() throws Exception {
    Truth.assertThat(dates.parse(MOCK_DATE)).isEqualTo(dates.now());
  }

  @Test
  void testParseWithNanos() throws Exception {
    Truth.assertThat(dates.parse("2009-02-13T23:31:30.123456789Z"))
        .isEqualTo(dates.now().withNano(123_456_789));
  }

  @Test
  void testParseWithTimeZone() throws Exception {
    Truth.assertThat(dates.parse("2009-02-13T18:31:30.123-05:00"))
        .isEqualTo(dates.toZone(dates.now(), EST));
  }

  @Test
  void testParseWithFormat() throws Exception {
    Truth.assertThat(dates.parse("09/02/13", "yy/MM/dd")).isEqualTo(dates.now().truncatedTo(ChronoUnit.DAYS));
  }

  @Test
  void testParseWithBadFormat() throws Exception {
    Assertions.assertThrows(IllegalArgumentException.class, () -> dates.parse(MOCK_DATE, "bad"));
  }

  @Test
  void testParseBadDate() throws Exception {
    Assertions.assertThrows(DateTimeParseException.class, () -> dates.parse("bad"));
  }

  @Test
  void testParseWithFormatter() throws Exception {
    Truth.assertThat(dates.parse(MOCK_DATE, DateTimeFormatter.ISO_DATE_TIME)).isEqualTo(dates.now());
  }

  @Test
  void testParseWithoutDate() throws Exception {
    ZonedDateTime time = dates.parse("23:31:30", "HH:mm:ss");
    Truth.assertThat(time.get(ChronoField.YEAR)).isEqualTo(1970);
    Truth.assertThat(time.get(ChronoField.MONTH_OF_YEAR)).isEqualTo(1);
    Truth.assertThat(time.get(ChronoField.DAY_OF_MONTH)).isEqualTo(1);
    Truth.assertThat(time.get(ChronoField.HOUR_OF_DAY)).isEqualTo(23);
    Truth.assertThat(time.get(ChronoField.MINUTE_OF_HOUR)).isEqualTo(31);
    Truth.assertThat(time.get(ChronoField.SECOND_OF_MINUTE)).isEqualTo(30);
    Truth.assertThat(time.get(ChronoField.NANO_OF_SECOND)).isEqualTo(0);
  }

  @Test
  void testParseTimestamp() throws Exception {
    Truth.assertThat(dates.parse("1234567890123", TIMESTAMP_FORMATTER)).isEqualTo(dates.now());
  }

  @Test
  void testParseTimestampInCustomTimeZone() throws Exception {
    dates = new Dates(CLOCK, EST);
    Truth.assertThat(dates.parse("1234567890123", TIMESTAMP_FORMATTER)).isEqualTo(dates.now().withZoneSameInstant(EST));
  }

}
