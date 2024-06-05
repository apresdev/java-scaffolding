package dev.apres.scaffolding.db.table;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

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
    final EntityName output = EntityName.fromClass(EntityNameTest.class);

    Truth.assertThat(output.name()).isEqualTo("EntityNameTest");
  }

}
