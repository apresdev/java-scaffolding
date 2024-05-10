package dev.apres.scaffolding.serde.jackson.xml;

import javax.inject.Qualifier;

import dagger.Binds;
import dagger.Module;

import dev.apres.scaffolding.serde.Deserializer;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.Serializer;

@Module
public interface XmlModule {

  @Binds
  @Xml
  Serde bindXmlSerde(XmlSerde serde);

  @Binds
  @Xml
  Serializer bindXmlSerializer(XmlSerde serde);

  @Binds
  @Xml
  Deserializer bindXmlDeserializer(XmlSerde serde);

  @Qualifier
  @interface Xml {}

}
