package dev.apres.scaffolding.serde.jackson.json;

import javax.inject.Qualifier;

import dagger.Binds;
import dagger.Module;

import dev.apres.scaffolding.serde.Deserializer;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.Serializer;

@Module
public interface JsonModule {

  @Binds
  @Json
  Serde bindJsonSerde(JsonSerde serde);

  @Binds
  @Json
  Serializer bindJsonSerializer(JsonSerde serde);

  @Binds
  @Json
  Deserializer bindJsonDeserializer(JsonSerde serde);

  @Qualifier
  @interface Json {}

}
