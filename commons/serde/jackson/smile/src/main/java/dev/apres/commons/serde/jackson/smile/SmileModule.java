package dev.apres.scaffolding.serde.jackson.smile;

import javax.inject.Qualifier;

import dagger.Binds;
import dagger.Module;

import dev.apres.scaffolding.serde.Deserializer;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.Serializer;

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
