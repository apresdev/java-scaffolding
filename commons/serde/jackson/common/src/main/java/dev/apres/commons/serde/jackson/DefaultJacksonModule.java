package dev.apres.commons.serde.jackson;

import dagger.Module;

import dev.apres.commons.model.ImmutableModelModule;
import dev.apres.commons.serde.jackson.JacksonModule.BlackbirdJacksonModule;
import dev.apres.commons.serde.jackson.JacksonModule.GuavaJacksonModule;
import dev.apres.commons.serde.jackson.JacksonModule.Jdk8JacksonModule;
import dev.apres.commons.serde.jackson.config.ConfiguratorModule.DefaultConfiguratorModule;
import dev.apres.commons.serde.jackson.deserializer.JacksonDeserializerModule;
import dev.apres.commons.serde.jackson.polymorphism.JacksonPolymorphicModule;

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
