package dev.apres.scaffolding.serde.jackson.serializer;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.ObjectMapper;

import dev.apres.scaffolding.serde.SerializationContext;
import dev.apres.scaffolding.serde.Serializer.SerializedOutput;

/**
 * Jackson serializer producing a {@link SerializedOutput} using the given {@link ObjectMapper}.
 */
public interface JacksonSerializer {

  /**
   * Produces the serialized output using the provided {@link ObjectMapper} and {@link SerializationContext}.
   *
   * @param object the object to serialize
   * @param context the serialization context
   * @param mapper the object mapper
   * @return the serialized output
   */
  @Nonnull
  default SerializedOutput serializedOutput(@Nonnull Object object, @Nonnull SerializationContext context, @Nonnull ObjectMapper mapper) {
    return new JacksonSerializedOutput(object, context, mapperFor(mapper, context));
  }

  /**
   * Hook to modify the configuration of the mapper based on the serialization context, for logic that is specific to the implementation. Common logic
   * will be taken care of by the base class.
   *
   * @param mapper the mapper to configure
   * @param context the serialization context
   * @return the configured mapper
   */
  default ObjectMapper mapperFor(ObjectMapper mapper, SerializationContext context) {
    return mapper;
  }

}
