package dev.apres.scaffolding.config.manager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import javax.inject.Singleton;

import com.google.common.truth.Truth;
import dagger.BindsInstance;
import dagger.Component;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;

import dev.apres.scaffolding.config.ConfigurationException;
import dev.apres.scaffolding.config.manager.TestInheritedAppConfig.TestInheritedConfig;
import dev.apres.scaffolding.date.Dates;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.model.ModelNamingResolver;
import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.converter.JacksonConverterModule;
import dev.apres.scaffolding.serde.jackson.polymorphism.TestWithJacksonPolymorphism;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule.Yaml;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.type.TypeWrapper;

class ConfigLoaderTest extends BaseTest implements TestWithJacksonPolymorphism {

  @Mock
  private ModelNamingResolver modelNamingResolver;
  private ConfigLoader loader;

  @BeforeEach
  void beforeEach() throws Exception {
    ConfigLoaderComponent component = DaggerConfigLoaderTest_ConfigLoaderComponent.builder()
        .dates(Dates.INSTANCE)
        .build();
    loader = new ConfigLoader(TestAppConfig.class, component.yaml(), component.converter(), modelNamingResolver);
  }

  @AfterEach
  void afterEach() throws Exception {
    System.clearProperty("ast.config");
    System.clearProperty("ast.config.override");
    System.clearProperty("config.ref");
  }

