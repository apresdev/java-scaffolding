package dev.apres.scaffolding.type;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.test.BaseTest;

class NumberTypeTest extends BaseTest {

  @ParameterizedTest
  @MethodSource("numbers")
  void testInferType(Number number, NumberType type) throws Exception {
    Truth.assertThat(ValueAndType.inferType(number, NumberType.values()))
        .isEqualTo(new ValueAndType(number, type));
  }

  @ParameterizedTest
  @MethodSource("strings")
  void testInferParsed(String number, Number parsed, NumberType type) throws Exception {
    Truth.assertThat(ValueAndType.inferType(number, NumberType.values()))
        .isEqualTo(new ValueAndType(parsed, type, number));
  }

  @ParameterizedTest
  @MethodSource("casts")
  void testCast(NumberType type, Number value, Number expected) throws Exception {
    Truth.assertThat((Number) type.cast(value)).isEqualTo(expected);
  }

  @Test
  void testCastDateToNumber() throws Exception {
    Truth.assertThat((Number) NumberType.LONG.cast(TestDates.MOCK_ZDT)).isEqualTo(TestDates.EPOCH_MS);
  }

  @Test
  void testCastNotNumber() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> NumberType.BIG_DECIMAL.cast("not a number"));
  }

  private static Stream<Arguments> numbers() {
    return Stream.<Arguments>builder()
        .add(Arguments.of((short) 1, NumberType.SHORT))
        .add(Arguments.of(1, NumberType.INT))
        .add(Arguments.of(1L, NumberType.LONG))
        .add(Arguments.of(BigInteger.valueOf(1L), NumberType.BIG_INTEGER))
        .add(Arguments.of(1.0f, NumberType.FLOAT))
        .add(Arguments.of(1.0, NumberType.DOUBLE))
        .add(Arguments.of(BigDecimal.valueOf(1.0), NumberType.BIG_DECIMAL))
        .build();
  }

  private static Stream<Arguments> strings() {
    BigInteger bi = BigInteger.valueOf(Long.MAX_VALUE).multiply(BigInteger.TWO);
    BigDecimal bd = BigDecimal.valueOf(Double.MAX_VALUE).multiply(BigDecimal.valueOf(Long.MAX_VALUE));
    return Stream.<Arguments>builder()
        .add(Arguments.of("1", (short) 1, NumberType.SHORT))
        .add(Arguments.of("32768", 32_768, NumberType.INT))
        .add(Arguments.of("1234567890123", 1_234_567_890_123L, NumberType.LONG))
        .add(Arguments.of(bi.toString(), bi, NumberType.BIG_INTEGER))
        .add(Arguments.of("1.2", 1.2f, NumberType.FLOAT))
        .add(Arguments.of("1.2e64", 1.2e64, NumberType.DOUBLE))
        .add(Arguments.of("-1.2e64", -1.2e64, NumberType.DOUBLE))
        .add(Arguments.of(bd.toString(), bd, NumberType.BIG_DECIMAL))
        .add(Arguments.of(bd.multiply(BigDecimal.valueOf(-1L)).toString(), bd.multiply(BigDecimal.valueOf(-1L)), NumberType.BIG_DECIMAL))
        .build();
  }

  private static Stream<Arguments> casts() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(NumberType.SHORT, 1, (short) 1))
        .add(Arguments.of(NumberType.SHORT, 1.2, (short) 1))
        .add(Arguments.of(NumberType.INT, 1L, 1))
        .add(Arguments.of(NumberType.INT, 1.2, 1))
        .add(Arguments.of(NumberType.LONG, 1, 1L))
        .add(Arguments.of(NumberType.LONG, BigInteger.ONE, 1L))
        .add(Arguments.of(NumberType.LONG, BigDecimal.valueOf(1.2), 1L))
        .add(Arguments.of(NumberType.BIG_INTEGER, 1L, BigInteger.ONE))
        .add(Arguments.of(NumberType.FLOAT, 1.2, 1.2f))
        .add(Arguments.of(NumberType.DOUBLE, 1L, 1.0))
        .add(Arguments.of(NumberType.DOUBLE, BigDecimal.valueOf(1.2), 1.2))
        .add(Arguments.of(NumberType.BIG_DECIMAL, 1.2, BigDecimal.valueOf(1.2)))
        .build();
  }

}
