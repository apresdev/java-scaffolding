package dev.apres.scaffolding.config.manager;

import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.config.Config;
import dev.apres.scaffolding.config.ConfigChangedEvent;
import dev.apres.scaffolding.config.ConfigurationException;
import dev.apres.scaffolding.config.common._SystemConfig;
import dev.apres.scaffolding.config.manager.TestAppConfig.NestedConfig;
import dev.apres.scaffolding.property.Property;
import dev.apres.scaffolding.pubsub.Subscriber;
import dev.apres.scaffolding.test.BaseTest;

@SuppressWarnings("deprecation")
class ConfigUpdaterTest extends BaseTest {

  @AfterEach
  void afterEach() throws Exception {
    System.clearProperty("property1");
  }

  @Test
  void testUpdateTopLevel() throws Exception {
    TestAppConfig config = _TestAppConfig.builder()
        .process("test")
        .server("localhost")
        .build();
    ConfigListener listener = new ConfigListener(List.of("vars"));
    config.register(listener);

    AppConfig updated = new ConfigUpdater(config, new Property("vars"), Map.of("var1", "v1", "var2", "v2")).update();
    Truth.assertThat(updated)
        .isEqualTo(_TestAppConfig.builder()
                       .from(config)
                       .putVariable("var1", "v1")
                       .putVariable("var2", "v2")
                       .build());
    Truth.assertThat(listener.invoked).isTrue();
    Truth.assertThat(updated.publisher()).isSameInstanceAs(config.publisher());
  }

  @Test
  void testUpdateNestedMap() throws Exception {
    TestAppConfig config = _TestAppConfig.builder()
        .process("test")
        .server("localhost")
        .build();
    ConfigListener listener = new ConfigListener(List.of("vars", "vars.var1"));
    config.register(listener);

    AppConfig updated = new ConfigUpdater(config, new Property("vars.var1"), "v1").update();
    Truth.assertThat(updated)
        .isEqualTo(_TestAppConfig.builder()
                       .from(config)
                       .putVariable("var1", "v1")
                       .build());
    Truth.assertThat(listener.invoked).isTrue();
    Truth.assertThat(updated.publisher()).isSameInstanceAs(config.publisher());
  }

  @Test
  void testUpdateNestedConfig() throws Exception {
    NestedConfig nested = _NestedConfig.builder()
        .str("str1")
        .build();
    ConfigListener nestedListener = new ConfigListener(List.of("str"));
    nested.register(nestedListener);

    TestAppConfig config = _TestAppConfig.builder()
        .process("test")
        .server("localhost")
        .nested(nested)
        .build();
    ConfigListener listener = new ConfigListener(List.of("nested", "nested.str"));
    config.register(listener);

    TestAppConfig updated = (TestAppConfig) new ConfigUpdater(config, new Property("nested.str"), "str2").update();
    Truth.assertThat(updated)
        .isEqualTo(_TestAppConfig.builder()
                       .from(config)
                       .nested(_NestedConfig.builder()
                                   .str("str2")
                                   .build())
                       .build());

    Truth.assertThat(listener.invoked).isTrue();
    Truth.assertThat(updated.publisher()).isSameInstanceAs(config.publisher());

    Truth.assertThat(nestedListener.invoked).isTrue();
    Truth.assertThat(updated.nested().publisher()).isSameInstanceAs(nested.publisher());
  }

  @Test
  void testUpdateConfig() throws Exception {
    NestedConfig nested = _NestedConfig.builder()
        .str("str1")
        .build();
    ConfigListener nestedListener = new ConfigListener(List.of("str", "num"));
    nested.register(nestedListener);

    TestAppConfig config = _TestAppConfig.builder()
        .process("test")
        .server("localhost")
        .nested(nested)
        .build();
    ConfigListener listener = new ConfigListener(List.of("nested"));
    config.register(listener);

    NestedConfig newNested = _NestedConfig.builder()
        .str("str2")
        .num(-1)
        .build();
    TestAppConfig updated = (TestAppConfig) new ConfigUpdater(config, new Property("nested"), newNested).update();
    Truth.assertThat(updated)
        .isEqualTo(_TestAppConfig.builder()
                       .from(config)
                       .nested(newNested)
                       .build());

    Truth.assertThat(listener.invoked).isTrue();
    Truth.assertThat(updated.publisher()).isSameInstanceAs(config.publisher());

    Truth.assertThat(nestedListener.invoked).isTrue();
    Truth.assertThat(updated.nested().publisher().get()).isSameInstanceAs(nested.publisher().get());
  }

  @Test
  void testUpdateConfigPartial() throws Exception {
    NestedConfig nested = _NestedConfig.builder()
        .str("str1")
        .build();
    ConfigListener nestedListener = new ConfigListener(List.of("num"));
    nested.register(nestedListener);

    TestAppConfig config = _TestAppConfig.builder()
        .process("test")
        .server("localhost")
        .nested(nested)
        .build();
    ConfigListener listener = new ConfigListener(List.of("nested"));
    config.register(listener);

    NestedConfig newNested = _NestedConfig.builder()
        .str("str1")
        .num(-1)
        .build();
    TestAppConfig updated = (TestAppConfig) new ConfigUpdater(config, new Property("nested"), newNested).update();
    Truth.assertThat(updated)
        .isEqualTo(_TestAppConfig.builder()
                       .from(config)
                       .nested(newNested)
                       .build());

    Truth.assertThat(listener.invoked).isTrue();
    Truth.assertThat(updated.publisher()).isSameInstanceAs(config.publisher());

    Truth.assertThat(nestedListener.invoked).isTrue();
    Truth.assertThat(updated.nested().publisher().get()).isSameInstanceAs(nested.publisher().get());
  }

