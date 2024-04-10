package dev.apres.scaffolding.resolver;

import java.util.function.Function;
import javax.annotation.Nonnull;

import com.google.re2j.Matcher;
import com.google.re2j.Pattern;

/**
 * {@link Resolver} delegating the replacement to a provided function given the {@link Matcher}.
 */
public class RegexResolver implements Resolver {

  private final Pattern pattern;
  private final Function<? super Matcher, String> replacement;

  /**
   * Creates a new resolver using the given regular expression to find values to replace.
   *
   * @param pattern the regular expression
   * @param replacement the function to apply to the matcher for each match found
   */
  public RegexResolver(@Nonnull Pattern pattern, @Nonnull Function<? super Matcher, String> replacement) {
    super();
    this.pattern = pattern;
    this.replacement = replacement;
  }

  @Nonnull
  @Override
  public String resolve(@Nonnull String value, @Nonnull MissingReference missingReference) {
    StringBuilder resolved = new StringBuilder();
    Matcher matcher = pattern.matcher(value);
    while (matcher.find()) {
      matcher.appendReplacement(resolved, replacement.apply(matcher));
    }
    matcher.appendTail(resolved);
    return resolved.toString();
  }

  @Nonnull
  @Override
  public String resolve(@Nonnull String value) {
    return resolve(value, FAIL);
  }

}
