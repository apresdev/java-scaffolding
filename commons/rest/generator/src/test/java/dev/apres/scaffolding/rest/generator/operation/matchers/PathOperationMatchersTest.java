package dev.apres.scaffolding.rest.generator.operation.matchers;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.Mock;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.Table;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex;
import dev.apres.scaffolding.rest.generator.schema.resolver.Resolver;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

@SuppressWarnings("unchecked")
class PathOperationMatchersTest extends BaseTest implements TestUtilities, TestTableAnnotations {

  @Mock
  OperationIndex index;
  @Mock
  Resolver resolver;

  Table table = mockTable();

  @Test
  void testEntityMatcherIncludeAll() {
    final var input = mockTable(
        mockEntityPattern(allEntities(true))
    );

    final var harness = PathOperationMatchers.entityMatcher(input);

    Truth.assertThat(harness).isNotNull();
    Truth.assertThat(harness.test("Foo")).isTrue();
    Truth.assertThat(harness.test("Bar")).isTrue();
    Truth.assertThat(harness.test("Baz")).isTrue();
  }

  @Test
  void testEntityMatcherIncludeEntities() {
    final var input = mockTable(
        mockEntityPattern(includeEntities("Foo", "Baz"))
    );

    final var harness = PathOperationMatchers.entityMatcher(input);

    Truth.assertThat(harness).isNotNull();
    Truth.assertThat(harness.test("Foo")).isTrue();
    Truth.assertThat(harness.test("Bar")).isFalse();
    Truth.assertThat(harness.test("Baz")).isTrue();
  }

  @Test
  void testEntityMatcherExcludeEntities() {
    final var input = mockTable(
        mockEntityPattern(excludeEntities("Foo", "Baz"))
    );

    final var harness = PathOperationMatchers.entityMatcher(input);

    Truth.assertThat(harness).isNotNull();
    Truth.assertThat(harness.test("Foo")).isFalse();
    Truth.assertThat(harness.test("Bar")).isTrue();
    Truth.assertThat(harness.test("Baz")).isFalse();
  }

  @Test
  void testEntityMatcherMultiple() {
    final var input = mockTable(
        mockEntityPattern(
            allEntities(true),
            excludeEntities("Bar")
        )
    );

    final var harness = PathOperationMatchers.entityMatcher(input);

    Truth.assertThat(harness).isNotNull();
    Truth.assertThat(harness.test("Foo")).isTrue();
    Truth.assertThat(harness.test("Bar")).isFalse();
    Truth.assertThat(harness.test("Baz")).isTrue();
  }

  @Test
  void testEntityMatcherNone() {
    final var input = mockTable(
        mockEntityPattern()
    );

    final var harness = PathOperationMatchers.entityMatcher(input);

    Truth.assertThat(harness).isNull();
  }

  @ParameterizedTest
  @NullSource
  void testBuilderConditionsNotMet(final OperationIndex index) {
    assertThrows(InvalidArgumentException.class, () -> PathOperationMatchers.builder(index, table, resolver));
  }

  @ParameterizedTest
  @NullSource
  void testBuilderConditionsNotMet(final Table table) {
    assertThrows(InvalidArgumentException.class, () -> PathOperationMatchers.builder(index, table, resolver));
  }

  @Nested
  class Builder {

    @Test
    void testCreate() {
      final PathOperationMatcher matcher = PathOperationMatchers.builder(index, table, resolver).create().build();
      Truth.assertThat(matcher).isInstanceOf(CreateOperationResolver.class);
    }

    @Test
    void testRetrieve() {
      final PathOperationMatcher matcher = PathOperationMatchers.builder(index, table, resolver).retrieve().build();
      Truth.assertThat(matcher).isInstanceOf(RetrieveOperationResolver.class);
    }

    @Test
    void testUpdate() {
      final PathOperationMatcher matcher = PathOperationMatchers.builder(index, table, resolver).update().build();
      Truth.assertThat(matcher).isInstanceOf(UpdateOperationResolver.class);
    }

    @Test
    void testDelete() {
      final PathOperationMatcher matcher = PathOperationMatchers.builder(index, table, resolver).delete().build();
      Truth.assertThat(matcher).isInstanceOf(DeleteOperationResolver.class);
    }

    @Test
    void testUpsert() {
      final PathOperationMatcher matcher = PathOperationMatchers.builder(index, table, resolver).upsert().build();
      Truth.assertThat(matcher).isInstanceOf(UpsertOperationResolver.class);
    }

