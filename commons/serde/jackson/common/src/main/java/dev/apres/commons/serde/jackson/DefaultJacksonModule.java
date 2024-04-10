package dev.apres.scaffolding.serde.jackson;

import dagger.Module;

import dev.apres.scaffolding.model.ImmutableModelModule;
import dev.apres.scaffolding.serde.jackson.JacksonModule.BlackbirdJacksonModule;
import dev.apres.scaffolding.serde.jackson.JacksonModule.GuavaJacksonModule;
import dev.apres.scaffolding.serde.jackson.JacksonModule.Jdk8JacksonModule;
import dev.apres.scaffolding.serde.jackson.config.ConfiguratorModule.DefaultConfiguratorModule;
import dev.apres.scaffolding.serde.jackson.deserializer.JacksonDeserializerModule;
import dev.apres.scaffolding.serde.jackson.polymorphism.JacksonPolymorphicModule;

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
