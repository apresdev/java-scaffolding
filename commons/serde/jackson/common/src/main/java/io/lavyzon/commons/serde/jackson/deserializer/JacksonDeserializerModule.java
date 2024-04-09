package io.lavyzon.commons.serde.jackson.deserializer;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.ClassKey;
import dagger.multibindings.IntoMap;

import io.lavyzon.commons.serde.Deserializer.ByteSerializedInput;
import io.lavyzon.commons.serde.Deserializer.StreamSerializedInput;
import io.lavyzon.commons.serde.Deserializer.StringSerializedInput;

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
