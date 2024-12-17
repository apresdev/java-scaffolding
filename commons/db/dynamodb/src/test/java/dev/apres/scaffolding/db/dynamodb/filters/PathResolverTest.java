package dev.apres.scaffolding.db.dynamodb.filters;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class PathResolverTest extends BaseTest {

  @Test
  void testNull() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> PathResolver.compile(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("path must not be null");
  }

  @Test
  void testEmpty() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> PathResolver.compile("")
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("path must not be empty");
  }

  @Test
  void testNextFail() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> PathResolver.compile("*").next()
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("cannot get next resolver, does not have next");
  }

  @Test
  void testWildcard() {

    final var resolver = PathResolver.compile("*");
    final var predicate = resolver.peek();

    Truth.assertThat(resolver.hasNext()).isFalse();

    Truth.assertThat(predicate.test("0")).isTrue();
    Truth.assertThat(predicate.test("1")).isTrue();
    Truth.assertThat(predicate.test("2")).isTrue();
    Truth.assertThat(predicate.test("foo")).isTrue();

  }

  @Test
  void testConst() {

    final var resolver = PathResolver.compile("1");
    final var predicate = resolver.peek();

    Truth.assertThat(resolver.hasNext()).isFalse();

    Truth.assertThat(predicate.test("0")).isFalse();
    Truth.assertThat(predicate.test("1")).isTrue();
    Truth.assertThat(predicate.test("2")).isFalse();
    Truth.assertThat(predicate.test("foo")).isFalse();

  }

  @Test
  void testNested() {

    var resolver = PathResolver.compile("foo.1");
    var predicate = resolver.peek();
    Truth.assertThat(resolver.hasNext()).isTrue();

    Truth.assertThat(predicate.test("0")).isFalse();
    Truth.assertThat(predicate.test("1")).isFalse();
    Truth.assertThat(predicate.test("2")).isFalse();
    Truth.assertThat(predicate.test("foo")).isTrue();

    resolver = resolver.next();
    predicate = resolver.peek();
    Truth.assertThat(resolver.hasNext()).isFalse();

    Truth.assertThat(predicate.test("0")).isFalse();
    Truth.assertThat(predicate.test("1")).isTrue();
    Truth.assertThat(predicate.test("2")).isFalse();
    Truth.assertThat(predicate.test("foo")).isFalse();

  }

}
