package dev.apres.scaffolding.util;

import java.util.List;
import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableList;

/**
 * A utility class for common English string conventions.
 */
public final class English {

  /**
   * The collection of terms that dictate a pluralized word should end with "-es".
   */
  private static final List<String> ES_SUFFIXES = ImmutableList.of("s", "ss", "sh", "ch", "x", "z");

  /**
   * Hide the constructor of this utility class.
   */
  private English() {
    throw new AssertionError();
  }

  /**
   * Pluralizes a term according to normal english translations.
   *
   * @param input the term to pluralize.
   * @return the pluralized term.
   * @see <a href="https://www.grammarly.com/blog/spelling-plurals-with-s-es/">https://www.grammarly.com/blog/spelling-plurals-with-s-es/</a>
   */
  public static String pluralize(@Nonnull final String input) {
    Check.notNull(input, "input");

    for (final var suffix : ES_SUFFIXES) {
      if (input.endsWith(suffix)) {
        return input + "es";
      }
    }

    if (input.endsWith("y")) {
      return input.substring(0, input.length() - 1) + "ies";
    }

    return input + "s";
  }

  /**
   * Ensures that a given string ends with proper sentence punctuation.
   *
   * <p>Automatically appends a "." unless the sentence already ends with "!", "?", or "."</p>
   *
   * @param input the term to ensure is a sentence.
   * @return input as a sentence.
   */
  public static String asSentence(@Nonnull final String input) {
    Check.notNull(input, "input");

    final var trimmed = input.trim();
    if (trimmed.isEmpty()) {
      return "";
    }

    return switch (trimmed.charAt(trimmed.length() - 1)) {
      case '!', '?', '.' -> input;
      default -> input + ".";
    };
  }

}
