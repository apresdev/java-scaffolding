package dev.apres.scaffolding.serde.jackson;

import java.util.Set;

import com.fasterxml.jackson.datatype.guava.GuavaModule;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.module.blackbird.BlackbirdModule;
import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoSet;
import dagger.multibindings.Multibinds;

import dev.apres.scaffolding.serde.jackson.config.JacksonConfigurator;

/**
 * Base Dagger module to include to use Jackson (de)serializers.
 *
 * <p>See {@link DefaultJacksonModule} instead to use the default Jackson configuration.
 */
@Module
public interface JacksonModule {

  @Multibinds
  Set<com.fasterxml.jackson.databind.Module> modules();

  @Multibinds
  Set<JacksonConfigurator> configurators();

  /**
   * Dagger module to configure the Jackson {@link BlackbirdModule}.
   */
  @Module
  interface BlackbirdJacksonModule {

    @Provides
    @IntoSet
    static com.fasterxml.jackson.databind.Module provideBlackbirdModule() {
      return new BlackbirdModule();
    }

  }

  /**
   * Dagger module to configure the Jackson {@link Jdk8Module}.
   */
  @Module
  interface Jdk8JacksonModule {

    @Provides
    @IntoSet
    static com.fasterxml.jackson.databind.Module provideJdk8Module() {
      return new Jdk8Module();
    }

  }

  /**
   * Dagger module to configure the Jackson {@link GuavaModule}.
   */
  @Module
  interface GuavaJacksonModule {

    @Provides
    @IntoSet
    static com.fasterxml.jackson.databind.Module provideGuavaModule() {
      return new GuavaModule();
    }

  }

  /**
   * Dagger module to configure the Jackson {@link JavaTimeModule}.
   *
   * <p>Only include this if {@link dev.apres.scaffolding.serde.jackson.config.ConfiguratorModule.DateConfiguratorModule} is not included, otherwise
   * the special handling of {@link java.time.ZonedDateTime} may be inconsistent depending on the order in which the Jackson modules are registered.
   */
  @Module
  interface JavaTimeJacksonModule {

    @Provides
    @IntoSet
    static com.fasterxml.jackson.databind.Module provideJavaTimeModule() {
      return new JavaTimeModule();
    }

  }

}
