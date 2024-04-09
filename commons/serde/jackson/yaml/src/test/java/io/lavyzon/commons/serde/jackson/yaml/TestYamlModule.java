package io.lavyzon.commons.serde.jackson.yaml;

import dagger.Module;

import io.lavyzon.commons.date.DatesModule;
import io.lavyzon.commons.serde.jackson.DefaultJacksonModule;
import io.lavyzon.commons.serde.jackson.JacksonSerdeTestModule;

@Module(
    includes = {
        DefaultJacksonModule.class,
        JacksonSerdeTestModule.class,
        YamlModule.class,
        DatesModule.class
    }
)
public interface TestYamlModule {}
