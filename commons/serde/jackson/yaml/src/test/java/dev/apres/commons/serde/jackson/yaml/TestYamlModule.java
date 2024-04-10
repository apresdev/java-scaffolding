package dev.apres.scaffolding.serde.jackson.yaml;

import dagger.Module;

import dev.apres.scaffolding.date.DatesModule;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.JacksonSerdeTestModule;

@Module(
    includes = {
        DefaultJacksonModule.class,
        JacksonSerdeTestModule.class,
        YamlModule.class,
        DatesModule.class
    }
)
public interface TestYamlModule {}
