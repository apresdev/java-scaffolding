package dev.apres.scaffolding.generator.data;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collection;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.google.common.truth.Truth;
import com.google.re2j.Pattern;
import org.apache.commons.validator.routines.DomainValidator;
import org.apache.commons.validator.routines.EmailValidator;
import org.apache.commons.validator.routines.InetAddressValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class GenerateTest extends BaseTest {

  /**
   * The class under test.
   */
  Generate generate;

  @BeforeEach
  void setupTest() {
    // Instantiate the generator using a preset seed, this should guarantee to repeatability of testing.  It is an antipattern to run tests with
    // different inputs each time a test is run.
    generate = new Generate(215_657_634_687L);
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Base scalars
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  @Test
  void testString() {
    final var output = generate.string();
    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.length()).isAtMost((int) Short.MAX_VALUE);
  }

  @Test
  void testStringWithMax() {
    final var output = generate.string(256);
    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.length()).isAtMost(256);
  }

  @Test
  void testStringWithMinMax() {
    // Note, I recreate the random from the same seed per test, so we don't want to parameterize this test to run it multiple times.
    IntStream.rangeClosed(1, 100).forEach(round -> {
      final var minLength = 7;
      final var maxLength = 14;

      final var output = generate.string(maxLength, minLength);

      Truth.assertThat(output).isNotNull();
      Truth.assertThat(output.length()).isAtLeast(minLength);
      Truth.assertThat(output.length()).isAtMost(maxLength);
    });
  }

  @Test
  void testStringWithSameMinMax() {
    // Note, I recreate the random from the same seed per test, so we don't want to parameterize this test to run it multiple times.
    IntStream.rangeClosed(1, 100).forEach(round -> {
      final var minLength = 3;
      final var maxLength = 3;

      final var output = generate.string(maxLength, minLength);

      Truth.assertThat(output).isNotNull();
      Truth.assertThat(output.length()).isAtLeast(minLength);
      Truth.assertThat(output.length()).isAtMost(maxLength);
    });
  }

  @Test
  void testStringConditionsNotMet() {
    assertThrows(InvalidArgumentException.class, () -> generate.string(2, 6));
  }

  @Test
  void testInteger() {
    final var output = generate.integer();
    Truth.assertThat(output).isNotNull();
  }

  @Test
  void testIntegerWithMax() {
    final var output = generate.integer(256L);
    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output).isAtMost(BigInteger.valueOf(256));
  }

  @Test
  void testIntegerWithMinMax() {
    final var output = generate.integer(6L, 2L);
    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output).isAtLeast(BigInteger.valueOf(2));
    Truth.assertThat(output).isAtMost(BigInteger.valueOf(6));
  }

  @Test
  void testIntegerWithMinMaxMultipleOf() {
    final var output = generate.integer(16L, 2L, 3L);
    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output).isAtLeast(BigInteger.valueOf(2L));
    Truth.assertThat(output).isAtMost(BigInteger.valueOf(16L));
    Truth.assertThat(output.longValue() % 3L).isEqualTo(0);
  }

  @Test
  void testIntegerConditionsNotMet() {
    assertThrows(InvalidArgumentException.class, () -> generate.integer(2L, 6L));
  }

  @Test
  void testDecimal() {
    final var output = generate.decimal();
    Truth.assertThat(output).isNotNull();
  }

  @Test
  void testDecimalWithMax() {
    final var output = generate.decimal(256.0);
    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output).isAtMost(256.0);
  }

  @Test
  void testDecimalWithMinMax() {
    final var output = generate.decimal(6.0, 2.0);
    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output).isAtLeast(2.0);
    Truth.assertThat(output).isAtMost(6.0);
  }

  @Test
  void testDecimalWithMinMultipleOf() {
    final var multipleOf = 0.035;

    final var output = generate.decimal(null, 2.0, multipleOf);
    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output).isAtLeast(2.0);

    final var remainder = BigDecimal.valueOf(output)
        .remainder(BigDecimal.valueOf(multipleOf));

    Truth.assertThat(remainder.doubleValue()).isEqualTo(0.0);
  }

  @Test
  void testDecimalWithMaxMultipleOf() {
    final var multipleOf = 0.035;

    final var output = generate.decimal(32.0, null, multipleOf);
    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output).isAtMost(32.0);

    final var remainder = BigDecimal.valueOf(output)
        .remainder(BigDecimal.valueOf(multipleOf));

    Truth.assertThat(remainder.doubleValue()).isEqualTo(0.0);
  }

  @Test
  void testDecimalWithMinMaxMultipleOf() {
    final var multipleOf = 0.035;

    final var output = generate.decimal(32.0, 2.0, multipleOf);
    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output).isAtLeast(2.0);
    Truth.assertThat(output).isAtMost(32.0);

    final var remainder = BigDecimal.valueOf(output)
        .remainder(BigDecimal.valueOf(multipleOf));

    Truth.assertThat(remainder.doubleValue()).isEqualTo(0.0);
  }

  @Test
  void testDecimalNoConditions() {
    final var output = generate.decimal(null, null, null);
    Truth.assertThat(output).isNotNull();
  }

  @Test
  void testDecimalConditionsNotMet() {
    assertThrows(InvalidArgumentException.class, () -> generate.decimal(2.0, 6.0));
    assertThrows(InvalidArgumentException.class, () -> generate.decimal(2.0, 6.0, null));
  }

  @Test
  void testBoolean() {
    final var output = generate.bool();
    Truth.assertThat(output).isNotNull();
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Test formats
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  @Test
  void testEmail() {
    final var output = generate.email();
    Truth.assertThat(output).isNotNull();
    assertDoesNotThrow(() -> EmailValidator.getInstance().isValid(output));
  }

  @Test
  void testHostname() {
    final var output = generate.hostname();
    Truth.assertThat(output).isNotNull();
    assertDoesNotThrow(() -> DomainValidator.getInstance().isValid(output));
  }

  @Test
  void testIpv4() {
    final var output = generate.ipv4();
    Truth.assertThat(output).isNotNull();
    assertDoesNotThrow(() -> InetAddressValidator.getInstance().isValidInet4Address(output));
  }

  @Test
  void testIpv6() {
    final var output = generate.ipv6();
    Truth.assertThat(output).isNotNull();
    assertDoesNotThrow(() -> InetAddressValidator.getInstance().isValidInet6Address(output));
  }

  @Test
  void testIpAddress() {
    IntStream.rangeClosed(1, 100).forEach(round -> {
      final var output = generate.ipAddress();
      Truth.assertThat(output).isNotNull();
      assertDoesNotThrow(() -> InetAddressValidator.getInstance().isValid(output));
    });
  }

  @Test
  void testUri() {
    final var output = generate.uri();
    Truth.assertThat(output).isNotNull();
    assertDoesNotThrow(() -> DomainValidator.getInstance().isValid(output.getHost()));
  }

  @Test
  void testUuid() {
    final var output = generate.uuid();
    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.version()).isEqualTo(4);
  }

  @Test
  void testDateTime() {
    final var output = generate.dateTime();
    Truth.assertThat(output).isNotNull();
  }

  @Test
  void testDate() {
    final var output = generate.date();
    Truth.assertThat(output).isNotNull();
  }

  @Test
  void testTime() {
    final var output = generate.time();
    Truth.assertThat(output).isNotNull();
  }

  @ParameterizedTest
  @MethodSource("patterns")
  void testPattern(@Nonnull final String regex) {
    final var pattern = Pattern.compile(regex);
    final var output = generate.pattern(regex);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(pattern.matcher(output).matches()).isTrue();

  }

  @Test
  void testUnique() {
    final var regex = "[A-Z_]+";
    final var pattern = Pattern.compile(regex);
    final var output = Sets.<String>newLinkedHashSet();
    final var generators = Generate.unique(() -> generate.pattern(regex));
    final var total = 20;

    for (var i = 0; i < total; i++) {
      output.add(generators.get());
    }

    for (final var item : output) {
      Truth.assertThat(pattern.matcher(item).matches()).isTrue();
    }

    Truth.assertThat(output).hasSize(total);
  }

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testUniqueNullSupplier() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> Generate.unique(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("generator must not be null");
  }

  @Test
  void testUniqueMaxAttempts() {
    final var cause = assertThrows(
        UniqueGeneratorException.class,
        () -> {
          final var generators = Generate.unique(Suppliers.ofInstance("test"));

          // The first id should pass.
          Truth.assertThat(generators.get()).isEqualTo("test");

          // The second id should fail (the supplier we gave has a max key space size of 1
          generators.get();
        }
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("could not generate unique value, max attempts [1000] reached, key space size [1]");
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Test helpers
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  @Test
  void testGetRandomCollection() {
    final var input = ImmutableList.of(
        "First",
        "Second"
    );
    final var output = generate.getRandom(input);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output).isAnyOf("First", "Second");
  }

  @Test
  void testGetRandomArray() {
    final var input = new String[] { "First", "Second" };
    final var output = generate.getRandom(input);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output).isAnyOf("First", "Second");
  }

  @Test
  void testGetRandomKey() {
    final var input = ImmutableMap.of(
        "First", 1,
        "Second", 2
    );
    final var output = generate.getRandomKey(input);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output).isAnyOf("First", "Second");
  }

  @Test
  void testGetRandomValue() {
    final var input = ImmutableMap.of(
        "First", 1,
        "Second", 2
    );
    final var output = generate.getRandomValue(input);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output).isAnyOf(1, 2);
  }

  @SuppressWarnings({ "DataFlowIssue", "rawtypes", "unchecked" })
  @Test
  void testGetRandomConditionsNotMet() {
    assertThrows(InvalidArgumentException.class, () -> generate.getRandom((Object[]) null));
    assertThrows(InvalidArgumentException.class, () -> generate.getRandom((Collection) null));
  }

  @SuppressWarnings({ "DataFlowIssue" })
  @Test
  void testGetRandomKeyConditionsNotMet() {
    assertThrows(InvalidArgumentException.class, () -> generate.getRandomKey(null));
  }

  @SuppressWarnings({ "DataFlowIssue" })
  @Test
  void testGetRandomValueConditionsNotMet() {
    assertThrows(InvalidArgumentException.class, () -> generate.getRandomValue(null));
  }

  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // Argument sources
  // /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

  static Stream<Arguments> patterns() {
    return Stream.of(
        Arguments.of(".*"),
        Arguments.of("[0-9]{3}-[a-zA-Z]{7}"),
        Arguments.of("[0-9]{1,3}-[a-zA-Z]{7,10}"),
        Arguments.of("(ab?)+(a?b?c)+(ab?cd){1,9}")
    );
  }

}
