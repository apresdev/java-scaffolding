package dev.apres.commons.serde.jackson.smile;

import javax.inject.Qualifier;

import dagger.Binds;
import dagger.Module;

import dev.apres.commons.serde.Deserializer;
import dev.apres.commons.serde.Serde;
import dev.apres.commons.serde.Serializer;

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
