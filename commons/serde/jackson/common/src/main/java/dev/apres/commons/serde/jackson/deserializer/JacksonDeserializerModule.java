package dev.apres.commons.serde.jackson.deserializer;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.ClassKey;
import dagger.multibindings.IntoMap;

import dev.apres.commons.serde.Deserializer.ByteSerializedInput;
import dev.apres.commons.serde.Deserializer.StreamSerializedInput;
import dev.apres.commons.serde.Deserializer.StringSerializedInput;

@Module
public interface JacksonDeserializerModule {

  @Binds
  @IntoMap
  @ClassKey(ByteSerializedInput.class)
  JacksonDeserializer<?> bindByteDeserializer(ByteDeserializer deserializer);

  @Binds
  @IntoMap
  @ClassKey(StringSerializedInput.class)
  JacksonDeserializer<?> bindStringDeserializer(StringDeserializer deserializer);

  @Binds
  @IntoMap
  @ClassKey(StreamSerializedInput.class)
  JacksonDeserializer<?> bindStreamDeserializer(StreamDeserializer deserializer);

  @Binds
  @IntoMap
  @ClassKey(ByteSerializedInput.class)
  JacksonBinaryDeserializer<?> bindBinaryByteDeserializer(ByteDeserializer deserializer);

  @Binds
  @IntoMap
  @ClassKey(StreamSerializedInput.class)
  JacksonBinaryDeserializer<?> bindBinaryStreamDeserializer(StreamDeserializer deserializer);

}