  @Test
  void testUpdateReadOnly() throws Exception {
    TestAppConfig config = _TestAppConfig.builder()
        .process("test")
        .server("localhost")
        .build();

    ConfigurationException ex = Assertions.assertThrows(
        ConfigurationException.class,
        () -> new ConfigUpdater(config, new Property("process"), "test2").update()
    );
    Truth.assertThat(ex)
        .hasMessageThat()
        .isEqualTo("Read-only property 'process' cannot be updated");
  }

  @Test
  void testUpdateConfigToNull() throws Exception {
    NestedConfig nested = _NestedConfig.builder()
        .str("str1")
        .build();
    ConfigListener nestedListener = new ConfigListener(List.of("str", "num"));
    nested.register(nestedListener);

    TestAppConfig config = _TestAppConfig.builder()
        .process("test")
        .server("localhost")
        .nested(nested)
        .build();
    ConfigListener listener = new ConfigListener(List.of("nested"));
    config.register(listener);

    TestAppConfig updated = (TestAppConfig) new ConfigUpdater(config, new Property("nested"), null).update();
    Truth.assertThat(updated)
        .isEqualTo(_TestAppConfig.builder()
                       .from(config)
                       .nested(null)
                       .build());

    Truth.assertThat(listener.invoked).isTrue();
    Truth.assertThat(updated.publisher()).isSameInstanceAs(config.publisher());

    Truth.assertThat(nestedListener.invoked).isTrue();
  }

  @Test
  void testUpdateConfigFromNull() throws Exception {
    TestAppConfig config = _TestAppConfig.builder()
        .process("test")
        .server("localhost")
        .build();
    ConfigListener listener = new ConfigListener(List.of("nested"));
    config.register(listener);

    NestedConfig nested = _NestedConfig.builder().build();
    TestAppConfig updated = (TestAppConfig) new ConfigUpdater(config, new Property("nested"), nested).update();
    Truth.assertThat(updated)
        .isEqualTo(_TestAppConfig.builder()
                       .from(config)
                       .nested(nested)
                       .build());

    Truth.assertThat(listener.invoked).isTrue();
    Truth.assertThat(updated.publisher()).isSameInstanceAs(config.publisher());
  }

  @Test
  void testUpdateFromNullToNull() throws Exception {
    TestAppConfig config = _TestAppConfig.builder()
        .process("test")
        .server("localhost")
        .build();
    ConfigListener listener = new ConfigListener(List.of("nested"));
    config.register(listener);

    TestAppConfig updated = (TestAppConfig) new ConfigUpdater(config, new Property("nullable"), null).update();
    Truth.assertThat(updated).isEqualTo(config);

    Truth.assertThat(listener.invoked).isFalse();
    Truth.assertThat(updated.publisher()).isSameInstanceAs(config.publisher());
  }

  @Test
  void testUpdateSameValue() throws Exception {
    TestAppConfig config = _TestAppConfig.builder()
        .process("test")
        .server("localhost")
        .build();
    ConfigListener listener = new ConfigListener(List.of("nested"));
    config.register(listener);

    TestAppConfig updated = (TestAppConfig) new ConfigUpdater(config, new Property("java-default"), "java").update();
    Truth.assertThat(updated).isEqualTo(config);

    Truth.assertThat(listener.invoked).isFalse();
    Truth.assertThat(updated.publisher()).isSameInstanceAs(config.publisher());
  }

  @Test
  void testUpdateSystemProperties() throws Exception {
    TestAppConfig config = _TestAppConfig.builder()
        .process("test")
        .server("localhost")
        .build();
    ConfigListener listener = new ConfigListener(List.of("system", "system.property1"));
    config.register(listener);

    TestAppConfig updated = (TestAppConfig) new ConfigUpdater(config, new Property("system.property1"), "value").update();
    Truth.assertThat(updated)
        .isEqualTo(_TestAppConfig.builder()
                       .process("test")
                       .server("localhost")
                       .system(_SystemConfig
                                   .builder()
                                   .putUser("property1", "value")
                                   .build())
                       .build());

    Truth.assertThat(listener.invoked).isTrue();
    Truth.assertThat(updated.publisher()).isSameInstanceAs(config.publisher());

    Truth.assertThat(System.getProperty("property1")).isEqualTo("value");
  }

  private static class ConfigListener implements Subscriber<ConfigChangedEvent> {

    private final List<String> expected;
    private boolean invoked;

    ConfigListener(List<String> expected) {
      super();
      this.expected = expected;
    }

    @Override
    public void onEvent(@Nonnull ConfigChangedEvent event) {
      Truth.assertThat(event.properties()).containsExactlyElementsIn(expected);
      Config newConfig = event.newConfig();
      Truth.assertThat(newConfig).isSameInstanceAs(event.update());
      invoked = true;
    }

  }

}
