package io.lavyzon.commons.serde.jackson.yaml;

import javax.inject.Qualifier;

import dagger.Binds;
import dagger.Module;

import io.lavyzon.commons.serde.Deserializer;
import io.lavyzon.commons.serde.Serde;
import io.lavyzon.commons.serde.Serializer;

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
