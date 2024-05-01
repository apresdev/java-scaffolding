package dev.apres.scaffolding.config.common;

import java.util.stream.Stream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.config.TestConfig;
import dev.apres.scaffolding.config.common.ToggleConfig.State;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.SerdeException;
import dev.apres.scaffolding.test.BaseTest;

class ToggleConfigTest extends BaseTest implements TestConfig<ToggleConfig> {

  @Override
  public InstanceWrapper<ToggleConfig> instances() {
    return new InstanceWrapper<>(
        () -> _ToggleConfig.builder().state(State.ON).build(),
        _ToggleConfig.builder().state(State.OFF).build()
    );
  }

  @Override
  public String serialized() {
    return """
           ---
           state: on
           """;
  }

  @Test
  void testEnabled() throws Exception {
    Truth.assertThat(instances().instance1().state().enabled()).isTrue();
  }

  @Test
  void testDisabled() throws Exception {
    Truth.assertThat(instances().otherInstance().state().enabled()).isFalse();
  }

  @ParameterizedTest
  @MethodSource("values")
  void testDeserialize(String serialized, State state) throws Exception {
    ToggleConfig cfg = yamlComponent().yamlSerde().deserialize(new StringSerializedInput("state: " + serialized), ToggleConfig.class);
    Truth.assertThat(cfg.state()).isEqualTo(state);
  }

  @Test
  void testInvalidValue() throws Exception {
    Assertions.assertThrows(
        SerdeException.class,
        () -> yamlComponent().yamlSerde().deserialize(new StringSerializedInput("state: invald"), ToggleConfig.class)
    );
  }

  private static Stream<Arguments> values() {
    return Stream.<Arguments>builder()
        .add(Arguments.of("on", State.ON))
        .add(Arguments.of("'on'", State.ON))
        .add(Arguments.of("ON", State.ON))
        .add(Arguments.of("enable", State.ON))
        .add(Arguments.of("enabled", State.ON))
        .add(Arguments.of("true", State.ON))
        .add(Arguments.of("TRUE", State.ON))
        .add(Arguments.of("'true'", State.ON))
        .add(Arguments.of("off", State.OFF))
        .add(Arguments.of("'off'", State.OFF))
        .add(Arguments.of("OFF", State.OFF))
        .add(Arguments.of("disable", State.OFF))
        .add(Arguments.of("disabled", State.OFF))
        .add(Arguments.of("false", State.OFF))
        .add(Arguments.of("FALSE", State.OFF))
        .add(Arguments.of("'false'", State.OFF))
        .build();
  }

}
