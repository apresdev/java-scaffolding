package dev.apres.scaffolding.unit;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.re2j.Matcher;
import com.google.re2j.Pattern;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.ParameterizedMessage;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.registry.ConcurrentRegistry;
import dev.apres.scaffolding.registry.Registry;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Classes;
import dev.apres.scaffolding.util.Loop;
import dev.apres.scaffolding.util.Maths;

/**
 * A quantity expressed in a given unit.
 *
 * <p>Units should both implement {@link Unit} and be an enum, where the smalled unit is declared first, largest last.
 *
 * @param quantity the quantity
 * @param unit the unit
 * @param <U> the type of unit
 */
public record UnitQuantity<U extends Enum<U> & Unit<U>>(@Nonnull Number quantity, @Nonnull U unit) {

  private static final Pattern QUANTITY_AND_UNIT = Pattern.compile("([\\d.,]+)(?:\\s+)?([^,]+)(?:[,\\s]+)?");
  private static final int QUANTITY_GROUP = 1;
  private static final int UNIT_GROUP = 2;
  private static final Registry<Class<?>, Iterable<UnitWrapper>> UNITS = new ConcurrentRegistry<>("units");
  private static final int MAX_DECIMALS = 5;

  public UnitQuantity {
    Check.that(Maths.compare(quantity, BigDecimal.ZERO) >= 0)
        .otherwise(() -> SimpleMessage.of("Quantities must be positive: {} {}", quantity, unit));
  }

  /**
   * Converts the quantity into a different unit of the same type.
   */
  @Nonnull
  public BigDecimal convertTo(@Nonnull U target) {
    return unit.convertTo(quantity, target);
  }

