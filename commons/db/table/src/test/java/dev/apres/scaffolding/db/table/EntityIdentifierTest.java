package dev.apres.scaffolding.db.table;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.google.common.collect.Streams;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.test.BaseTest;

class EntityIdentifierTest extends BaseTest implements TestGeneratedModelObject<EntityIdentifier> {

  @Override
  public InstanceWrapper<EntityIdentifier> instances() {
    return new InstanceWrapper<>(
        () -> _EntityIdentifier.builder()
            .entity(_EntityName.builder().name("Tenant").build())
            .identifier("ABC")
            .build(),
        _EntityIdentifier.builder()
            .entity(_EntityName.builder().name("Contact").build())
            .identifier("123")
            .build()
    );
  }

  @Test
  void testPrefix() {
    Truth.assertThat(
            EntityIdentifier.prefix(
                _EntityName.builder().name("User").build()
            )
        )
        .isEqualTo("User:");
  }

  @Test
  void testParse() {
    final var entityIdentifier = EntityIdentifier.parse("User:123");

    Truth.assertThat(entityIdentifier.entity().name()).isEqualTo("User");
    Truth.assertThat(entityIdentifier.identifier()).isEqualTo("123");
    Truth.assertThat(entityIdentifier.toString()).isEqualTo("User:123");
  }

  @Test
  void testOfClass() {
    final var entityIdentifier = EntityIdentifier.of(EntityIdentifierTest.class, "123");

    Truth.assertThat(entityIdentifier.entity().name()).isEqualTo("EntityIdentifierTest");
    Truth.assertThat(entityIdentifier.identifier()).isEqualTo("123");
    Truth.assertThat(entityIdentifier.toString()).isEqualTo("EntityIdentifierTest:123");
  }

  @Test
  void testOfString() {
    final var entityIdentifier = EntityIdentifier.of("Tenant", "xyz");

    Truth.assertThat(entityIdentifier.entity().name()).isEqualTo("Tenant");
    Truth.assertThat(entityIdentifier.identifier()).isEqualTo("xyz");
    Truth.assertThat(entityIdentifier.toString()).isEqualTo("Tenant:xyz");
  }

  @Test
  void testOfIdentifiable() {
    final TestIdentifiable identifiable = _TestIdentifiable.builder().id(456).build();
    final var entityIdentifier = EntityIdentifier.of(TestIdentifiable.class, identifiable);

    Truth.assertThat(entityIdentifier.entity().name()).isEqualTo("TestIdentifiable");
    Truth.assertThat(entityIdentifier.identifier()).isEqualTo("456");
    Truth.assertThat(entityIdentifier.toString()).isEqualTo("TestIdentifiable:456");
  }

  @Test
  void testFailureModeNoSeparator() {
    final var exception = assertThrows(
        IllegalArgumentException.class,
        () -> EntityIdentifier.parse("User")
    );

    Truth.assertThat(exception)
        .hasMessageThat()
        .isEqualTo("entity identifier had incorrect part count, expected 2, actual 1");
  }

  @Test
  void testFailureModeTooManySeparators() {
    final var exception = assertThrows(
        IllegalArgumentException.class,
        () -> EntityIdentifier.parse("User:123:456")
    );

    Truth.assertThat(exception)
        .hasMessageThat()
        .isEqualTo("entity identifier had incorrect part count, expected 2, actual 3");
  }

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testFailureModeNullValue() {
    final var exception = assertThrows(
        InvalidArgumentException.class,
        () -> EntityIdentifier.parse(null)
    );

    Truth.assertThat(exception)
        .hasMessageThat()
        .isEqualTo("value must not be null");
  }

