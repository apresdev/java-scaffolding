package dev.apres.commons.serde.jackson.yaml;

import dagger.Module;

import dev.apres.commons.date.DatesModule;
import dev.apres.commons.serde.jackson.DefaultJacksonModule;
import dev.apres.commons.serde.jackson.JacksonSerdeTestModule;

@Module(
    includes = {
        DefaultJacksonModule.class,
        JacksonSerdeTestModule.class,
        YamlModule.class,
        DatesModule.class
    }
)
public interface TestYamlModule {}
