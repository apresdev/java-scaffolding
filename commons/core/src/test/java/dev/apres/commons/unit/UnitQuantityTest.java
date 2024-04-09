package dev.apres.scaffolding.unit;

import java.math.BigDecimal;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import com.google.re2j.Pattern;
import nl.jqno.equalsverifier.api.SingleTypeEqualsVerifierApi;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;
import dev.apres.scaffolding.unit.UnitQuantityTest.DistanceUnit;
import dev.apres.scaffolding.util.Maths;

class UnitQuantityTest extends BaseTest implements TestModelObject<UnitQuantity<DistanceUnit>> {

  enum DistanceUnit implements Unit<DistanceUnit> {
    INCH {
      @Override
      public String abbreviation() {
        return "in";
      }

      @Override
      public String plural() {
        return "inches";
      }

      @Override
      public BigDecimal convertTo(Number quantity, DistanceUnit target) {
        return target == FOOT ? Maths.divide(quantity, 12) : Maths.toBigDecimal(quantity);
      }
    },
    FOOT {
      @Override
      public String abbreviation() {
        return "ft";
      }

      @Override
      public String plural() {
        return "feet";
      }

      @Override
      public BigDecimal convertTo(Number quantity, DistanceUnit target) {
        return target == INCH ? Maths.multiply(quantity, 12L) : Maths.toBigDecimal(quantity);
      }
    };

    @Override
    public String userFriendly(Number quantity) {
      return UnitQuantity.userFriendly(quantity, this);
    }
  }

  @Override
  public InstanceWrapper<UnitQuantity<DistanceUnit>> instances() {
    return new InstanceWrapper<>(
        () -> new UnitQuantity<>(12, DistanceUnit.FOOT),
        new UnitQuantity<>(12, DistanceUnit.INCH)
    );
  }

  @Override
  public SingleTypeEqualsVerifierApi<UnitQuantity<DistanceUnit>> equalsVerifier() {
    return TestModelObject.super.equalsVerifier()
        .withPrefabValues(Number.class, 12, BigDecimal.valueOf(34.5))
        .withPrefabValues(Pattern.class, Pattern.compile("\\w+"), Pattern.compile("\\d+"));
  }

  @Test
  void testNegativeQuantity() throws Exception {
    Assertions.assertThrows(InvalidArgumentException.class, () -> new UnitQuantity<>(-1, DistanceUnit.FOOT));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
          "5ft",
          "5 ft",
          "5 foot",
          "5foot",
          "5 feet",
          "5feet",
          "5FT",
          "5 FT",
          "5 FOOT",
          "5FOOT",
          "5 FEET",
          "5FEET",
          "5.0 feet"
      }
  )
  void testParse(String value) throws Exception {
    Truth.assertThat(UnitQuantity.parse(value, DistanceUnit.class)).isEqualTo(new UnitQuantity<>(5L, DistanceUnit.FOOT));
  }

  @ParameterizedTest
  @ValueSource(strings = { "3 yards", "NaN feet", "not a quantity" })
  void testParseBadValue(String value) throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> UnitQuantity.parse(value, DistanceUnit.class));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Can't parse '" + value + "' into a quantity of DistanceUnit");
  }

  @Test
  void testConvert() throws Exception {
    Truth.assertThat(new UnitQuantity<>(2, DistanceUnit.FOOT).convertTo(DistanceUnit.INCH).longValue()).isEqualTo(24L);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("stringTestCases")
  void testToString(String toString, UnitQuantity<DistanceUnit> quantity) throws Exception {
    Truth.assertThat(quantity.toString()).isEqualTo(toString);
    UnitQuantity<DistanceUnit> parsed = UnitQuantity.parse(toString, DistanceUnit.class);
    Truth.assertThat(parsed.unit()).isEqualTo(quantity.unit());
    Truth.assertThat(parsed.quantity().doubleValue()).isWithin(0.000_01).of(quantity.quantity().doubleValue());
  }

  @ParameterizedTest
  @MethodSource("userFriendlyTestCases")
  void testUserFriendly(String userFriendly, UnitQuantity<DistanceUnit> quantity) throws Exception {
    Truth.assertThat(quantity.userFriendly()).startsWith(userFriendly);
  }

  @ParameterizedTest
  @MethodSource("parseUserFriendlyTestCases")
  void testParseUserFriendlyValue(String userFriendly, UnitQuantity<DistanceUnit> quantity) throws Exception {
    Truth.assertThat(UnitQuantity.parse(userFriendly, DistanceUnit.class)).isEqualTo(quantity);
  }

  @Test
  void testFormat() throws Exception {
    Truth.assertThat(UnitQuantity.format(123_456)).isEqualTo("123,456");
  }

  private static Stream<Arguments> stringTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("5 ft", new UnitQuantity<>(5, DistanceUnit.FOOT)))
        .add(Arguments.of("5.2 ft", new UnitQuantity<>(5.2, DistanceUnit.FOOT)))
        .add(Arguments.of("5.23456 ft", new UnitQuantity<>(5.234_56, DistanceUnit.FOOT)))
        .add(Arguments.of("5.23457 ft", new UnitQuantity<>(5.234_567, DistanceUnit.FOOT)))
        .add(Arguments.of("123,456.789 ft", new UnitQuantity<>(123_456.789, DistanceUnit.FOOT)))
        .build();
  }

  private static Stream<Arguments> userFriendlyTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("2 ft, 6 in", new UnitQuantity<>(30, DistanceUnit.INCH)))
        .add(Arguments.of("6 in", new UnitQuantity<>(0.5, DistanceUnit.FOOT)))
        .add(Arguments.of("2 ft", new UnitQuantity<>(2, DistanceUnit.FOOT)))
        .add(Arguments.of("2 in", new UnitQuantity<>(2, DistanceUnit.INCH)))
        .add(Arguments.of("0 in", new UnitQuantity<>(0, DistanceUnit.FOOT)))
        .add(Arguments.of("0 in", new UnitQuantity<>(0, DistanceUnit.INCH)))
        .build();
  }

  private static Stream<Arguments> parseUserFriendlyTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("2 ft, 6 in", new UnitQuantity<>(30, DistanceUnit.INCH)))
        .add(Arguments.of("2 ft, 6 in, 3 in", new UnitQuantity<>(33, DistanceUnit.INCH)))
        .build();
  }

}
