package dev.apres.scaffolding.date;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalQueries;
import java.util.Locale;
import java.util.TimeZone;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.registry.ConcurrentRegistry;
import dev.apres.scaffolding.registry.Registry;

/**
 * Utility to work with dates.
 *
 * <p>This provides helper methods to work with the {@code java.time} package, and mainly {@link ZonedDateTime}.
 *
 * <p>The helper methods are accessible through the default instance {@link Dates#INSTANCE} using the default {@link Clock#systemUTC()} clock. Most
 * of the time, using {@link Dates#INSTANCE} should be all that's needed in the code, however there may be cases where for unit testing the clock
 * needs to be mocked to be able to control time. In those cases, the dates utility should rather be injected so that the clock can be controlled in
 * unit tests through {@link Dates#Dates(Clock)}.
 */
public final class Dates {

  // tracks created date time formatters by patterns to avoid re-creating instances for the same pattern
  private static final Registry<String, DateTimeFormatter> FORMATTERS = new ConcurrentRegistry<>("date formatters");
  private static final int EPOCH_YEAR_ZERO = 1970;

  /**
   * Zulu time zone, equivalent to UTC.
   */
  public static final ZoneId ZULU = ZoneId.of("Z");
  /**
   * Default time zone used when none is provided, referring to {@link #ZULU}.
   *
   * <p>The use of Zulu, rather than UTC, which are equivalent, is to simply use the more concise {@code z} for formatted dates as the time zone,
   * rather than {@code UTC}.
   */
  public static final ZoneId DEFAULT_TIME_ZONE = ZULU;
  /**
   * ISO8601 date and time format with second precision.
   */
  public static final String ISO8601_SEC_PATTERN = "yyyy-MM-dd'T'HH:mm:ss[z]";
  /**
   * ISO8601 date and time format with millisecond precision.
   */
  public static final String ISO8601_MS_PATTERN = "yyyy-MM-dd'T'HH:mm:ss.SSS[z]";
  /**
   * ISO8601 date and time formatter with nanosecond precision.
   *
   * <p>Formatted dates will only show millisecond precision if that's all that is available, but will show nanosecond precision if available.
   */
  public static final DateTimeFormatter ISO8601_NS_FORMATTER =
      new DateTimeFormatterBuilder()
          .parseCaseInsensitive()
          .append(DateTimeFormatter.ISO_LOCAL_DATE)
          .appendLiteral('T')
          .appendValue(ChronoField.HOUR_OF_DAY, 2)
          .appendLiteral(':')
          .appendValue(ChronoField.MINUTE_OF_HOUR, 2)
          .optionalStart()
          .appendLiteral(':')
          .appendValue(ChronoField.SECOND_OF_MINUTE, 2)
          .optionalStart()
          .appendFraction(ChronoField.NANO_OF_SECOND, 3, 9, true)
          .optionalStart()
          .appendOffsetId()
          .optionalStart()
          .appendLiteral('[')
          .parseCaseSensitive()
          .appendZoneRegionId()
          .appendLiteral(']')
          .toFormatter(Locale.ENGLISH);
  /**
   * Default date and time formatter used when none is provided, using {@link #ISO8601_NS_FORMATTER}.
   */
  public static final DateTimeFormatter DEFAULT_FORMATTER = ISO8601_NS_FORMATTER;
  /**
   * Reference to an instance of {@link Dates} using {@link Clock#systemUTC()} and {@link #DEFAULT_TIME_ZONE}.
   */
  public static final Dates INSTANCE = new Dates();

  private final Clock clock;
  private final ZoneId timeZone;

  /**
   * Creates a new instance using the provided clock and time zone.
   *
   * <p>This should only be used in tests to mock the clock and control time.
   *
   * @param clock the clock to use
   */
  public Dates(@Nonnull Clock clock, @Nonnull ZoneId timeZone) {
    this(clock, timeZone, false);
  }

  /**
   * Creates a new instance using the provided clock.
   *
   * <p>This should only be used in tests to mock the clock and control time.
   *
   * @param clock the clock to use
   */
  public Dates(@Nonnull Clock clock) {
    this(clock, DEFAULT_TIME_ZONE);
  }

  /* default */ Dates(@Nonnull Clock clock, @Nonnull ZoneId timeZone, boolean setDefaultTimeZone) {
    super();
    this.clock = clock;
    this.timeZone = timeZone;
    if (setDefaultTimeZone) {
      TimeZone.setDefault(TimeZone.getTimeZone(timeZone));
    }
  }

  // use Dates.INSTANCE
  private Dates() {
    this(Clock.systemUTC());
  }

  /**
   * Provides the current time as an {@link Instant}.
   *
   * @return the current time
   */
  @Nonnull
  public Instant epoch() {
    return Instant.now(clock);
  }

  /**
   * Provides the current time in milliseconds since epoch.
   *
   * @return the current time
   */
  public long epochMs() {
    return epoch().toEpochMilli();
  }

  /**
   * Provides the current time as a {@link ZonedDateTime}.
   *
   * @return the current time
   */
  @Nonnull
  public ZonedDateTime now() {
    return ZonedDateTime.now(clock);
  }

  /**
   * Converts a timestamp in milliseconds since epoch into a {@link ZonedDateTime}, assuming the default time zone.
   *
   * @param epochMs the timestamp
   * @return the equivalent date and time in the default time zone
   */
  @Nonnull
  public ZonedDateTime fromEpochMs(long epochMs) {
    return fromEpochMs(epochMs, timeZone);
  }

