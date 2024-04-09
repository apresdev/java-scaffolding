package dev.apres.scaffolding.registry;

import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class ConcurrentClassRegistryTest extends BaseTest {

  private enum MyEnum {
    A, B
  }

  private ConcurrentClassRegistry<String> registry;

  @BeforeEach
  void beforeEach() throws Exception {
    registry = new ConcurrentClassRegistry<>("test");
    registry.registerAll(Map.of(
        Number.class, "number",
        CharSequence.class, "chars",
        MyEnum.class, "enum"
    ));
  }

  @Test
  void testFindExactMatch() throws Exception {
    Truth.assertThat(registry.find(Number.class)).isEqualTo("number");
    Truth.assertThat(registry.find(CharSequence.class)).isEqualTo("chars");
    Truth.assertThat(registry.find(MyEnum.class)).isEqualTo("enum");
  }

  @Test
  void testFindSubClass() throws Exception {
    Truth.assertThat(registry.find(Integer.class)).isEqualTo("number");
    Truth.assertThat(registry.find(Double.class)).isEqualTo("number");
    Truth.assertThat(registry.find(Long.class)).isEqualTo("number");

    Truth.assertThat(registry.find(String.class)).isEqualTo("chars");
  }

  @Test
  void testFindObject() throws Exception {
    Truth.assertThat(registry.find(1)).isEqualTo("number");
    Truth.assertThat(registry.find(1.0)).isEqualTo("number");
    Truth.assertThat(registry.find(1L)).isEqualTo("number");

    Truth.assertThat(registry.find("s")).isEqualTo("chars");
  }

  @Test
  void testFindEnumValue() throws Exception {
    Truth.assertThat(registry.find(MyEnum.A)).isEqualTo("enum");
    Truth.assertThat(registry.find(MyEnum.B)).isEqualTo("enum");
  }

  @Test
  void testFindMissing() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> registry.find(Object.class));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Value for key 'class java.lang.Object' is not registered in 'test'");
  }

  @Test
  void testFindMissingWithDefaultValue() throws Exception {
    registry = new ConcurrentClassRegistry<>("test", "default");
    Truth.assertThat(registry.find(Object.class)).isEqualTo("default");
  }

  @Test
  void testClassHierarchy() throws Exception {
    registry = new ConcurrentClassRegistry<>("hierarchy");
    registry.register(InfA.class, "a");
    registry.register(InfB.class, "b");
    registry.register(InfC.class, "c");

    Truth.assertThat(registry.find(MyObjA.class)).isEqualTo("a");
    Truth.assertThat(registry.find(MyObjB.class)).isEqualTo("b");
    Truth.assertThat(registry.find(MyObjC.class)).isEqualTo("c");
  }

  @Test
  void testRegisterAlreadyRegisteredValue() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> registry.register(Number.class, "num"));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Registry 'test' already has a registered value for class java.lang.Number: number");
  }

  private interface InfA {}

  private interface InfB extends InfA {}

  private interface InfC extends InfB {}

  private static class MyObjA implements InfA {}

  private static class MyObjB implements InfB {}

  private static class MyObjC implements InfC {}

}
