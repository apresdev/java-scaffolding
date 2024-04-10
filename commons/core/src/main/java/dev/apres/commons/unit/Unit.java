package dev.apres.scaffolding.unit;

import java.math.BigDecimal;

/**
 * A unit of value.
 */
public interface Unit<U extends Unit<U>> {

  /**
   * The name of the unit (ex: second).
   */
  String name();

  /**
   * The abbreviation for the unit (ex: s for second).
   */
  String abbreviation();

  /**
   * Converts the given quantity into the target unit.
   */
  BigDecimal convertTo(Number quantity, U target);

  /**
   * Provides a user-friendly representation of the quantity in this unit.
   */
  String userFriendly(Number quantity);

  /**
   * The plural form of the unit's name.
   */
  default String plural() {
    return name() + 's';
  }

}
