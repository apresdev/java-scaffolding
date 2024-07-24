package dev.apres.scaffolding.rest.generator;

import javax.inject.Singleton;

import dagger.Component;

import dev.apres.scaffolding.date.DatesModule;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule;
import dev.apres.scaffolding.serde.jackson.yaml.YamlModule.Yaml;

@Component(
    modules = {
        DefaultJacksonModule.class,
        YamlModule.class,
        DatesModule.class
    }
)
@Singleton
    /* default */ interface YamlComponent {

  String SINGLETON_NAME = "yaml";

  @Yaml
  Serde serde();

}