  @Test
  void testLoadDefault() throws Exception {
    // loads config.yaml from test resources
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("test")
                                                  .server("localhost")
                                                  .referenceDefault("test")
                                                  .build());
  }

  @Test
  void testLoadWithConfigLocationProperty() throws Exception {
    // loads my-config.yaml, which includes config.yaml
    System.setProperty("ast.config", "my-config.yaml");
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("my-test")
                                                  .server("localhost")
                                                  .referenceDefault("my-test")
                                                  .build());
  }

  @Test
  void testLoadWithConfigLocationPropertyPointingToFileSystem(@TempDir Path tmp) throws Exception {
    Path config = config(
        tmp,
        "fs.yaml",
        """
        ---
        process: test
        server: fs
        """
    );
    System.setProperty("ast.config", config.toString());
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("test")
                                                  .server("fs")
                                                  .referenceDefault("test")
                                                  .build());
  }

  @Test
  void testLoadWithBadConfigLocationProperty() throws Exception {
    System.setProperty("ast.config", "bad.yaml");
    Truth.assertThat(Assertions.assertThrows(ConfigurationException.class, () -> loader.load()))
        .hasMessageThat()
        .isEqualTo("Missing configuration file bad.yaml");
  }

  @Test
  void testLoadWithMissingIncludedConfig(@TempDir Path tmp) throws Exception {
    Path config = config(
        tmp,
        "fs.yaml",
        """
        ---
        include: missing.yaml
        process: test
        server: fs
        """
    );
    System.setProperty("ast.config", config.toString());
    Truth.assertThat(Assertions.assertThrows(ConfigurationException.class, () -> loader.load()))
        .hasMessageThat()
        .matches("Missing configuration file missing.yaml, included in /.*/fs.yaml");
  }

  @Test
  void testLoadWithOverrideConfigLocationProperty() throws Exception {
    // loads config.yaml with override1.yaml and override2.yaml as override
    System.setProperty("ast.config.override", "override1.yaml, override2.yaml");
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("override2")
                                                  .server("localhost")
                                                  .referenceDefault("override2")
                                                  .putVariable("var1", 1)
                                                  .putVariable("var2", 2)
                                                  .build());
  }

  @Test
  void testLoadWithMissingOverrideConfigLocation() throws Exception {
    System.setProperty("ast.config.override", "missing.yaml");
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("test")
                                                  .server("localhost")
                                                  .referenceDefault("test")
                                                  .build());
  }

  @Test
  void testLoadLoopInclusion(@TempDir Path tmp) throws Exception {
    Path config1 = config(
        tmp,
        "config1.yaml",
        Messages.format("""
                        ---
                        include: {}/config2.yaml
                        process: test
                        """, tmp)
    );
    config(
        tmp,
        "config2.yaml",
        Messages.format("""
                        ---
                        include: {}/config1.yaml
                        server: fs
                        """, tmp)
    );
    System.setProperty("ast.config", config1.toString());
    Truth.assertThat(Assertions.assertThrows(ConfigurationException.class, () -> loader.load()))
        .hasMessageThat()
        .matches("""
                 Potential configuration inclusion loop, /.*/config2.yaml is loaded multiple times: \
                 /.*/config2.yaml -> /.*/config1.yaml -> /.*/config2.yaml\
                 """);
  }

  @Test
  void testLoadMultipleTimesSameConfig(@TempDir Path tmp) throws Exception {
    Path config1 = config(
        tmp,
        "config1.yaml",
        Messages.format("""
                        ---
                        includes:
                          - {}/config2.yaml
                          - {}/config3.yaml
                        process: test
                        server: fs
                        """, tmp, tmp)
    );
    config(
        tmp,
        "config2.yaml",
        Messages.format("""
                        ---
                        vars:
                          var2: 2
                        """, tmp)
    );
    config(
        tmp,
        "config3.yaml",
        Messages.format("""
                        ---
                        include: {}/config2.yaml
                        vars:
                          var3: 3
                        """, tmp)
    );
    System.setProperty("ast.config", config1.toString());
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("test")
                                                  .server("fs")
                                                  .putVariable("var2", 2)
                                                  .putVariable("var3", 3)
                                                  .referenceDefault("test")
                                                  .build());
  }

  @Test
  void testLoadResolveSimpleProperty(@TempDir Path tmp) throws Exception {
    Path config = config(
        tmp,
        "config.yaml",
        """
        ---
        process: ${vars.process}
        server: ${vars.server}
        vars:
          process: var-test
          server: var-localhost
        """
    );
    System.setProperty("ast.config", config.toString());
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("var-test")
                                                  .server("var-localhost")
                                                  .putVariable("process", "var-test")
                                                  .putVariable("server", "var-localhost")
                                                  .referenceDefault("var-test")
                                                  .build());
  }

  @Test
  void testLoadResolveSimplePropertyThroughJavaPropertyName(@TempDir Path tmp) throws Exception {
    // vars is an alias for variables, variables won't be resolved on the first round of resolution, but will be on the 2nd round with Java
    // property names
    Path config = config(
        tmp,
        "config.yaml",
        """
        ---
        process: ${variables.process}
        server: ${variables.server}
        vars:
          process: var-test
          server: var-localhost
        """
    );
    System.setProperty("ast.config", config.toString());
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("var-test")
                                                  .server("var-localhost")
                                                  .putVariable("process", "var-test")
                                                  .putVariable("server", "var-localhost")
                                                  .referenceDefault("var-test")
                                                  .build());
  }

  @Test
  void testLoadResolvePropertyInList(@TempDir Path tmp) throws Exception {
    Path config = config(
        tmp,
        "config.yaml",
        """
        ---
        process: test
        server: localhost
        list:
          - ${vars.var1}
          - ${vars.var2}
        vars:
          var1: v1
          var2: v2
        """
    );
    System.setProperty("ast.config", config.toString());
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("test")
                                                  .server("localhost")
                                                  .putVariable("var1", "v1")
                                                  .putVariable("var2", "v2")
                                                  .referenceDefault("test")
                                                  .addList("v1", "v2")
                                                  .build());
  }

  @Test
  void testLoadResolvePropertyFromJavaDefault(@TempDir Path tmp) throws Exception {
    Path config = config(
        tmp,
        "config.yaml",
        """
        ---
        process: test
        server: ${java-default}
        """
    );
    System.setProperty("ast.config", config.toString());
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("test")
                                                  .server("java")
                                                  .referenceDefault("test")
                                                  .build());
  }

  @Test
  void testLoadResolveListItem(@TempDir Path tmp) throws Exception {
    Path config = config(
        tmp,
        "config.yaml",
        """
        ---
        process: ${list.0}
        server: ${list.1}
        list:
          - e-test
          - e-localhost
        """
    );
    System.setProperty("ast.config", config.toString());
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("e-test")
                                                  .server("e-localhost")
                                                  .referenceDefault("e-test")
                                                  .addList("e-test", "e-localhost")
                                                  .build());
  }

  @Test
  void testLoadResolveSystemProperty(@TempDir Path tmp) throws Exception {
    Path config = config(
        tmp,
        "config.yaml",
        """
        ---
        process: ${system.config.ref}
        server: localhost
        """
    );
    System.setProperty("ast.config", config.toString());
    System.setProperty("config.ref", "sys-test");
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("sys-test")
                                                  .server("localhost")
                                                  .referenceDefault("sys-test")
                                                  .build());
  }

  @Test
  void testLoadResolveEnvVariable(@TempDir Path tmp) throws Exception {
    Path config = config(
        tmp,
        "config.yaml",
        """
        ---
        process: test
        server: ${env.USER}
        """
    );
    System.setProperty("ast.config", config.toString());
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("test")
                                                  .server(System.getenv("USER"))
                                                  .referenceDefault("test")
                                                  .build());
  }

  @Test
  void testLoadMergeRemoveItemFromList(@TempDir Path tmp) throws Exception {
    Path config1 = config(
        tmp,
        "config1.yaml",
        Messages.format("""
                        ---
                        include: {}/config2.yaml
                        process: test
                        server: localhost
                        list:
                          - __remove: e1,e2
                          - e4
                          - e5
                        """, tmp)
    );
    config(
        tmp,
        "config2.yaml",
        """
        ---
        list:
          - e1
          - e2
          - e3
        """
    );
    System.setProperty("ast.config", config1.toString());
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("test")
                                                  .server("localhost")
                                                  .referenceDefault("test")
                                                  .addList("e3", "e4", "e5")
                                                  .build());
  }

  @Test
  void testLoadResolveListProperty(@TempDir Path tmp) throws Exception {
    Path config = config(
        tmp,
        "config.yaml",
        """
        ---
        process: test
        server: localhost
        list:
          - e1
          - e2
        other: ${list}
        """
    );
    System.setProperty("ast.config", config.toString());
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("test")
                                                  .server("localhost")
                                                  .referenceDefault("test")
                                                  .addList("e1", "e2")
                                                  .addOther("e1", "e2")
                                                  .build());
  }

  @Test
  void testLoadResolveObjectProperty(@TempDir Path tmp) throws Exception {
    Path config = config(
        tmp,
        "config.yaml",
        """
        ---
        process: test
        server: localhost
        vars:
          var1: 1
          var2: 2
        map: ${vars}
        """
    );
    System.setProperty("ast.config", config.toString());
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("test")
                                                  .server("localhost")
                                                  .referenceDefault("test")
                                                  .putVariable("var1", 1)
                                                  .putVariable("var2", 2)
                                                  .putMap("var1", 1)
                                                  .putMap("var2", 2)
                                                  .build());
  }

  @Test
  void testLoadResolveMissing(@TempDir Path tmp) throws Exception {
    Path config = config(
        tmp,
        "config.yaml",
        """
        ---
        process: test
        server: localhost
        vars:
          var1: ${missing}
        """
    );
    System.setProperty("ast.config", config.toString());
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("test")
                                                  .server("localhost")
                                                  .referenceDefault("test")
                                                  .putVariable("var1", "${missing}")
                                                  .build());
  }

  @Test
  void testLoadResolveLoop(@TempDir Path tmp) throws Exception {
    Path config = config(
        tmp,
        "config.yaml",
        """
        ---
        process: ${vars.var1}
        server: localhost
        vars:
          var1: ${process}
        """
    );
    System.setProperty("ast.config", config.toString());
    Truth.assertThat(Assertions.assertThrows(InvalidArgumentException.class, () -> loader.load()))
        .hasMessageThat()
        .isEqualTo("Loop in reference resolution: vars.var1 -> process -> vars.var1");
  }

  @Test
  void testLoadResolveInNestedConfig(@TempDir Path tmp) throws Exception {
    Path config = config(
        tmp,
        "config.yaml",
        """
        ---
        process: ${nested.str}
        server: localhost
        nested:
          str: value
        """
    );
    System.setProperty("ast.config", config.toString());
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("value")
                                                  .server("localhost")
                                                  .referenceDefault("value")
                                                  .nested(_NestedConfig.builder().str("value").build())
                                                  .build());
  }

  @Test
  void testLoadWithDefaultOverrideFiles() throws Exception {
    Path currentDir = Paths.get(".");
    Path override = config(
        currentDir,
        "config-override.yaml",
        """
        ---
        vars:
          var1: v1
          var2: v2
          var3: v3
        """
    );
    Path local = config(
        currentDir,
        "config-local.yaml",
        """
        ---
        vars:
          var2: local2
          var3: local3
        """
    );
    Path ide = config(
        currentDir,
        "config-ide.yaml",
        """
        ---
        vars:
          var3: ide3
        """
    );
    try {
      Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                    .process("test")
                                                    .server("localhost")
                                                    .referenceDefault("test")
                                                    .putVariable("var1", "v1")
                                                    .putVariable("var2", "local2")
                                                    .putVariable("var3", "ide3")
                                                    .build());
    } finally {
      Files.delete(override);
      Files.delete(local);
      Files.delete(ide);
    }
  }

  @Test
  void testLoadDefaultServer() throws Exception {
    System.setProperty("ast.config", "no-server.yaml");
    String server = System.getenv("HOSTNAME");
    if (server == null) {
      server = System.getenv("NAME");
      if (server == null) {
        server = System.getenv("COMPUTERNAME");
      }
    }
    Truth.assertThat(loader.load()).isEqualTo(_TestAppConfig.builder()
                                                  .process("test")
                                                  .server(server == null ? "localhost" : server)
                                                  .referenceDefault("test")
                                                  .build());
  }

  @Test
  void testLoadInheritedConfig() throws Exception {
    System.setProperty("ast.config", "config-with-inherited.yaml");
    setField(loader, TypeWrapper.class, TypeWrapper.of(TestInheritedAppConfig.class));

    TestInheritedConfig child1 = _TestInheritedConfig.builder()
        .str("a")
        .num(1)
        .addList("abc", "def", "xyz")
        .putMap("k1", "v1")
        .putMap("k2", "v2")
        .putMap("k3", "v3")
        .build();
    TestInheritedConfig child2 = _TestInheritedConfig.builder()
        .str("b")
        .num(2)
        .build();

    TestInheritedAppConfig config = (TestInheritedAppConfig) loader.load();
    Truth.assertThat(config)
        .isEqualTo(_TestInheritedAppConfig.builder()
                       .process("test")
                       .server("localhost")
                       .inherited(_TestInheritedConfig.builder()
                                      .str("a")
                                      .num(1)
                                      .addList("abc", "def")
                                      .putMap("k1", "v1")
                                      .putMap("k2", "v2")
                                      .putChild("child1", child1)
                                      .putChild("child2", child2)
                                      .build())
                       .build());
    Truth.assertThat(config.inherited().child("child1")).isEqualTo(child1);
    Truth.assertThat(config.inherited().child("child2")).isEqualTo(child2);
    Truth.assertThat(config.inherited().child("child3")).isEqualTo(config.inherited().withChildren(Map.of()));
  }

  @Test
  void testLoadConfigWithTypeIdentifiers() throws Exception {
    System.setProperty("ast.config", "config-with-type-identifiers.yaml");
    setField(loader, TypeWrapper.class, TypeWrapper.of(TestPolymorphicAppConfig.class));
    TestPolymorphicAppConfig config = (TestPolymorphicAppConfig) loader.load();
    Truth.assertThat(config)
        .isEqualTo(_TestPolymorphicAppConfig.builder()
                       .process("test")
                       .server("localhost")
                       .cfg(_MyConfig1.builder().str("a").build())
                       .addList(_MyConfig1.builder().str("1").build())
                       .addList(_MyConfig2.builder()
                                    .str("2")
                                    .child(_MyConfig1.builder().str("3").build())
                                    .build())
                       .putMap("a", _MyConfig1.builder().str("a").build())
                       .putMap("b", _MyConfig2.builder()
                           .str("b")
                           .child(_MyConfig1.builder().str("c").build())
                           .build())
                       .build());
  }

  @Test
  void testLoadConfigWithComputedReference() throws Exception {
    System.setProperty("ast.config", "config-with-computed-reference.yaml");
    TestAppConfig config = (TestAppConfig) loader.load();
    Truth.assertThat(config)
        .isEqualTo(_TestAppConfig.builder()
                       .process("test")
                       .server("localhost")
                       .referenceDefault("test")
                       .putVariable("ref", "computed")
                       .build());
  }

  private Path config(Path tmp, String name, String content) throws Exception {
    Path config = tmp.resolve(name);
    IoSuppliers.output(config).write(content);
    return config;
  }

  @Singleton
  @Component(
      modules = {
          DefaultJacksonModule.class,
          YamlModule.class,
          JacksonConverterModule.class,
          _MyConfig1_Module.class,
          _MyConfig2_Module.class
      }
  )
  interface ConfigLoaderComponent {

    @Yaml
    Serde yaml();

    Converter converter();

    @Component.Builder
    interface ConfigLoaderComponentBuilder {

      @BindsInstance
      ConfigLoaderComponentBuilder dates(Dates dates);

      ConfigLoaderComponent build();

    }

  }

}
