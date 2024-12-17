package dev.apres.scaffolding.db.dynamodb.filters;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.StreamSupport;
import javax.annotation.Nonnull;

import com.google.common.base.Splitter;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.util.Check;

public final class PathResolver {

  /**
   * The splitter used to break a path into its composite tokens.
   */
  private static final Splitter PATH_SPLITTER = Splitter.on('.');

  /**
   * The collection of predicates used to match each property and/or index in the path.
   */
  @Nonnull
  private final List<Predicate<String>> tokens;

  /**
   * The offset within the path that represents the current predicate.
   */
  @Nonnull
  private final int offset;

  private PathResolver(@Nonnull final List<Predicate<String>> tokens, final int offset) {
    Check.notEmpty(tokens, "tokens");

    this.tokens = tokens;
    this.offset = offset;
  }

  /**
   * Return the current predicate to match on.
   *
   * @return The current predicate to match on.
   */
  public Predicate<String> peek() {
    return this.tokens.get(this.offset);
  }

  /**
   * Returns a new path resolver the resolves the next phase of the path.
   *
   * @return A new path resolver the resolves the next phase of the path.
   */
  public PathResolver next() {
    Check.that(this.hasNext())
        .otherwise(() -> SimpleMessage.of("cannot get next resolver, does not have next"));

    return new PathResolver(this.tokens, this.offset + 1);
  }

  /**
   * Returns true if and only if there is at least one more predicate after the current predicate.
   *
   * @return true if and only if there is at least one more predicate after the current predicate.
   */
  public boolean hasNext() {
    return this.offset < this.tokens.size() - 1;
  }

  /**
   * Compiles a path string into a PathResolver.
   *
   * <p>A path string is represented as a collection of tokens in dot-notation.  Each token resolves a specific element within either an object or an
   * array.
   *
   * @param path The path to compile.
   * @return The compile path resolver.
   */
  public static PathResolver compile(@Nonnull final String path) {
    Check.notEmpty(path, "path");

    return new PathResolver(
        StreamSupport.stream(PATH_SPLITTER.split(path).spliterator(), false)
            .map(PathResolver::compileToken)
            .toList(),
        0
    );
  }

  /**
   * Compiles an individual token string.
   *
   * @param token The token to compile.
   * @return The predicate that will match references.
   */
  private static Predicate<String> compileToken(@Nonnull final String token) {
    if ("*".equals(token)) {
      return s -> true;
    }

    return token::equals;
  }

}
