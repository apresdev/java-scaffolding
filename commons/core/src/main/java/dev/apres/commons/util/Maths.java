package dev.apres.scaffolding.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.function.BinaryOperator;
import javax.annotation.Nonnull;

/**
 * Utility to do mostly exact math.
 *
 * <p>See the not on {@link #divide(Number, Number)} for non-terminating divisions. Other operations are exact.
 */
public final class Maths {

  private static final MathContext MATH_CONTEXT = new MathContext(64, RoundingMode.HALF_UP);

  private Maths() {
    throw new AssertionError();
  }

  /**
   * Adds the 2 numbers.
   */
  @Nonnull
  public static BigDecimal add(@Nonnull Number left, @Nonnull Number right) {
    return execute(left, right, BigDecimal::add);
  }

  /**
   * Subtracts the 2 numbers.
   */
  @Nonnull
  public static BigDecimal subtract(@Nonnull Number left, @Nonnull Number right) {
    return execute(left, right, BigDecimal::subtract);
  }

  /**
   * Multiplies the 2 numbers.
   */
  @Nonnull
  public static BigDecimal multiply(@Nonnull Number left, @Nonnull Number right) {
    return execute(left, right, BigDecimal::multiply);
  }

  /**
   * Divides the 2 numbers.
   *
   * <p>Note that divisions can't always provide an exact result, when there are non-terminating decimals, like with {@code 1/3}. Instead of
   * failing such divisions, we provide a {@link MathContext} to the division to provide a precision. The precision should be good enough in most
   * contexts, but if an exact result is needed, don't use this.
   *
   * @see BigDecimal#divide(BigDecimal, MathContext)
   */
  @Nonnull
  public static BigDecimal divide(@Nonnull Number left, @Nonnull Number right) {
    return execute(left, right, (lhs, rhs) -> lhs.divide(rhs, MATH_CONTEXT));
  }

  /**
   * Compares 2 numbers.
   *
   * @return {@code -1}, {@code 0} or {@code 1} if the left number is smaller, equal to or bigger than right number
   */
  public static int compare(@Nonnull Number left, @Nonnull Number right) {
    return subtract(left, right).compareTo(BigDecimal.ZERO);
  }

  /**
   * Converts a number to a {@link BigDecimal} for exact math.
   */
  @Nonnull
  public static BigDecimal toBigDecimal(@Nonnull Number number) {
    if (number instanceof BigDecimal bigDecimal) {
      return bigDecimal;
    }
    if (number instanceof BigInteger bigInteger) {
      return new BigDecimal(bigInteger);
    }
    if (number instanceof Long) {
      return BigDecimal.valueOf(number.longValue());
    }
    return BigDecimal.valueOf(number.doubleValue());
  }

  @Nonnull
  private static BigDecimal execute(@Nonnull Number left, @Nonnull Number right, @Nonnull BinaryOperator<BigDecimal> operation) {
    return operation.apply(toBigDecimal(left), toBigDecimal(right));
  }

}