    @Test
    void testList() {
      final PathOperationMatcher matcher = PathOperationMatchers.builder(index, table, resolver).list().build();
      Truth.assertThat(matcher).isInstanceOf(ListOperationResolver.class);
    }

    @Test
    void testEmpty() {
      final IllegalStateException cause = assertThrows(
          IllegalStateException.class,
          () -> PathOperationMatchers.builder(index, table, resolver).build()
      );

      Truth.assertThat(cause).hasMessageThat().isEqualTo("no matchers specified");
    }

    @Test
    void testMultiple() {
      final PathOperationMatcher matcher = PathOperationMatchers.builder(index, table, resolver)
          .create()
          .retrieve()
          .update()
          .delete()
          .build();

      Truth.assertThat(matcher).isInstanceOf(AnyOfOperationMatcher.class);

      final AnyOfOperationMatcher anyOfOperationMatcher = (AnyOfOperationMatcher) matcher;
      Truth.assertThat(anyOfOperationMatcher.delegates).hasSize(4);

      Truth.assertThat(anyOfOperationMatcher.delegates.get(0)).isInstanceOf(CreateOperationResolver.class);
      Truth.assertThat(anyOfOperationMatcher.delegates.get(1)).isInstanceOf(RetrieveOperationResolver.class);
      Truth.assertThat(anyOfOperationMatcher.delegates.get(2)).isInstanceOf(UpdateOperationResolver.class);
      Truth.assertThat(anyOfOperationMatcher.delegates.get(3)).isInstanceOf(DeleteOperationResolver.class);
    }

    @Test
    void testCollector() {
      final PathOperationMatcher matcher = Stream.of(
              Action.CREATE,
              Action.RETRIEVE,
              Action.UPDATE,
              Action.DELETE
          )
          .unordered()
          .parallel()
          .collect(PathOperationMatchers.toPathOperationMatcher(index, table, resolver));

      Truth.assertThat(matcher).isInstanceOf(AnyOfOperationMatcher.class);

      final AnyOfOperationMatcher anyOfOperationMatcher = (AnyOfOperationMatcher) matcher;

      Truth.assertThat(anyOfOperationMatcher.delegates).hasSize(4);

      Truth.assertThat(
              anyOfOperationMatcher.delegates.stream()
                  .anyMatch(delegate -> delegate.getClass() == CreateOperationResolver.class)
          )
          .isEqualTo(true);

      Truth.assertThat(
              anyOfOperationMatcher.delegates.stream()
                  .anyMatch(delegate -> delegate.getClass() == RetrieveOperationResolver.class)
          )
          .isEqualTo(true);

      Truth.assertThat(
              anyOfOperationMatcher.delegates.stream()
                  .anyMatch(delegate -> delegate.getClass() == UpdateOperationResolver.class)
          )
          .isEqualTo(true);

      Truth.assertThat(
              anyOfOperationMatcher.delegates.stream()
                  .anyMatch(delegate -> delegate.getClass() == DeleteOperationResolver.class)
          )
          .isEqualTo(true);
    }

    @Test
    void testQuery() {
      final UnsupportedOperationException cause = assertThrows(
          UnsupportedOperationException.class,
          () -> PathOperationMatchers.builder(index, table, resolver).action(Action.QUERY).build()
      );

      Truth.assertThat(cause).hasMessageThat().isEqualTo("unsupported action QUERY");
    }

    @ParameterizedTest
    @NullSource
    void testActionConditionsNotMet(final Action action) {
      assertThrows(InvalidArgumentException.class, () -> PathOperationMatchers.builder(index, table, resolver).action(action));
    }

    @ParameterizedTest
    @MethodSource("provideTestAction")
    void testAction(final Action action, final Class<?> expectedClass) {
      final PathOperationMatcher matcher = PathOperationMatchers.builder(index, table, resolver).action(action).build();
      Truth.assertThat(matcher).isInstanceOf(expectedClass);
    }

    private static Stream<Arguments> provideTestAction() {
      return Stream.of(
          Arguments.of(Action.CREATE, CreateOperationResolver.class),
          Arguments.of(Action.RETRIEVE, RetrieveOperationResolver.class),
          Arguments.of(Action.UPDATE, UpdateOperationResolver.class),
          Arguments.of(Action.DELETE, DeleteOperationResolver.class),
          Arguments.of(Action.UPSERT, UpsertOperationResolver.class),
          Arguments.of(Action.LIST, ListOperationResolver.class)
      );
    }

  }

}
