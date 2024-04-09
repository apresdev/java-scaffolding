package dev.apres.scaffolding.unit;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalUnit;

import dev.apres.scaffolding.util.Maths;

/**
 * Enum of units to express a duration of time.
 */
public enum DurationUnit implements Unit<DurationUnit> {

  NANO("ns", ChronoUnit.NANOS, ChronoField.NANO_OF_SECOND),
  MICRO("µs", ChronoUnit.MICROS, ChronoField.MICRO_OF_SECOND),
  MILLI("ms", ChronoUnit.MILLIS, ChronoField.MILLI_OF_SECOND),
  SECOND("s", ChronoUnit.SECONDS, ChronoField.SECOND_OF_MINUTE),
  MINUTE("m", ChronoUnit.MINUTES, ChronoField.MINUTE_OF_HOUR),
  HOUR("h", ChronoUnit.HOURS, ChronoField.HOUR_OF_DAY),
  DAY("d", ChronoUnit.DAYS, ChronoField.DAY_OF_MONTH);

  private final String abbreviation;
  private final TemporalUnit temporalUnit;
  private final TemporalField temporalField;
  private final Duration duration;
  private final long nanos;

  DurationUnit(String abbreviation, TemporalUnit temporalUnit, TemporalField temporalField) {
    this.abbreviation = abbreviation;
    this.temporalUnit = temporalUnit;
    this.temporalField = temporalField;
    this.duration = Duration.of(1, temporalUnit);
    this.nanos = duration.toNanos();
  }

  @Override
  public String abbreviation() {
    return abbreviation;
  }

  @Override
  public BigDecimal convertTo(Number quantity, DurationUnit target) {
    return Maths.divide(Maths.multiply(quantity, nanos), target.nanos());
  }

  @Override
  public String userFriendly(Number quantity) {
    return UnitQuantity.userFriendly(quantity, this);
  }

  /**
   * Returns the {@link TemporalField} this unit corresponds to.
   */
  public TemporalField temporalField() {
    return temporalField;
  }

  /**
   * Returns the {@link TemporalUnit} this unit corresponds to.
   */
  public TemporalUnit temporalUnit() {
    return temporalUnit;
  }

  /**
   * Converts this duration unit into a JDK {@link Duration}.
   */
  public Duration toDuration() {
    return duration;
  }

  /**
   * Converts a duration expressed in this unit into a JDK {@link Duration}.
   */
  public Duration toDuration(long value) {
    return duration.multipliedBy(value);
  }

  /**
   * Converts a duration expressed in this unit into a JDK {@link Duration}.
   */
  public Duration toDuration(Number value) {
    return NANO.toDuration(convertTo(value, NANO).longValue());
  }

  private long nanos() {
    return nanos;
  }
}
