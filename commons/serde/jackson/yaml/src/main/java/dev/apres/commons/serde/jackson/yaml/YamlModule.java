package dev.apres.commons.serde.jackson.yaml;

import javax.inject.Qualifier;

import dagger.Binds;
import dagger.Module;

import dev.apres.commons.serde.Deserializer;
import dev.apres.commons.serde.Serde;
import dev.apres.commons.serde.Serializer;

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
