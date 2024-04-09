package io.lavyzon.commons.serde.jackson.json;

import javax.inject.Qualifier;

import dagger.Binds;
import dagger.Module;

import io.lavyzon.commons.serde.Deserializer;
import io.lavyzon.commons.serde.Serde;
import io.lavyzon.commons.serde.Serializer;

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
