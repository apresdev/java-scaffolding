package dev.apres.scaffolding.config.manager;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;

import dev.apres.scaffolding.concurrent.LazyReference;
import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.config.manager.ConfigManagerModule.Config;
import dev.apres.scaffolding.model.ModelNamingResolver;
import dev.apres.scaffolding.property.Property;
import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule.Yaml;
import dev.apres.scaffolding.version.Version;

@Singleton
/* default */ class ResourceOrFileConfigManager implements ConfigManager {

  private final ConfigLoader loader;
  private final LazyReference<AppConfig> config;

  @Inject
  /* default */ ResourceOrFileConfigManager(
      Class<? extends AppConfig> type,
      @Config Version version,
      @Yaml Serde serde,
      Converter converter,
      ModelNamingResolver modelNamingResolver
  ) {
    super();
    this.loader = new ConfigLoader(type, serde, converter, modelNamingResolver);
    this.config = LazyReference.reference(() -> load(loader, version));
  }

  @Nonnull
  @Override
  public <C extends AppConfig> C config() {
    @SuppressWarnings("unchecked") C appConfig = (C) config.get();
    return appConfig;
  }

  @Override
  public void update(@Nonnull Property property, @Nullable Object value) {
    AppConfig updated = new ConfigUpdater(config(), property, value).update();
    config.update(() -> updated);
  }

  private static AppConfig load(ConfigLoader loader, Version version) {
    // set version system properties so that they can be referenced by the configuration file
    System.setProperty(Version.VERSION, version.toString());
    System.setProperty(Version.SEMVER, version.semver());
    System.setProperty(Version.BUILD, version.build());
    System.setProperty(Version.TIME, version.time());
    System.setProperty(Version.REVISION, version.revision());

    // actually load the config
    AppConfig config = loader.load();

    // set user-defined system properties
    ConfigUpdater.updateSystemProperties(config.system());

    return config;
  }

}
