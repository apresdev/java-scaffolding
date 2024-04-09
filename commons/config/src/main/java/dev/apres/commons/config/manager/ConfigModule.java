package io.lavyzon.commons.config.manager;

import javax.inject.Qualifier;
import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;

import io.lavyzon.commons.config.AppConfig;
import io.lavyzon.commons.version.Version;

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
