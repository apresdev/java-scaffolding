package io.lavyzon.commons.serde.jackson;

import dagger.Module;

import io.lavyzon.commons.model.ImmutableModelModule;
import io.lavyzon.commons.serde.jackson.JacksonModule.BlackbirdJacksonModule;
import io.lavyzon.commons.serde.jackson.JacksonModule.GuavaJacksonModule;
import io.lavyzon.commons.serde.jackson.JacksonModule.Jdk8JacksonModule;
import io.lavyzon.commons.serde.jackson.config.ConfiguratorModule.DefaultConfiguratorModule;
import io.lavyzon.commons.serde.jackson.deserializer.JacksonDeserializerModule;
import io.lavyzon.commons.serde.jackson.polymorphism.JacksonPolymorphicModule;

/**
 * Dagger module to include to use Jackson (de)serializers with the default configuration.
 */
@Module(
    includes = {
        JacksonModule.class,
        JacksonDeserializerModule.class,
        BlackbirdJacksonModule.class,
        Jdk8JacksonModule.class,
        GuavaJacksonModule.class,
        DefaultConfiguratorModule.class,
        ImmutableModelModule.class,
        JacksonPolymorphicModule.class
    }
)
public interface DefaultJacksonModule {}