  /**
   * Converts a timestamp in milliseconds since epoch into a {@link ZonedDateTime} in the given time zone.
   *
   * @param epochMs the timestamp
   * @param timeZone the time zone
   * @return the equivalent date and time in the provides time zone
   */
  @Nonnull
  public ZonedDateTime fromEpochMs(long epochMs, @Nonnull ZoneId timeZone) {
    return ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMs), timeZone);
  }

  /**
   * Converts a {@link ZonedDateTime} into a timestamp in milliseconds since epoch.
   *
   * @param date the date
   * @return the timestamp
   */
  public long toEpochMs(@Nonnull ZonedDateTime date) {
    return Instant.from(date).toEpochMilli();
  }

  /**
   * Converts a {@link ZonedDateTime} to the given time zone.
   *
   * @param date the date
   * @param timeZone the target time zone
   * @return the equivalent date in the given time zone
   */
  @Nonnull
  public ZonedDateTime toZone(@Nonnull ZonedDateTime date, @Nonnull ZoneId timeZone) {
    return date.withZoneSameInstant(timeZone);
  }

  /**
   * Formats the provided date using the default formatter.
   *
   * @param date the date to format
   * @return the formatted date
   */
  @Nonnull
  public String format(@Nonnull ZonedDateTime date) {
    return format(date, DEFAULT_FORMATTER);
  }

  /**
   * Formats a timestamp in milliseconds since epoch using the default formatter.
   *
   * @param epochMs the timestamp
   * @return the formatted date
   */
  @Nonnull
  public String format(long epochMs) {
    return format(fromEpochMs(epochMs));
  }

  /**
   * Formats the provided date using the provided format.
   *
   * @param date the date to format
   * @param format the format to use
   * @return the formatted date
   */
  @Nonnull
  public String format(@Nonnull ZonedDateTime date, @Nonnull String format) {
    return format(date, formatterFor(format));
  }

  /**
   * Formats the provided date using the provided formatter.
   *
   * @param date the date to format
   * @param formatter the formatter to use
   * @return the formatted date
   */
  @Nonnull
  public String format(@Nonnull ZonedDateTime date, @Nonnull DateTimeFormatter formatter) {
    return formatter.format(date);
  }

  /**
   * Parses the provided formatted date into a {@link ZonedDateTime}.
   *
   * @param date the date to parse
   * @return the parsed date
   */
  @Nonnull
  public ZonedDateTime parse(@Nonnull String date) {
    return parse(date, DEFAULT_FORMATTER);
  }

  /**
   * Parses the provided formatted date into a {@link ZonedDateTime} using the provided format.
   *
   * @param date the date to parse
   * @param format the format to use
   * @return the parsed date
   */
  @Nonnull
  public ZonedDateTime parse(@Nonnull String date, @Nonnull String format) {
    return parse(date, formatterFor(format));
  }

  /**
   * Parses the provided formatted date into a {@link ZonedDateTime} using the provided formatter.
   *
   * @param date the date to parse
   * @param formatter the formatter to use
   * @return the parsed date
   */
  @Nonnull
  public ZonedDateTime parse(@Nonnull String date, @Nonnull DateTimeFormatter formatter) {
    return toZonedDateTime(formatter.parse(date));
  }

  /**
   * Provides the {@link DateTimeFormatter} for the given format.
   *
   * <p>This relies on a thread-safe hash map to re-use instances of a formatter that was already created for a given format.
   *
   * @param format the format
   * @return the formatter for the given format
   */
  @Nonnull
  public DateTimeFormatter formatterFor(@Nonnull String format) {
    return FORMATTERS.getOrCreate(format, () -> DateTimeFormatter.ofPattern(format, Defaults.DEFAULT_LOCALE));
  }

  private ZonedDateTime toZonedDateTime(@Nonnull TemporalAccessor date) {
    return convertToZonedDateTime(date, timeZone);
  }

  @Nonnull
  public static ZonedDateTime convertToZonedDateTime(@Nonnull TemporalAccessor date) {
    return convertToZonedDateTime(date, DEFAULT_TIME_ZONE);
  }

  @Nonnull
  public static ZonedDateTime convertToZonedDateTime(@Nonnull TemporalAccessor date, @Nonnull ZoneId timeZone) {
    if (date.isSupported(ChronoField.INSTANT_SECONDS)) {
      if (date.query(TemporalQueries.zone()) == null) {
        return ZonedDateTime.ofInstant(Instant.from(date), timeZone);
      }
      return ZonedDateTime.from(date);
    }
    return ZonedDateTime.of(
        getField(date, ChronoField.YEAR),
        getField(date, ChronoField.MONTH_OF_YEAR),
        getField(date, ChronoField.DAY_OF_MONTH),
        getField(date, ChronoField.HOUR_OF_DAY),
        getField(date, ChronoField.MINUTE_OF_HOUR),
        getField(date, ChronoField.SECOND_OF_MINUTE),
        getField(date, ChronoField.NANO_OF_SECOND),
        timeZone
    );
  }

  private static int getField(TemporalAccessor date, ChronoField field) {
    return date.isSupported(field) ? date.get(field) : defaultFieldValue(field);
  }

  private static int defaultFieldValue(ChronoField field) {
    return switch (field) {
      case YEAR -> EPOCH_YEAR_ZERO;
      case MONTH_OF_YEAR, DAY_OF_MONTH -> 1;
      default -> 0;
    };
  }

}
