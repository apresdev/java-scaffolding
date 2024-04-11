package dev.apres.scaffolding.config;

import java.util.List;
import java.util.Map;

import com.google.common.collect.Lists;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.config.common._SystemConfig;
import dev.apres.scaffolding.test.BaseTest;

class EmptyAppConfigTest extends BaseTest implements TestConfig<EmptyAppConfig> {

  @Override
  public InstanceWrapper<EmptyAppConfig> instances() {
    return new InstanceWrapper<>(
        () -> _EmptyAppConfig.builder()
            .process("test1")
            .putVariable("var1", "v1")
            .putVariable("var2", "v2")
            .server("localhost")
            .system(_SystemConfig.builder()
                        .putUser("s1", "p1")
                        .putUser("s2", "p2")
                        .build())
            .build(),
        _EmptyAppConfig.builder()
            .process("test2")
            .server("localhost")
            .build()
    );
  }

  @Override
  public String serialized() {
    return """
           ---
           process: test1
           server: localhost
           vars:
             var1: v1
             var2: v2
           system:
             s1: p1
             s2: p2
           """;
  }

  @Test
  void testEnv() throws Exception {
    Truth.assertThat(instances().instance1().env().variables()).containsExactlyEntriesIn(System.getenv());
  }

  @Test
  void testDefaultSystem() throws Exception {
    Truth.assertThat(instances().otherInstance().system().properties().entrySet()).containsAtLeastElementsIn(System.getProperties().entrySet());
  }

  @Test
  void testSystemWithUserProperties() throws Exception {
    Map<String, Object> entries = instances().instance1().system().properties();
    Truth.assertThat(entries).containsAtLeastEntriesIn(System.getProperties());
    Truth.assertThat(entries).containsAtLeast("s1", "p1", "s2", "p2");
  }

  @SuppressWarnings("deprecation")
  @Test
  void testPublisher() throws Exception {
    EmptyAppConfig config = instances().instance1();
    List<String> modified = Lists.newArrayList();
    config.register(event -> event.properties().forEach(modified::add));
    EmptyAppConfig newConfig = (EmptyAppConfig) config.with("vars.var1", "v2");
    config.publisher().get().update(newConfig, (old, update) -> new ConfigChangedEvent(update, List.of("vars", "vars.var1")));
    Truth.assertThat(modified).containsExactly("vars", "vars.var1");
  }

}
