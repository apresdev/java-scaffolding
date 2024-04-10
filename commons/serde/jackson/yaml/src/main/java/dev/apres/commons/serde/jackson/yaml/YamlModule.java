package dev.apres.scaffolding.serde.jackson.yaml;

import javax.inject.Qualifier;

import dagger.Binds;
import dagger.Module;

import dev.apres.scaffolding.serde.Deserializer;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.Serializer;

@Module
public interface YamlModule {

  @Binds
  @Yaml
  Serde bindYamlSerde(YamlSerde serde);

  @Binds
  @Yaml
  Serializer bindYamlSerializer(YamlSerde serde);

  @Binds
  @Yaml
  Deserializer bindYamlDeserializer(YamlSerde serde);

  @Qualifier
  @interface Yaml {}

}
