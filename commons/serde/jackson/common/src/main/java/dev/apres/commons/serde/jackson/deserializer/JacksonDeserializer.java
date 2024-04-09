package dev.apres.scaffolding.serde.jackson.deserializer;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.ObjectMapper;

import dev.apres.scaffolding.serde.DeserializationContext;
import dev.apres.scaffolding.serde.Deserializer.SerializedInput;

/**
 * Deserializer for a given {@link dev.apres.scaffolding.serde.Deserializer.SerializedInput}.
 *
 * @param <I> the type of the serialized input
 */
public interface JacksonDeserializer<I extends SerializedInput> {

  /**
   * Deserializes the input using the given object mapper and the deserialization context.
   *
   * @param mapper the object mapper to use for deserialization
   * @param input the input to deserialize
   * @param context the deserialization context
   * @param <T> the type of the deserialized object
   * @return the deserialized object
   */
  @Nonnull
  <T> T deserialize(@Nonnull ObjectMapper mapper, @Nonnull I input, @Nonnull DeserializationContext context);

}