  @Nonnull
  public String userFriendly() {
    return unit.userFriendly(quantity);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj instanceof UnitQuantity<?> other) {
      // as long as the quantity is equivalent, even if expressed in a different type, consider the quantities equal: 1L vs 1.0
      return unit == other.unit() && Maths.compare(quantity, other.quantity()) == 0;
    }
    return false;
  }

  @Override
  public int hashCode() {
    // make hash code consistent by converting the quantity to a BigDecimal
    return Objects.hash(unit, Maths.toBigDecimal(quantity));
  }

  @Override
  public String toString() {
    return Messages.format("{} {}", formatter().format(quantity), unit.abbreviation());
  }

  /**
   * Parses the string representation of the quantity expressed in a given unit into an instance of {@link UnitQuantity}.
   *
   * @param value the string value to parse
   * @param unitType the type of unit the quantity is expressed into
   */
  @Nonnull
  public static <U extends Enum<U> & Unit<U>> UnitQuantity<U> parse(@Nonnull String value, @Nonnull Class<U> unitType) {
    Supplier<ParameterizedMessage> errorMessage =
        () -> SimpleMessage.of("Can't parse '{}' into a quantity of {}", value, Classes.simpleName(unitType));
    Matcher matcher = QUANTITY_AND_UNIT.matcher(value);
    Iterable<UnitWrapper> units = UNITS.getOrCreate(unitType, () -> units(unitType));
    UnitQuantity<U> parsed = null;
    while (matcher.find()) {
      Number quantity;
      try {
        quantity = formatter().parse(matcher.group(QUANTITY_GROUP));
      } catch (ParseException e) {
        throw new InvalidArgumentException(errorMessage.get(), e);
      }
      parsed = addTo(parsed, quantity, matcher.group(UNIT_GROUP), units, errorMessage);
    }
    Check.that(parsed != null).otherwise(errorMessage);
    return parsed;
  }

  /**
   * Provides a user-friendly representation of a quantity in a unit by trying to express it as an integral number using the largest unit possible.
   *
   * @param quantity the quantity
   * @param unit the unit
   * @param <U> the type of unit
   * @return a user-friendly string representation of the quantity
   */
  @Nonnull
  public static <U extends Enum<U> & Unit<U>> String userFriendly(@Nonnull Number quantity, @Nonnull U unit) {
    return userFriendly(quantity, unit, EnumSet.allOf(unit.getDeclaringClass()));
  }

  /**
   * Provides a user-friendly representation of a quantity in a unit by trying to express it as an integral number using the largest unit possible.
   *
   * @param quantity the quantity
   * @param unit the unit
   * @param units the possible units to use to express the quantity from the smallest, to the largest
   * @param <U> the type of unit
   * @return a user-friendly string representation of the quantity
   */
  @Nonnull
  public static <U extends Enum<U> & Unit<U>> String userFriendly(@Nonnull Number quantity, @Nonnull U unit, @Nonnull Collection<? extends U> units) {
    StringBuilder userFriendly = new StringBuilder();
    List<U> candidates = List.copyOf(units);
    U smallest = candidates.get(0);
    // convert the quantity to the smallest unit to work with numbers as large as possible and avoid rounding issues non-terminating divisions
    BigDecimal remaining = unit.convertTo(quantity, smallest);
    if (remaining.compareTo(BigDecimal.ZERO) == 0) {
      append(userFriendly, BigDecimal.ZERO, smallest);
      return userFriendly.toString();
    }
    // for each unit from the largest, to the smallest (except the last one)
    for (U candidate : Lists.reverse(candidates.subList(1, candidates.size()))) {
      BigDecimal quantityInCandidateUnit = smallest.convertTo(remaining, candidate);
      // check if the quantity can be expressed as a positive integral value
      if (Maths.compare(quantityInCandidateUnit, BigDecimal.ONE) >= 0) {
        BigDecimal fractionalPart = quantityInCandidateUnit.remainder(BigDecimal.ONE);
        BigDecimal integralPart = quantityInCandidateUnit.divideToIntegralValue(BigDecimal.ONE);
        // append the integral part in the candidate unit to the user-friendly value
        append(userFriendly, integralPart, candidate);
        // compute the remaining quantity expressed in the smallest unit
        remaining = remaining.subtract(candidate.convertTo(integralPart, smallest));
        if (fractionalPart.compareTo(BigDecimal.ZERO) == 0) {
          return userFriendly.toString();
        }
      }
    }
    // if there is some quantity left, add it to the user-friendly expressed in the smallest unit
    if (remaining.compareTo(BigDecimal.ZERO) > 0) {
      append(userFriendly, remaining, smallest);
    }
    return userFriendly.toString();
  }

  public static String format(Number quantity) {
    return formatter().format(quantity);
  }

  private static <U extends Enum<U> & Unit<U>> Iterable<UnitWrapper> units(Class<U> unitType) {
    Set<U> units = EnumSet.allOf(unitType);
    return Loop.map(units, unit -> new UnitWrapper(unit, possibleUnits(unit)));
  }

  private static <U extends Unit<U>> Iterable<String> possibleUnits(U unit) {
    return ImmutableList.<String>builder()
        .add(unit.abbreviation())
        .add(unit.name())
        .add(unit.plural())
        .build();
  }

  private static <U extends Enum<U> & Unit<U>> UnitQuantity<U> addTo(
      UnitQuantity<? super U> parsed,
      Number quantity,
      String unit,
      Iterable<UnitWrapper> units,
      Supplier<? extends ParameterizedMessage> errorMessage
  ) {
    for (UnitWrapper wrapper : units) {
      for (String possibleUnit : wrapper.possibleUnits()) {
        if (possibleUnit.equalsIgnoreCase(unit)) {
          @SuppressWarnings("unchecked") U parsedUnit = (U) wrapper.unit();
          if (parsed == null) {
            return new UnitQuantity<>(quantity, parsedUnit);
          } else {
            return new UnitQuantity<>(Maths.add(quantity, parsed.convertTo(parsedUnit)), parsedUnit);
          }
        }
      }
    }
    throw new InvalidArgumentException(errorMessage.get());
  }

  private static void append(StringBuilder sb, BigDecimal quantity, Unit<?> unit) {
    if (!sb.isEmpty()) {
      sb.append(", ");
    }
    sb.append(formatter().format(quantity)).append(' ').append(unit.abbreviation());
  }

  private static NumberFormat formatter() {
    NumberFormat formatter = NumberFormat.getNumberInstance();
    formatter.setGroupingUsed(true);
    formatter.setMinimumFractionDigits(0);
    formatter.setMaximumFractionDigits(MAX_DECIMALS);
    return formatter;
  }

  private record UnitWrapper(Unit<?> unit, Iterable<String> possibleUnits) {}

}