  @ParameterizedTest(name = "test character {0}")
  @MethodSource("invalidInputs")
  void testFailureModesParseInvalidCharacters(final String input) {

    // Test invalid entity names
    var exception = assertThrows(
        InvalidArgumentException.class,
        () -> EntityIdentifier.parse(input + "entity" + EntityIdentifier.ID_SEPARATOR + "valid")
    );

    Truth.assertThat(exception)
        .hasMessageThat()
        .startsWith(
            Messages.format(
                "entity [{}] must match pattern",
                input + "entity"
            )
        );

    exception = assertThrows(
        InvalidArgumentException.class,
        () -> _EntityIdentifier.builder()
            .entity(_EntityName.builder().name(input + "entity").build())
            .identifier("valid")
            .build()
    );

    Truth.assertThat(exception)
        .hasMessageThat()
        .startsWith(
            Messages.format(
                "entity [{}] must match pattern",
                input + "entity"
            )
        );

    // Test invalid identifiers
    exception = assertThrows(
        InvalidArgumentException.class,
        () -> EntityIdentifier.parse("entity" + EntityIdentifier.ID_SEPARATOR + input + "valid")
    );

    Truth.assertThat(exception)
        .hasMessageThat()
        .startsWith(
            Messages.format(
                "identifier [{}] must match pattern",
                input + "valid"
            )
        );

    exception = assertThrows(
        InvalidArgumentException.class,
        () -> _EntityIdentifier.builder()
            .entity(_EntityName.builder().name("entity").build())
            .identifier(input + "valid")
            .build()
    );

    Truth.assertThat(exception)
        .hasMessageThat()
        .startsWith(
            Messages.format(
                "identifier [{}] must match pattern",
                input + "valid"
            )
        );
  }

  private static Stream<String> invalidInputs() {
    return Streams.concat(
        // Known bad characters
        Stream.of(
            EntityIdentifier.FORWARD_SLASH,
            EntityIdentifier.BACKSLASH,
            EntityIdentifier.NUMBER_SIGN,
            EntityIdentifier.QUESTION_MARK,
            TableKey.KEY_SEPARATOR
        ),
        // Known bad control codes
        IntStream
            .rangeClosed(0x00, 0x1F)
            .mapToObj((code) -> String.valueOf((char) code)),
        IntStream
            .rangeClosed(0x7f, 0x9F)
            .mapToObj((code) -> String.valueOf((char) code))
    );
  }

  @Nested
  class Builder {

    @Test
    void testBuild() {

      final EntityName expectedEntity = _EntityName.builder().name("Contact").build();
      final var expectedIdentifier = "123";
      final var expectedString = "Contact:123";

      final EntityIdentifier output = _EntityIdentifier.builder()
          .entity(expectedEntity)
          .identifier(expectedIdentifier)
          .build();

      Truth.assertThat(output).isNotNull();
      Truth.assertThat(output.entity()).isEqualTo(expectedEntity);
      Truth.assertThat(output.identifier()).isEqualTo(expectedIdentifier);
      Truth.assertThat(output.toString()).isEqualTo(expectedString);
    }

    @Test
    void testFailureModeBuildNoValues() {
      final var exception = assertThrows(
          IllegalStateException.class,
          () -> _EntityIdentifier.builder().build()
      );

      Truth.assertThat(exception).hasMessageThat().isEqualTo(
          "Cannot build EntityIdentifier, some of required attributes are not set [entity, identifier]");
    }

    @Test
    void testFailureModeBuildNoEntity() {
      final var exception = assertThrows(
          IllegalStateException.class,
          () -> _EntityIdentifier.builder()
              .identifier("123")
              .build()
      );

      Truth.assertThat(exception).hasMessageThat().isEqualTo(
          "Cannot build EntityIdentifier, some of required attributes are not set [entity]");
    }

    @Test
    void testFailureModeBuildNoIdentifier() {
      final var exception = assertThrows(
          IllegalStateException.class,
          () -> _EntityIdentifier.builder()
              .entity(_EntityName.builder().name("User").build())
              .build()
      );

      Truth.assertThat(exception).hasMessageThat().isEqualTo(
          "Cannot build EntityIdentifier, some of required attributes are not set [identifier]");
    }

  }

}
