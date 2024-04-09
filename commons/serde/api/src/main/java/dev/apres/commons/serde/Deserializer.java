package dev.apres.scaffolding.serde;

import javax.annotation.Nonnull;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

import dev.apres.scaffolding.io.InputStreamSupplier;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.type.TypeWrapper;

/**
 * A deserializer able to read content from a stream, array of bytes, or a string and convert it into a Java Object.
 */
public interface Deserializer extends ContentHandler {

  /**
   * Checks if the {@link SerializedInput} can be deserialized by this deserializer.
   *
   * <p>This is a best effort attempt at peeking at the content and checking if it looks like something the deserializer could read,
   * deserialization may still fail from bad input.
   *
   * @param serialized the serialized object to check
   * @return {@code true} if the deserializer supports the input, {@code false} otherwise
   */
  boolean supports(@Nonnull SerializedInput serialized);

  /**
   * Deserializes the provided input using the given deserializing context.
   *
   * @param serialized the input to deserialize
   * @param context the deserialization context
   * @param <I> the type of the serialized input
   * @param <T> the type of the deserialized java object
   * @return the deserialized Java object
   */
  @Nonnull
  <I extends SerializedInput, T> T deserialize(@Nonnull I serialized, @Nonnull DeserializationContext context);

  /**
   * Deserializes the provided input into the given Java type.
   *
   * @param serialized the input to deserialize
   * @param type the type of object to deserialize into
   * @param <I> the type of the serialized input
   * @param <T> the type of the deserialized java object
   * @return the deserialized Java object
   */
  @Nonnull
  default <I extends SerializedInput, T> T deserialize(@Nonnull I serialized, @Nonnull Class<?> type) {
    return deserialize(serialized, TypeWrapper.of(type));
  }

  /**
   * Deserializes the provided input into the given Java type.
   *
   * @param serialized the input to deserialize
   * @param type the type of object to deserialize into
   * @param <I> the type of the serialized input
   * @param <T> the type of the deserialized java object
   * @return the deserialized Java object
   */
  @Nonnull
  default <I extends SerializedInput, T> T deserialize(@Nonnull I serialized, @Nonnull TypeWrapper type) {
    return deserialize(serialized, DeserializationContext.of(type));
  }

  /**
   * Deserializes the provided input into a generic Java object.
   *
   * @param serialized the input to deserialize
   * @param <I> the type of the serialized input
   * @param <T> the type of the deserialized java object
   * @return the deserialized Java object
   */
  @Nonnull
  default <I extends SerializedInput, T> T deserialize(@Nonnull I serialized) {
    return deserialize(serialized, TypeWrapper.empty());
  }

  /**
   * Marker interface to recognize a serialization input.
   */
  interface SerializedInput {}

  /**
   * {@link SerializedInput} as an array of bytes.
   *
   * @param bytes the array of bytes
   */
  @SuppressFBWarnings(
      value = { "EI_EXPOSE_REP", "EI_EXPOSE_REP2" },
      justification = "Expected behaviour here, the client can modify the array at will, it is not used here"
  )
  record ByteSerializedInput(@Nonnull byte[] bytes) implements SerializedInput {

    @Override
    public String toString() {
      return Messages.format("array of bytes of length {}", bytes.length);
    }

  }

  /**
   * {@link SerializedInput} as a string.
   *
   * @param string the serialized string
   */
  record StringSerializedInput(@Nonnull String string) implements SerializedInput {

    @Override
    public String toString() {
      return string;
    }

  }

  /**
   * {@link SerializedInput} as a data stream.
   *
   * @param stream the stream
   */
  record StreamSerializedInput(@Nonnull InputStreamSupplier stream) implements SerializedInput {

    @Override
    public String toString() {
      return stream.toString();
    }

  }

}
