package dev.apres.scaffolding.util;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.function.Function;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class CaseFormatsTest extends BaseTest implements TestUtilities {

  private static Stream<Arguments> toCamelCaseArguments() {
    return Stream.of(
        Arguments.of("", ""),
        Arguments.of("a.b", "aB"),
        Arguments.of("one", "one"),
        Arguments.of("one-two", "oneTwo"),
        Arguments.of("one.two.three", "oneTwoThree"),
        Arguments.of("one two  three \t four", "oneTwoThreeFour"),
        Arguments.of("oneTwoThreeFourFive", "oneTwoThreeFourFive"),
        Arguments.of("this.is-a_mixed UseCase", "thisIsAMixedUseCase")
    );
  }

  private static Stream<Arguments> toPascalCaseArguments() {
    return Stream.of(
        Arguments.of("", ""),
        Arguments.of("a.b", "AB"),
        Arguments.of("one", "One"),
        Arguments.of("one-two", "OneTwo"),
        Arguments.of("one.two.three", "OneTwoThree"),
        Arguments.of("one two  three \t four", "OneTwoThreeFour"),
        Arguments.of("oneTwoThreeFourFive", "OneTwoThreeFourFive"),
        Arguments.of("this.is-a_mixed UseCase", "ThisIsAMixedUseCase")
    );
  }

  private static Stream<Arguments> testToSnakeCaseArguments() {
    return Stream.of(
        Arguments.of("", ""),
        Arguments.of("a.b", "a_b"),
        Arguments.of("one", "one"),
        Arguments.of("one-two", "one_two"),
        Arguments.of("one.two.three", "one_two_three"),
        Arguments.of("one two  three \t four", "one_two_three_four"),
        Arguments.of("oneTwoThreeFourFive", "one_two_three_four_five"),
        Arguments.of("this.is-a_mixed UseCase", "this_is_a_mixed_use_case")
    );
  }

  private static Stream<Arguments> testToKebabCaseArguments() {
    return Stream.of(
        Arguments.of("", ""),
        Arguments.of("a.b", "a-b"),
        Arguments.of("one", "one"),
        Arguments.of("one-two", "one-two"),
        Arguments.of("one.two.three", "one-two-three"),
        Arguments.of("one two  three \t four", "one-two-three-four"),
        Arguments.of("oneTwoThreeFourFive", "one-two-three-four-five"),
        Arguments.of("this.is-a_mixed UseCase", "this-is-a-mixed-use-case")
    );
  }

  private static Stream<Arguments> testToTitleCaseArguments() {
    return Stream.of(
        Arguments.of("", ""),
        Arguments.of("a.b", "A B"),
        Arguments.of("one", "One"),
        Arguments.of("one-two", "One Two"),
        Arguments.of("one.two.three", "One Two Three"),
        Arguments.of("one two  three \t four", "One Two Three Four"),
        Arguments.of("oneTwoThreeFourFive", "One Two Three Four Five"),
        Arguments.of("this.is-a_mixed UseCase", "This Is A Mixed Use Case")
    );
  }

  private static Stream<Function<String, String>> testConditionsNotMetNullInputArguments() {
    return Stream.of(
        CaseFormats::toCamelCase,
        CaseFormats::toPascalCase,
        CaseFormats::toSnakeCase,
        CaseFormats::toKebabCase,
        CaseFormats::toTitleCase
    );
  }

  @ParameterizedTest
  @MethodSource("toCamelCaseArguments")
  void testToCamelCase(final String input, final String expected) {
    Truth.assertThat(CaseFormats.toCamelCase(input)).isEqualTo(expected);

  }

  @ParameterizedTest
  @MethodSource("toPascalCaseArguments")
  void testToPascalCase(final String input, final String expected) {
    Truth.assertThat(CaseFormats.toPascalCase(input)).isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource("testToSnakeCaseArguments")
  void testToSnakeCase(final String input, final String expected) {
    Truth.assertThat(CaseFormats.toSnakeCase(input)).isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource("testToKebabCaseArguments")
  void testToKebabCase(final String input, final String expected) {
    Truth.assertThat(CaseFormats.toKebabCase(input)).isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource("testToTitleCaseArguments")
  void testToTitleCase(final String input, final String expected) {
    Truth.assertThat(CaseFormats.toTitleCase(input)).isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource("testConditionsNotMetNullInputArguments")
  void testConditionsNotMetNullInput(final Function<String, String> fn) {
    final var ex = assertThrows(
        InvalidArgumentException.class,
        () -> fn.apply(null)
    );

    Truth.assertThat(ex).hasMessageThat().isEqualTo("value must not be null");

  }

}
