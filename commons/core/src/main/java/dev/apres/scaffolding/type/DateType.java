package dev.apres.scaffolding.type;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAccessor;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.date.Dates;

/**
 * {@link ValueType} for some {@link TemporalAccessor} types.
 *
 * <p>Only {@link LocalDate}, {@link LocalTime}, and {@link ZonedDateTime} are supported, which should cover most use cases.
 */
public enum DateType implements ValueType {

  DATE(LocalDate.class, LocalDate::from, List.of(
      DateTimeFormatter.ISO_LOCAL_DATE
  )),
  TIME(LocalTime.class, LocalTime::from, List.of(
      DateTimeFormatter.ISO_LOCAL_TIME
  )),
  ZONED_DATE_TIME(ZonedDateTime.class, Dates::convertToZonedDateTime, List.of(
      Dates.DEFAULT_FORMATTER,
      DateTimeFormatter.RFC_1123_DATE_TIME
  ));

  private final Class<?> javaType;
  private final Function<? super TemporalAccessor, TemporalAccessor> converter;
  private final List<DateTimeFormatter> formatters;

  DateType(Class<?> javaType, Function<? super TemporalAccessor, TemporalAccessor> converter, List<DateTimeFormatter> formatters) {
    this.javaType = javaType;
    this.converter = converter;
    this.formatters = formatters;
  }

  @Nonnull
  @Override
  public Class<?> javaType() {
    return javaType;
  }

  @Nonnull
  @Override
  @SuppressWarnings("PMD.EmptyCatchBlock")
  public <T> Optional<T> parse(@Nonnull String value) {
    for (DateTimeFormatter formatter : formatters) {
      try {
        return Optional.of(formatter.parse(value)).flatMap(this::convert);
      } catch (DateTimeParseException e) {
        // ignore
      }
    }
    return Optional.empty();
  }

  @Nonnull
  @Override
  @SuppressWarnings("unchecked")
  public <T> Optional<T> convert(@Nonnull Object value) {
    if (value instanceof TemporalAccessor temporalAccessor) {
      return Optional.of((T) converter.apply(temporalAccessor));
    }
    if (value instanceof Number number) {
      return Optional.of((T) Dates.INSTANCE.fromEpochMs(number.longValue()));
    }
    return Optional.empty();
  }

}
