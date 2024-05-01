package dev.apres.scaffolding.registry;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class AtomicReferenceSingletonRegistryTest extends BaseTest {

  private AtomicReferenceSingletonRegistry<String> registry;

  @BeforeEach
  void beforeEach() throws Exception {
    registry = new AtomicReferenceSingletonRegistry<>("test");
  }

  @Test
  void testGetNotRegistered() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> registry.get());
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Singleton value for 'test' is not set");
  }

  @Test
  void testGetOrDefaultNotRegistered() throws Exception {
    Truth.assertThat(registry.getOrDefault(() -> "default")).isEqualTo("default");
    Assertions.assertThrows(InvalidArgumentException.class, () -> registry.get());
  }

  @Test
  void testRegisterAndGet() throws Exception {
    registry.register("singleton");
    Truth.assertThat(registry.get()).isEqualTo("singleton");
  }

  @Test
  void testRegisterAndGetOrDefault() throws Exception {
    registry.register("singleton");
    Truth.assertThat(registry.getOrDefault(() -> "default")).isEqualTo("singleton");
  }

  @Test
  void testRegisterAlreadyRegistered() throws Exception {
    registry.register("singleton1");
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> registry.register("singleton2"));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Singleton value for 'test' is already set to singleton1, can't update it to singleton2");
  }

}
