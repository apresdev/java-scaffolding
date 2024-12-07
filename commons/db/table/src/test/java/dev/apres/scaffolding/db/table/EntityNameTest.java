package dev.apres.scaffolding.db.table;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.model.annotation.TestGeneratedModelObject;
import dev.apres.scaffolding.test.BaseTest;

class EntityNameTest extends BaseTest implements TestGeneratedModelObject<EntityName> {

  @Override
  public InstanceWrapper<EntityName> instances() {
    return new InstanceWrapper<>(
        () -> _EntityName.builder().name("test one").build(),
        _EntityName.builder().name("test two").build()
    );
  }

  @Test
  void testFromClass() {
    final var output = EntityName.fromClass(EntityNameTest.class);

    Truth.assertThat(output.name()).isEqualTo("EntityNameTest");
  }

  @Test
  void testOf() {
    final var output = EntityName.of("Foo");

    Truth.assertThat(output.name()).isEqualTo("Foo");
  }

  @Test
  void testOfNull() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> EntityName.of(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("name must not be null");
  }

  @Test
  void testOfEmpty() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> EntityName.of("")
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("name must not be empty");
  }

}
