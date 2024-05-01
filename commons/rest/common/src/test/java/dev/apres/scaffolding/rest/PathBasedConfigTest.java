package dev.apres.scaffolding.rest;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.config.TestConfig;
import dev.apres.scaffolding.config.common.ToggleConfig.State;
import dev.apres.scaffolding.test.BaseTest;

class PathBasedConfigTest extends BaseTest implements TestConfig<PathBasedConfig> {

  @Override
  public InstanceWrapper<PathBasedConfig> instances() {
    return new InstanceWrapper<>(
        () -> _PathBasedConfig.builder().path("/.*").state(State.ON).build(),
        _PathBasedConfig.builder().path("/test").state(State.OFF).build()
    );
  }

  @Override
  public String serialized() {
    return """
           ---
           path: /.*
           state: on
           """;
  }

  @Test
  void testAppliesAllPath() throws Exception {
    PathBasedConfig config = instances().instance1();
    Truth.assertThat(config.applies("/test")).isTrue();
    Truth.assertThat(config.applies("/other")).isTrue();
    Truth.assertThat(config.applies("not a path")).isFalse();
  }

  @Test
  void testAppliesTestPath() throws Exception {
    PathBasedConfig config = instances().otherInstance();
    Truth.assertThat(config.applies("/test")).isTrue();
    Truth.assertThat(config.applies("/other")).isFalse();
  }

}
