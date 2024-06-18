package dev.apres.scaffolding.rest.javalin.cors;

import java.util.function.Consumer;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoSet;
import io.javalin.config.JavalinConfig;

@Module
public interface CorsModule {

  @Binds
  @IntoSet
  Consumer<JavalinConfig> bindCorsHandler(CorsHandler handler);

}
