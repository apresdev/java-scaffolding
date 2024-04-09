package dev.apres.scaffolding.unit;

import java.math.BigDecimal;
import java.util.List;

import dev.apres.scaffolding.util.Maths;

/**
 * Enum of units to express an amount of bytes.
 */
public enum ByteUnit implements Unit<ByteUnit> {

  BYTE("", ByteBase.BASE2, 0),
  KILO("K", ByteBase.BASE10, 1),
  KIBI("Ki", ByteBase.BASE2, 1),
  MEGA("M", ByteBase.BASE10, 2),
  MEBI("Mi", ByteBase.BASE2, 2),
  GIGA("G", ByteBase.BASE10, 3),
  GIBI("Gi", ByteBase.BASE2, 3),
  TERA("T", ByteBase.BASE10, 4),
  TEBI("Ti", ByteBase.BASE2, 4),
  PETA("P", ByteBase.BASE10, 5),
  PEBI("Pi", ByteBase.BASE2, 5),
  EXA("E", ByteBase.BASE10, 6),
  EXBI("Ei", ByteBase.BASE2, 6);

  private final String abbreviation;
  private final BigDecimal value;

  ByteUnit(String abbreviation, ByteBase base, int exponent) {
    this.abbreviation = abbreviation + 'B';
    this.value = BigDecimal.valueOf(Math.pow(base.base(), exponent));
  }

  @Override
  public String abbreviation() {
    return abbreviation;
  }

  @Override
  public BigDecimal convertTo(Number quantity, ByteUnit target) {
    return Maths.divide(Maths.multiply(quantity, value), target.value());
  }

  @Override
  public String userFriendly(Number quantity) {
    BigDecimal kb = convertTo(quantity, KILO);
    // check if it should be expressed using base 10 or base 2 unit by checking the remainder when expressing it in KB
    // if it's zero, then it can be expressed as a multiple in base10 units
    if (kb.remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) == 0) {
      return UnitQuantity.userFriendly(quantity, this, List.of(BYTE, KILO, MEGA, GIGA, TERA, PETA, EXA));
    }
    // otherwise use base2
    return UnitQuantity.userFriendly(quantity, this, List.of(BYTE, KIBI, MEBI, GIBI, TEBI, PEBI, EXBI));
  }

  private BigDecimal value() {
    return value;
  }
}
