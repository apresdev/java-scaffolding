package dev.apres.commons.serde.jackson.serializer;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.ObjectMapper;

import dev.apres.commons.serde.SerializationContext;
import dev.apres.commons.serde.Serializer.SerializedOutput;
import dev.apres.commons.serde.jackson.serializer.JacksonSerializedOutput.JacksonBinarySerializedOutput;

/**
 * A binary serializer that doesn't support string output.
 */
public interface JacksonBinarySerializer extends JacksonSerializer {

  @Nonnull
  @Override
  default SerializedOutput serializedOutput(@Nonnull Object object, @Nonnull SerializationContext context, @Nonnull ObjectMapper mapper) {
    return new JacksonBinarySerializedOutput(object, context, mapper);
  }

}
