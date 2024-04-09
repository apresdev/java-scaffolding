package dev.apres.scaffolding.serde;

import javax.annotation.Nonnull;

import dev.apres.scaffolding.io.OutputStreamSupplier;

/**
 * A serializer able to write a Java object into an array of bytes, a string or append the serialized to a data stream.
 */
public interface Serializer extends ContentHandler {

  /**
   * Serializes the provided object using the given serialization context.
   *
   * <p>Implementations may vary, but in general serialization will only happen once a method in {@link SerializedOutput} is invoked.
   *
   * @param object the object to serialize
   * @param context the serialization context
   * @return the serialized output
   */
  @Nonnull
  SerializedOutput serialize(@Nonnull Object object, @Nonnull SerializationContext context);

  /**
   * Serializes the provided object using the given serialization context.
   *
   * <p>Implementations may vary, but in general serialization will only happen once a method in {@link SerializedOutput} is invoked.
   *
   * @param object the object to serialize
   * @return the serialized output
   */
  @Nonnull
  default SerializedOutput serialize(@Nonnull Object object) {
    return serialize(object, SerializationContext.of());
  }

  /**
   * A serialized output that can be provided as an array of bytes, a string, or written to a data stream.
   */
  interface SerializedOutput {

    /**
     * Provides the serialized content as an array of bytes.
     *
     * @return the array of bytes representing the serialized object
     */
    @Nonnull
    byte[] asBytes();

    /**
     * Provides the serialized content as a string.
     *
     * @return the string representing the serialized object
     */
    @Nonnull
    String asString();

    /**
     * Writes the serialized object to the provided stream.
     *
     * @param stream the stream to write to
     */
    void writeTo(@Nonnull OutputStreamSupplier stream);

  }

}
