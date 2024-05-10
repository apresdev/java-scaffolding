package dev.apres.scaffolding.util;

import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class EnglishTest extends BaseTest implements TestUtilities {

  @ParameterizedTest
  @MethodSource("pluralize")
  void testPluralize(@Nonnull final String input, @Nonnull final String expected) {
    Truth.assertThat(English.pluralize(input)).isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource("punctuation")
  void testAsSentenceComplete(@Nonnull final String punctuation) {
    final var input = Messages.format("This is a sentence{}", punctuation);
    final var output = English.asSentence(input);
    Truth.assertThat(output).isEqualTo(input);
  }

  @Test
  void testAsSentence() {
    final var input = "This is a sentence";
    final var output = English.asSentence(input);
    final var expected = "This is a sentence.";

    Truth.assertThat(output).isEqualTo(expected);
  }

  @Test
  void testAsSentenceEmpty() {
    final var input = "       ";
    final var output = English.asSentence(input);
    final var expected = "";

    Truth.assertThat(output).isEqualTo(expected);
  }

  static Stream<Arguments> pluralize() {
    return Stream.<Arguments>builder()
        // Adding -s
        .add(Arguments.of("cat", "cats"))
        .add(Arguments.of("book", "books"))
        .add(Arguments.of("chair", "chairs"))
        .add(Arguments.of("pen", "pens"))
        .add(Arguments.of("tree", "trees"))

        // Adding -es
        .add(Arguments.of("bus", "buses"))
        .add(Arguments.of("fox", "foxes"))
        .add(Arguments.of("church", "churches"))
        .add(Arguments.of("glass", "glasses"))
        .add(Arguments.of("quiz", "quizes"))

        // Adding -ies
        .add(Arguments.of("baby", "babies"))
        .add(Arguments.of("city", "cities"))
        .add(Arguments.of("lady", "ladies"))
        .build();
  }

  static Stream<Arguments> punctuation() {
    return Stream.of("!", "?", ".")
        .map(Arguments::of);
  }

}
