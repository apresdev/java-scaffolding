package dev.apres.scaffolding.rest.javalin.serde;

import java.util.function.Consumer;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import io.javalin.config.JavalinConfig;

import dev.apres.scaffolding.serde.jackson.json.JsonModule;

@Module(includes = JsonModule.class)
public interface JavalinSerdeModule {

  @Provides
  @IntoSet
  static Consumer<JavalinConfig> provideJsonSerdeConfigurator(SerdeJsonMapper jsonMapper) {
    return config -> SerdeJsonMapper.configure(config, jsonMapper);
  }

}
