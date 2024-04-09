package io.lavyzon.commons.serde.jackson.smile;

import javax.inject.Qualifier;

import dagger.Binds;
import dagger.Module;

import io.lavyzon.commons.serde.Deserializer;
import io.lavyzon.commons.serde.Serde;
import io.lavyzon.commons.serde.Serializer;

@Module
public interface SmileModule {

  @Binds
  @Smile
  Serde bindSmileSerde(SmileSerde serde);

  @Binds
  @Smile
  Serializer bindSmileSerializer(SmileSerde serde);

  @Binds
  @Smile
  Deserializer bindSmileDeserializer(SmileSerde serde);

  @Qualifier
  @interface Smile {}

}
