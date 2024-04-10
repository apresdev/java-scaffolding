package dev.apres.scaffolding.util;

import java.math.BigDecimal;
import java.math.BigInteger;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class MathsTest extends BaseTest implements TestUtilities {

  @Test
  void testAdd() throws Exception {
    double expected = 0.3;
    Truth.assertThat(0.2 + 0.1).isNotEqualTo(expected);
    Truth.assertThat(Maths.add(0.2, 0.1).doubleValue()).isEqualTo(expected);
  }

  @Test
  void testIntAddOverflow() throws Exception {
    long expected = 2L * Integer.MAX_VALUE;
    Truth.assertThat(Integer.MAX_VALUE + Integer.MAX_VALUE).isNotEqualTo(expected);
    Truth.assertThat(Maths.add(Integer.MAX_VALUE, Integer.MAX_VALUE).longValue()).isEqualTo(expected);
  }

  @Test
  void testAddLongOverflow() throws Exception {
    Truth.assertThat(Maths.add(Long.MAX_VALUE, Long.MAX_VALUE).toBigIntegerExact())
        .isEqualTo(BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.valueOf(Long.MAX_VALUE)));
  }

  @Test
  void testSubtract() throws Exception {
    double expected = 0.2;
    Truth.assertThat(0.3 - 0.1).isNotEqualTo(expected);
    Truth.assertThat(Maths.subtract(0.3, 0.1).doubleValue()).isEqualTo(expected);
  }

  @Test
  void testSubtractOverflow() throws Exception {
    long expected = 2L * Integer.MIN_VALUE + 1;
    Truth.assertThat(Integer.MIN_VALUE - Integer.MAX_VALUE).isNotEqualTo(expected);
    Truth.assertThat(Maths.subtract(Integer.MIN_VALUE, Integer.MAX_VALUE).longValue()).isEqualTo(expected);
  }

  @Test
  void testMultiply() throws Exception {
    double expected = 0.02;
    Truth.assertThat(0.2 * 0.1).isNotEqualTo(expected);
    Truth.assertThat(Maths.multiply(0.2, 0.1).doubleValue()).isEqualTo(expected);
  }

  @Test
  void testMultiplyOverflow() throws Exception {
    long expected = 2L * Integer.MAX_VALUE;
    Truth.assertThat(2 * Integer.MAX_VALUE).isNotEqualTo(expected);
    Truth.assertThat(Maths.multiply(2, Integer.MAX_VALUE).longValue()).isEqualTo(expected);
  }

  @Test
  void testDivide() throws Exception {
    double expected = 1.5;
    Truth.assertThat(0.3 / 0.2).isNotEqualTo(expected);
    Truth.assertThat(Maths.divide(0.3, 0.2).doubleValue()).isEqualTo(expected);
  }

  @Test
  void testDivideNotExact() throws Exception {
    Truth.assertThat(Maths.divide(1, 3).doubleValue()).isWithin(1e-64).of(0.333_333_333_333_333_333);
  }

  @Test
  void testAddToBigInteger() throws Exception {
    BigInteger big = BigInteger.valueOf(Long.MAX_VALUE).multiply(BigInteger.valueOf(2L));
    BigDecimal result = Maths.add(big, 1);
    Truth.assertThat(result.toBigIntegerExact()).isEqualTo(big.add(BigInteger.valueOf(1L)));
    Truth.assertThat(result.longValue()).isEqualTo(-1);
    Assertions.assertThrows(ArithmeticException.class, result::longValueExact);
  }

  @Test
  void testAddToBigDecimal() throws Exception {
    BigDecimal big = BigDecimal.valueOf(Double.MAX_VALUE).multiply(BigDecimal.valueOf(2L));
    BigDecimal result = Maths.add(big, 1);
    Truth.assertThat(result.compareTo(big.add(BigDecimal.valueOf(1L)))).isEqualTo(0);
    Truth.assertThat(result.doubleValue()).isEqualTo(Double.POSITIVE_INFINITY);
  }

  @Test
  void testCompare() throws Exception {
    Truth.assertThat(Maths.compare(1, 2)).isEqualTo(-1);
    Truth.assertThat(Maths.compare(2, 1)).isEqualTo(1);
    Truth.assertThat(Maths.compare(1, 1)).isEqualTo(0);
    Truth.assertThat(Maths.compare(1, 1.0)).isEqualTo(0);
  }

}
