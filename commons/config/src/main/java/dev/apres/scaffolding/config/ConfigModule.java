package dev.apres.scaffolding.config;

import dagger.Binds;
import dagger.Module;

import dev.apres.scaffolding.config.manager.ConfigManagerModule;
import dev.apres.scaffolding.config.manager.ConfigManagerModule.Config;
import dev.apres.scaffolding.resolver.Resolver;

@Module(includes = ConfigManagerModule.class)
public interface ConfigModule {

  @Binds
  @Config
  Resolver bindConfigResolver(ConfigResolver resolver);

}
