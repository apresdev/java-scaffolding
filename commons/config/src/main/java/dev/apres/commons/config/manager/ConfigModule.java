package dev.apres.commons.config.manager;

import javax.inject.Qualifier;
import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;

import dev.apres.commons.config.AppConfig;
import dev.apres.commons.version.Version;

@Module
public interface ConfigModule {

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
