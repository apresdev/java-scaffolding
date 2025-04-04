package dev.apres.scaffolding.config.manager;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.stubbing.Answer;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.config.EmptyAppConfig;
import dev.apres.scaffolding.config._EmptyAppConfig;
import dev.apres.scaffolding.config.common._SystemConfig;
import dev.apres.scaffolding.model.ModelNamingResolver;
import dev.apres.scaffolding.property.Property;
import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.version.Version;

class ResourceOrFileConfigManagerTest extends BaseTest {

  @Mock
  private Serde serde;
  @Mock
  private Converter converter;
  @Mock
  private ModelNamingResolver modelNamingResolver;
  private ResourceOrFileConfigManager configManager;
  private ConfigLoader configLoader;
  private AppConfig config;

  @BeforeEach
  void beforeEach() throws Exception {
    config = _EmptyAppConfig.builder()
        .process("test")
        .server("localhost")
        .system(_SystemConfig.builder()
                    .putUser("sys1", "1")
                    .putUser("sys2", "2")
                    .build())
        .build();
    Version version = new Version("1.2.3", "45", "now", "rev");
    staticMock(Version.class).when(() -> Version.loadFor(EmptyAppConfig.class)).thenReturn(version);
    MockedConstruction<ConfigLoader> configLoaderConstructor = constructionMock(ConfigLoader.class, (mock, context) -> {
      Truth.assertThat(context.arguments().get(0)).isEqualTo(EmptyAppConfig.class);
      Truth.assertThat(context.arguments().get(1)).isSameInstanceAs(serde);
      Truth.assertThat(context.arguments().get(2)).isSameInstanceAs(converter);

    });
    configManager = new ResourceOrFileConfigManager(
        EmptyAppConfig.class,
        ConfigManagerModule.provideVersion(EmptyAppConfig.class),
        serde,
        converter,
        modelNamingResolver
    );
    configLoader = configLoaderConstructor.constructed().get(0);
    when(configLoader.load()).then((Answer<AppConfig>) invocation -> {
      Truth.assertThat(System.getProperty(Version.VERSION)).isEqualTo("1.2.3#45@now, revision: rev");
      Truth.assertThat(System.getProperty(Version.SEMVER)).isEqualTo("1.2.3");
      Truth.assertThat(System.getProperty(Version.BUILD)).isEqualTo("45");
      Truth.assertThat(System.getProperty(Version.TIME)).isEqualTo("now");
      Truth.assertThat(System.getProperty(Version.REVISION)).isEqualTo("rev");
      return config;
    });
  }

  @AfterEach
  void afterEach() throws Exception {
    System.clearProperty(Version.VERSION);
    System.clearProperty(Version.SEMVER);
    System.clearProperty(Version.BUILD);
    System.clearProperty(Version.TIME);
    System.clearProperty(Version.REVISION);
    System.clearProperty("sys1");
    System.clearProperty("sys2");
  }

  @Test
  void testConfig() throws Exception {
    AppConfig appConfig = configManager.config();
    Truth.assertThat(appConfig).isSameInstanceAs(config);
    appConfig = configManager.config();
    Truth.assertThat(appConfig).isSameInstanceAs(config);
    Truth.assertThat(System.getProperty("sys1")).isEqualTo("1");
    Truth.assertThat(System.getProperty("sys2")).isEqualTo("2");
    verify(configLoader, times(1)).load();
  }

  @Test
  void testUpdate() throws Exception {
    AppConfig appConfig = configManager.config();
    Truth.assertThat(appConfig).isEqualTo(config);

    AppConfig updated = _EmptyAppConfig.builder()
        .from(config)
        .putVariable("var1", "v1")
        .build();
    constructionMock(ConfigUpdater.class, (mock, context) -> {
      Truth.assertThat(context.arguments().get(0)).isEqualTo(config);
      Truth.assertThat(context.arguments().get(1)).isEqualTo(new Property("vars.var1"));
      Truth.assertThat(context.arguments().get(2)).isEqualTo("v1");
      when(mock.update()).thenReturn(updated);
    });

    configManager.update(new Property("vars.var1"), "v1");
    appConfig = configManager.config();
    Truth.assertThat(appConfig).isEqualTo(updated);
  }

}
