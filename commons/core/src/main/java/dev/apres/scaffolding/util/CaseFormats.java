package dev.apres.scaffolding.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nonnull;

import com.google.common.base.Ascii;
import com.google.common.base.Joiner;

/**
 * CaseFormats is used to convert strings into a preferred case format (e.g. camelCase, PascalCase, snake_case, kebab-case, etc.).
 *
 * <p>This implementation is different from {@link com.google.common.base.CaseFormat} in that it is not required to know the existing case format
 * prior to calling {@code to} on the source {@link  com.google.common.base.CaseFormat}. Moreover, this implementation works with mixed word
 * boundaries (i.e. a mixture of hyphens, underscores, spaces, etc. ).</p>
 *
 * <p>This is useful for use cases where we are parsing user supplied values for field names, entity names, relationship names, etc.</p>
 */
public final class CaseFormats {

  private static final Pattern BREAKPOINTS = Pattern.compile("\\.|-|_|\\s+|[a-z][A-Z]");
  private static final Pattern WHITE_SPACE = Pattern.compile("^\\s+$");

  /**
   * Hide the constructor of this utility class.
   */
  private CaseFormats() {
    throw new AssertionError();
  }

  public static String toCamelCase(@Nonnull final String value) {
    return applyCase(value, "", (s, i) -> {
      if (0 == i) {
        return Ascii.toLowerCase(s);
      }

      return capitalize(s);
    });
  }

  public static String toPascalCase(@Nonnull final String value) {
    return applyCase(value, "", (s, i) -> capitalize(s));
  }

  public static String toTitleCase(@Nonnull final String value) {
    return applyCase(value, " ", (s, i) -> capitalize(s));
  }

  public static String toSnakeCase(@Nonnull final String value) {
    return applyCase(value, "_", (s, i) -> Ascii.toLowerCase(s));
  }

  public static String toKebabCase(@Nonnull final String value) {
    return applyCase(value, "-", (s, i) -> Ascii.toLowerCase(s));
  }

  private static String applyCase(
      @Nonnull final String value,
      @Nonnull final String delimiter,
      @Nonnull final BiFunction<String, Integer, String> transform
  ) {

    Check.notNull(value, "value");

    final Matcher matcher = BREAKPOINTS.matcher(value);
    int pos = 0;

    final List<String> terms = new ArrayList<>();
    while (matcher.find()) {
      final String separator = matcher.group(0);
      switch (separator) {
        case ".":
        case "-":
        case "_":
          terms.add(value.substring(pos, matcher.start()));
          pos = matcher.start() + 1;
          break;
        default:
          if (isWhitespace(separator)) {
            terms.add(value.substring(pos, matcher.start()));
            pos = matcher.start() + separator.length();
          } else {
            terms.add(value.substring(pos, matcher.start() + 1));
            pos = matcher.start() + 1;
          }

          break;
      }
    }

    terms.add(value.substring(pos));

    for (int i = 0; i < terms.size(); i++) {
      terms.set(i, transform.apply(terms.get(i), i));
    }

    return Joiner.on(delimiter).join(terms);
  }

  private static String capitalize(@Nonnull final String s) {
    if (s.length() <= 1) {
      return Ascii.toUpperCase(s);
    }

    return Ascii.toUpperCase(s.substring(0, 1)) + Ascii.toLowerCase(s.substring(1));
  }

  private static boolean isWhitespace(@Nonnull final String value) {
    return WHITE_SPACE.matcher(value).matches();
  }

}
