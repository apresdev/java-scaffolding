package dev.apres.scaffolding.resolver;

import java.util.List;
import java.util.function.UnaryOperator;
import javax.annotation.Nonnull;

import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.re2j.Matcher;
import com.google.re2j.Pattern;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

/**
 * {@link Resolver} based on pattern matching to find references to resolve, with an optional default value.
 *
 * <p>Resolution is recursive, until the resolved string is no longer modified, allowing for references to refer to each other.
 */
public class PatternReplacementResolver implements Resolver {

  private static final int DEFAULT_KEY_GROUP = 1;
  private static final int DEFAULT_DEFAULT_GROUP = 2;
  private static final Joiner JOINER = Joiner.on(" -> ");
  private static final int MAX_DEPTH = 10;

  public static final Pattern VARIABLE_PATTERN = buildPattern('$', '{', '}', ':');

  private final Pattern pattern;
  private final int keyGroup;
  private final int defaultGroup;
  private final UnaryOperator<String> replacements;

  /**
   * Creates a new pattern matching resolver, using the provided pattern to identify references, and using the given replacements map to look for
   * resolved values.
   *
   * <p>The pattern should capture 2 groups: the name of the reference (first group) and a default value (second group).
   *
   * @param pattern the pattern to use to find references
   * @param replacements the replacement values to use
   */
  public PatternReplacementResolver(@Nonnull Pattern pattern, @Nonnull UnaryOperator<String> replacements) {
    this(pattern, DEFAULT_KEY_GROUP, DEFAULT_DEFAULT_GROUP, replacements);
  }

  /**
   * Creates a new pattern matching resolver, using the provided pattern to identify references, and using the given replacements map to look for
   * resolved values.
   *
   * @param pattern the pattern to use to find references
   * @param keyGroup the index of the capture group that provides the name of the reference key to look up in the replacements map
   * @param defaultGroup the index of the capture group with the default value to use if a value for the reference can't be found, or {@code -1}
   *     if there is no default value
   * @param replacements the replacement values to use
   */
  public PatternReplacementResolver(@Nonnull Pattern pattern, int keyGroup, int defaultGroup, @Nonnull UnaryOperator<String> replacements) {
    super();
    this.pattern = pattern;
    this.keyGroup = keyGroup;
    this.defaultGroup = defaultGroup;
    this.replacements = replacements;
  }

  /**
   * Creates a new pattern matching resolver, building a pattern from the provided characters, and using the given replacements map to look for
   * resolved values.
   *
   * <p>The pattern is created as {@code <prefix><open><key><separator><default value><close>}, where
   * <ul>
   *   <li>{@code key} is the name of the key to look up, which can be alphanumeric, with {@code -}, {@code _} and {@code .} special characters
   *   allowed.</li>
   *   <li>{@code default value} is the default value to use if the reference can't be found, which can contain any character</li>
   * </ul>
   */
  public PatternReplacementResolver(char prefix, char open, char close, char separator, @Nonnull UnaryOperator<String> replacements) {
    this(buildPattern(prefix, open, close, separator), DEFAULT_KEY_GROUP, DEFAULT_DEFAULT_GROUP, replacements);
  }

  /**
   * Creates a new pattern matching resolver, building a pattern from the provided characters, and using the given replacements map to look for
   * resolved values.
   *
   * <p>The pattern is created as {@code <open><key><separator><default value><close>}, where
   * <ul>
   *   <li>{@code key} is the name of the key to look up, which can be alphanumeric, with {@code -}, {@code _} and {@code .} special characters
   *   allowed.</li>
   *   <li>{@code default value} is the default value to use if the reference can't be found, which can contain any character</li>
   * </ul>
   */
  public PatternReplacementResolver(char open, char close, char separator, @Nonnull UnaryOperator<String> replacements) {
    this(buildPattern(open, close, separator), DEFAULT_KEY_GROUP, DEFAULT_DEFAULT_GROUP, replacements);
  }

  @Nonnull
  @Override
  public String resolve(@Nonnull String value, @Nonnull MissingReference missingReference) {
    String previousValue;
    String resolved = value;
    int rounds = 0;
    do {
      String finalString = resolved;
      int finalRounds = rounds;
      Check.that(rounds < MAX_DEPTH)
          .otherwise(() -> SimpleMessage.of("Preventing too deeply nested reference resolution, resolved {} to {} after {} rounds, giving up",
                                            value, finalString, finalRounds
          ));
      previousValue = resolved;
      resolved = resolve(resolved, missingReference, Lists.newArrayList());
      rounds++;
    } while (!previousValue.equals(resolved));
    return resolved;
  }

  private String resolve(String value, MissingReference missingReference, Iterable<String> references) {
    Matcher matcher = pattern.matcher(value);
    StringBuilder resolved = new StringBuilder(value.length());
    while (matcher.find()) {
      List<String> keyReferences = Lists.newArrayList(references);
      String key = matcher.group(keyGroup);
      Check.that(!keyReferences.contains(key))
          .otherwise(() -> SimpleMessage.of("Loop in reference resolution: {} -> {}", JOINER.join(keyReferences), key));
      Check.that(keyReferences.size() < MAX_DEPTH)
          .otherwise(() -> SimpleMessage.of("Preventing too deeply nested reference resolution of {} -> {}", JOINER.join(keyReferences), key));
      keyReferences.add(key);
      String replacement = replacements.apply(key);
      if (replacement == null) {
        if (defaultGroup != -1) {
          replacement = matcher.group(defaultGroup);
        }
        if (replacement == null) {
          replacement = missingReference.missing(matcher.group(0), key);
          matcher.appendReplacement(resolved, escape(replacement));
          continue;
        } else {
          replacement = matcher.group(defaultGroup);
        }
      }
      replacement = resolve(replacement, missingReference, keyReferences);
      matcher.appendReplacement(resolved, escape(replacement));
    }
    matcher.appendTail(resolved);
    return resolved.toString();
  }

  public static Pattern buildPattern(char open, char close, char separator) {
    return buildPattern("", open, close, separator);
  }

  public static Pattern buildPattern(char prefix, char open, char close, char separator) {
    return buildPattern("[" + prefix + "]", open, close, separator);
  }

  // builds a regular expression pattern to find references to resolve identified with an opening and closing characters, like '{' and '}', an
  // optional prefix, like '$', and a separator to specify an optional default value like ':', building a pattern that will match:
  // '${reference:defaultValue}'
  private static Pattern buildPattern(String prefix, char open, char close, char separator) {
    return Pattern.compile(new StringBuilder()
                               // prefix and open character
                               .append(prefix).append('[').append(open).append(']')
                               // capture group for the name of the reference to resolve
                               .append('(').append("[a-zA-Z0-9_.-]+").append(')')
                               // wrapping non-capturing group for the optional default value
                               // with nested capture group for the default value, if provided
                               .append("(?:").append(separator).append("(.*))?")
                               // close character
                               .append('[').append(close).append(']')
                               .toString());
  }

  // matcher.appendReplacement looks for $ signs to reference a captured group, make sure to escape those
  private static String escape(String value) {
    return value.replace("\\", "\\\\")
        .replace("$", "\\$");
  }

}
