package dev.apres.scaffolding.serde;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

import org.immutables.value.Value.Immutable;

import dev.apres.scaffolding.serde.ContentHandler.ContentContext;
import dev.apres.scaffolding.type.TypeWrapper;

/**
 * Context controlling the serialization behaviour.
 */
@Immutable
public interface SerializationContext extends ContentContext {

  /**
   * Updates the inclusions of {@code null} values in the serialized output.
   *
   * <p>By default {@code null} or empty values (empty optionals, empty lists, empty maps, empty strings, ...) are ignored.
   *
   * @param includeNulls {@code true} to include {@code null} and empty values in the serialized output, {@code false} otherwise
   * @return the updated context
   */
  @CheckReturnValue
  @Nonnull
  SerializationContext withIncludeNulls(boolean includeNulls);

  /**
   * Updates the inclusions of empty values in the serialized output.
   *
   * <p>By default {@code null} or empty values (empty optionals, empty lists, empty maps, empty strings, ...) are ignored.
   *
   * @param includeEmpty {@code true} to include empty values in the serialized output, {@code false} otherwise
   * @return the updated context
   */
  @CheckReturnValue
  @Nonnull
  SerializationContext withIncludeEmpty(boolean includeEmpty);

  /**
   * Prettifies the serialized output for human consumption, disabled by default.
   *
   * @param pretty {@code true} to prettify the output, {@code false} otherwise.
   * @return the updated context
   */
  @CheckReturnValue
  @Nonnull
  SerializationContext withPretty(boolean pretty);

  /**
   * Defines if the stream used to write the serialized context should be closed or not.
   *
   * @param closeStream {@code true} (default) to close the stream after serialization, {@code false} to leave it open
   * @return the update context
   */
  @CheckReturnValue
  @Nonnull
  SerializationContext withCloseStream(boolean closeStream);

  @Override
  @Nonnull
  SerializationContext withDateTimeFormatter(@Nonnull DateTimeFormatter dateTimeFormatter);

  @Override
  @Nonnull
  SerializationContext withTimeZone(@Nonnull ZoneId timeZone);

  /**
   * Defines whether {@code null} and empty values (empty optionals, empty lists, empty maps, empty strings, ...) are included in the serialized
   * output or not. By default, they are not included.
   *
   * @return {@code true} if {@code null} and empty values are included in the serialized output, {@code false} otherwise
   */
  default boolean includeNulls() {
    return false;
  }

  /**
   * Defines whether empty values (empty optionals, empty lists, empty maps, empty strings, ...) are included in the serialized output or not. By
   * default, they are not included.
   *
   * @return {@code true} if empty values are included in the serialized output, {@code false} otherwise
   */
  default boolean includeEmpty() {
    return false;
  }

  /**
   * Defines whether the serialized output is prettified, disabled by default.
   *
   * @return {@code true} if the output is prettified, {@code false} otherwise
   */
  default boolean pretty() {
    return false;
  }

  /**
   * Defines if the stream used to write the serialized context should be closed or not. By default, the stream is closed after serialization.
   *
   * @return {@code true} if the stream will be closed after serialization, {@code false} if it will be left open
   */
  default boolean closeStream() {
    return true;
  }

  /**
   * Creates a default serialization context.
   *
   * @return the context
   */
  @Nonnull
  static SerializationContext of() {
    return _SerializationContext.builder().build();
  }

  /**
   * Creates a default serialization context for the provided type of Java objects.
   *
   * <p>Note that specifying the type of objects is most of the time not required, and could even result in unexpected behaviours. Only use this
   * if you know what you're doing, or don't get the expected serialized output. See {@link ContentContext#type()}
   *
   * @param type the type of object to serialize
   * @return the context
   */
  @Nonnull
  static SerializationContext of(@Nonnull final TypeWrapper type) {
    return _SerializationContext.builder().type(type).build();
  }

}
