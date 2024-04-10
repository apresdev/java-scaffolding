package dev.apres.scaffolding.registry;

import java.util.AbstractMap.SimpleEntry;
import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class ConcurrentRegistryTest extends BaseTest {

  private ConcurrentRegistry<String, Integer> registry;

  @BeforeEach
  void beforeEach() throws Exception {
    registry = new ConcurrentRegistry<>("test");
    registry.registerAll(Map.of("a", 1, "b", 2, "c", 3));
  }

  @Test
  void testGet() throws Exception {
    Truth.assertThat(registry.get("a")).isEqualTo(1);
    Truth.assertThat(registry.get("b")).isEqualTo(2);
    Truth.assertThat(registry.get("c")).isEqualTo(3);
  }

  @Test
  void testGetOrDefaultRegistered() throws Exception {
    Truth.assertThat(registry.getOrDefault("a", 10)).isEqualTo(1);
  }

  @Test
  void testGetOrDefaultNotRegistered() throws Exception {
    Truth.assertThat(registry.getOrDefault("d", 10)).isEqualTo(10);
    Assertions.assertThrows(InvalidArgumentException.class, () -> registry.get("d"));
  }

  @Test
  void testGetOrCreateRegistered() throws Exception {
    Truth.assertThat(registry.getOrCreate("a", () -> 10)).isEqualTo(1);
  }

  @Test
  void testGetOrCreateNotRegistered() throws Exception {
    Truth.assertThat(registry.getOrCreate("d", () -> 10)).isEqualTo(10);
    Truth.assertThat(registry.get("d")).isEqualTo(10);
  }

  @Test
  void testGetMissing() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> registry.get("d"));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Value for key 'd' is not registered in 'test'");
  }

  @Test
  void testRegisterAlreadyRegisteredValue() throws Exception {
    InvalidArgumentException ex = Assertions.assertThrows(InvalidArgumentException.class, () -> registry.register("a", 10));
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Registry 'test' already has a registered value for a: 1");
  }

  @Test
  void testEntries() throws Exception {
    Truth.assertThat(registry.entries())
        .containsExactly(
            new SimpleEntry<>("a", 1),
            new SimpleEntry<>("b", 2),
            new SimpleEntry<>("c", 3)
        );
  }

}
