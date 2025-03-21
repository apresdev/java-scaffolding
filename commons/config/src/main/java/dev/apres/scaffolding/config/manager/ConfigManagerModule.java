package dev.apres.scaffolding.config.manager;

import javax.inject.Qualifier;
import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;

import dev.apres.scaffolding.config.AppConfig;
import dev.apres.scaffolding.version.Version;

@Module
public interface ConfigManagerModule {

  @Binds
  ConfigManager bindConfigManager(ResourceOrFileConfigManager configManager);

  @Provides
  @Singleton
  @Config
  static Version provideVersion(Class<? extends AppConfig> type) {
    return Version.loadFor(type);
  }

  @Qualifier
  @interface Config {}

}
