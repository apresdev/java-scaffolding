package dev.apres.scaffolding.type;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestModelObject;

class EnumTypeTest extends BaseTest implements TestModelObject<EnumType<?>> {

  enum Enum1 {
    A
  }

  enum Enum2 {
    A
  }

  @Override
  public InstanceWrapper<EnumType<?>> instances() {
    return new InstanceWrapper<>(
        () -> new EnumType<>(Enum1.class),
        new EnumType<>(Enum2.class)
    );
  }

  @Test
  void testName() throws Exception {
    Truth.assertThat(instances().instance1().name()).isEqualTo("dev.apres.scaffolding.type.EnumTypeTest$Enum1");
  }

  @Test
  void testCastString() throws Exception {
    Truth.assertThat((Enum1) new EnumType<>(Enum1.class).cast("A")).isEqualTo(Enum1.A);
  }

  @Test
  void testCastStringDifferentCase() throws Exception {
    Truth.assertThat((Enum1) new EnumType<>(Enum1.class).cast("a")).isEqualTo(Enum1.A);
  }

  @Test
  void testCastInvalidValue() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> new EnumType<>(Enum1.class).cast("B"));
  }

  @Test
  void testCastNotCompatible() throws Exception {
    Assertions.assertThrows(TypeException.class, () -> new EnumType<>(Enum1.class).cast(new Object()));
  }

}
