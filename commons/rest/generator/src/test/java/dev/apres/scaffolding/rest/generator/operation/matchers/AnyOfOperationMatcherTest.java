package dev.apres.scaffolding.rest.generator.operation.matchers;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import io.javalin.http.HandlerType;
import io.swagger.v3.oas.models.Operation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.rest.generator.Action;
import dev.apres.scaffolding.rest.generator.operation.index.OperationIndex.PathOperation;
import dev.apres.scaffolding.test.BaseTest;

class AnyOfOperationMatcherTest extends BaseTest {

  static final PathOperationMatcher matchesAny = mock(PathOperationMatcher.class);
  static final PathOperationMatcher matchesNone = mock(PathOperationMatcher.class);

  Operation operation;
  PathOperation pathOperation;

  @BeforeAll
  static void beforeAll() {
    doReturn(true).when(matchesAny).predicate(any());
    doReturn(false).when(matchesNone).predicate(any());

    doReturn(Action.LIST).when(matchesAny).actionResolver(any());
    doReturn("Widget").when(matchesAny).entityResolver(any());
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("predicates")
  void testPredicate(
      @Nonnull final String name,
      @Nonnull final List<PathOperationMatcher> matchers,
      final boolean expected
  ) {
    final var harness = new AnyOfOperationMatcher(matchers);
    Truth.assertThat(harness.predicate(pathOperation)).isEqualTo(expected);
  }

  @Test
  void testActionResolver() {
    final var harness = new AnyOfOperationMatcher(List.of(matchesAny));
    Truth.assertThat(harness.actionResolver(pathOperation)).isEqualTo(Action.LIST);
  }

  @Test
  void testActionResolverConditionsNotMet() {
    final var harness = new AnyOfOperationMatcher(List.of(matchesNone));
    final var cause = assertThrows(IllegalStateException.class, () -> harness.actionResolver(pathOperation));
    Truth.assertThat(cause).hasMessageThat().isEqualTo("could not find suitable action resolver for operation listWidgets");
  }

  @Test
  void testEntityResolver() {
    final var harness = new AnyOfOperationMatcher(List.of(matchesAny));
    Truth.assertThat(harness.entityResolver(pathOperation)).isEqualTo("Widget");
  }

  @Test
  void testEntityResolverConditionsNotMet() {
    final var harness = new AnyOfOperationMatcher(List.of(matchesNone));
    final var cause = assertThrows(IllegalStateException.class, () -> harness.entityResolver(pathOperation));
    Truth.assertThat(cause).hasMessageThat().isEqualTo("could not find suitable entity resolver for operation listWidgets");
  }

  @BeforeEach
  void setUp() {
    operation = mock(Operation.class);
    pathOperation = mock(PathOperation.class);

    doReturn(true).when(matchesAny).predicate(any());
    doReturn(false).when(matchesNone).predicate(any());

    doReturn(Action.LIST).when(matchesAny).actionResolver(any());
    doReturn("Widget").when(matchesAny).entityResolver(any());

    doReturn("listWidgets").when(operation).getOperationId();

    pathOperation = new PathOperation(
        "/widgets",
        operation,
        HandlerType.GET
    );
  }

  static Stream<Arguments> predicates() {
    return Stream.of(
        Arguments.of("empty", List.of(), false),
        Arguments.of("matchesAny", List.of(matchesAny), true),
        Arguments.of("matchesNone", List.of(matchesNone), false)
    );
  }

}
