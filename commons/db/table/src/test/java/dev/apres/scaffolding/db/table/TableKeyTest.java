package dev.apres.scaffolding.db.table;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.test.BaseTest;

class TableKeyTest extends BaseTest implements TestGeneratedModelObject<TableKey> {

  @Override
  public InstanceWrapper<TableKey> instances() {
    return new InstanceWrapper<>(
        () -> _TableKey.builder().addEntities(
            _EntityIdentifier.builder()
                .entity(_EntityName.builder().name("Tenant").build())
                .identifier("ABC")
                .build(),
            _EntityIdentifier.builder()
                .entity(_EntityName.builder().name("Contact").build())
                .identifier("XYZ")
                .build()
        ).build(),
        _TableKey.builder().addEntities(
            _EntityIdentifier.builder()
                .entity(_EntityName.builder().name("Tenant").build())
                .identifier("DEF")
                .build(),
            _EntityIdentifier.builder()
                .entity(_EntityName.builder().name("Contact").build())
                .identifier("456")
                .build()
        ).build()
    );
  }

  @Test
  void testParseOneKey() {
    final String input = "Contact:123";
    final TableKey output = TableKey.parse(input);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.toString()).isEqualTo(input);

    Truth.assertThat(output.entities())
        .containsExactly(
            EntityIdentifier.parse("Contact:123")
        )
        .inOrder();
  }

  @Test
  void testParseTwoKeys() {
    final String input = "Account:xyz|Contact:123";
    final TableKey output = TableKey.parse(input);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output.toString()).isEqualTo(input);

    Truth.assertThat(output.entities())
        .containsExactly(
            EntityIdentifier.parse("Account:xyz"),
            EntityIdentifier.parse("Contact:123")
        )
        .inOrder();
  }

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testFailureModeParseNull() {
    InvalidArgumentException exception = assertThrows(
        InvalidArgumentException.class,
        () -> TableKey.parse(null)
    );

    Truth.assertThat(exception).hasMessageThat().isEqualTo("value must not be null");
  }

  @Test
  void testFailureModeParseEmptyString() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> TableKey.parse("")
    );

    Truth.assertThat(exception).hasMessageThat().isEqualTo("entity identifier had incorrect part count, expected 2, actual 1");
  }

  @Test
  void testFailureModeParseEmptyStringMidCollection() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> TableKey.parse("Tenant:ABC||Contact:XYZ")
    );

    Truth.assertThat(exception).hasMessageThat().isEqualTo("entity identifier had incorrect part count, expected 2, actual 1");
  }

  @Nested
  class Builder {

    @Test
    void testFailureModeNoEntities() {
      InvalidArgumentException exception = assertThrows(
          InvalidArgumentException.class,
          () -> _TableKey.builder().build()
      );

      Truth.assertThat(exception).hasMessageThat().isEqualTo("entities must not be empty");
    }

  }

}
