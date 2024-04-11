package dev.apres.scaffolding.unit;

import java.util.Locale;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.test.BaseTest;

class ByteUnitTest extends BaseTest {

  @ParameterizedTest
  @MethodSource("parseTestCases")
  void testParse(String value, Number quantity, ByteUnit unit) throws Exception {
    Truth.assertThat(UnitQuantity.parse(value, ByteUnit.class)).isEqualTo(new UnitQuantity<>(quantity, unit));
  }

  @ParameterizedTest
  @MethodSource("convertTestCases")
  void testConvert(ByteUnit from, ByteUnit to, double expected) throws Exception {
    Truth.assertThat(from.convertTo(1, to).doubleValue()).isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource("userFriendlyTestCases")
  void testUserFriendly(String userFriendly, UnitQuantity<ByteUnit> quantity) throws Exception {
    Truth.assertThat(quantity.userFriendly()).startsWith(userFriendly);
  }

  @ParameterizedTest
  @MethodSource("parseUserFriendlyTestCases")
  void testParseUserFriendlyValue(String userFriendly, UnitQuantity<ByteUnit> quantity) throws Exception {
    Truth.assertThat(UnitQuantity.parse(userFriendly, ByteUnit.class)).isEqualTo(quantity);
  }

  private static Stream<Arguments> parseTestCases() {
    Stream.Builder<Arguments> stream = Stream.builder();
    for (ByteUnit unit : ByteUnit.values()) {
      for (String q : new String[] { "3", "3 ", "3  ", "3.0 " }) {
        stream.add(Arguments.of(q + unit.name(), 3L, unit));
        stream.add(Arguments.of(q + unit.name().toUpperCase(Locale.ROOT), 3L, unit));
        stream.add(Arguments.of(q + unit.name().toLowerCase(Locale.ROOT), 3L, unit));
        stream.add(Arguments.of(q + unit.abbreviation(), 3L, unit));
        stream.add(Arguments.of(q + unit.abbreviation().toLowerCase(Locale.ROOT), 3L, unit));
      }
    }
    return stream.build();
  }

  private static Stream<Arguments> convertTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of(ByteUnit.KILO, ByteUnit.BYTE, 1000))
        .add(Arguments.of(ByteUnit.KIBI, ByteUnit.BYTE, 1024))
        .add(Arguments.of(ByteUnit.MEGA, ByteUnit.KILO, 1000))
        .add(Arguments.of(ByteUnit.MEBI, ByteUnit.KIBI, 1024))
        .add(Arguments.of(ByteUnit.GIGA, ByteUnit.MEGA, 1000))
        .add(Arguments.of(ByteUnit.GIBI, ByteUnit.MEBI, 1024))
        .add(Arguments.of(ByteUnit.TERA, ByteUnit.GIGA, 1000))
        .add(Arguments.of(ByteUnit.TEBI, ByteUnit.GIBI, 1024))
        .add(Arguments.of(ByteUnit.PETA, ByteUnit.TERA, 1000))
        .add(Arguments.of(ByteUnit.PEBI, ByteUnit.TEBI, 1024))
        .add(Arguments.of(ByteUnit.EXA, ByteUnit.PETA, 1000))
        .add(Arguments.of(ByteUnit.EXBI, ByteUnit.PEBI, 1024))

        .add(Arguments.of(ByteUnit.GIGA, ByteUnit.BYTE, 1_000_000_000))
        .add(Arguments.of(ByteUnit.MEBI, ByteUnit.BYTE, 1024 * 1024))
        .add(Arguments.of(ByteUnit.KIBI, ByteUnit.KILO, 1.024))
        .add(Arguments.of(ByteUnit.KILO, ByteUnit.KIBI, 1000.0 / 1024))
        .build();
  }

  private static Stream<Arguments> userFriendlyTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("1 KiB", new UnitQuantity<>(1024, ByteUnit.BYTE)))
        .add(Arguments.of("1 KB", new UnitQuantity<>(1000, ByteUnit.BYTE)))
        .add(Arguments.of("500 KB", new UnitQuantity<>(0.5, ByteUnit.MEGA)))
        .add(Arguments.of("512 KiB", new UnitQuantity<>(0.5, ByteUnit.MEBI)))
        .add(Arguments.of("5 GiB", new UnitQuantity<>(5L * 1024 * 1024 * 1024, ByteUnit.BYTE)))
        .add(Arguments.of("5 GB", new UnitQuantity<>(5e9, ByteUnit.BYTE)))
        .add(Arguments.of("0 B", new UnitQuantity<>(0, ByteUnit.BYTE)))
        .add(Arguments.of("0 B", new UnitQuantity<>(0, ByteUnit.EXA)))
        .build();
  }

  private static Stream<Arguments> parseUserFriendlyTestCases() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("1 KiB, 25 B", new UnitQuantity<>(1049, ByteUnit.BYTE)))
        .add(Arguments.of("1 MiB, 25 B", new UnitQuantity<>(1 * 1024 * 1024 + 25, ByteUnit.BYTE)))
        .build();
  }

}
