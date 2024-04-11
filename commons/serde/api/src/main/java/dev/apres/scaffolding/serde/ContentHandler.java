package dev.apres.scaffolding.serde;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

import com.google.common.net.MediaType;

import dev.apres.scaffolding.date.Dates;
import dev.apres.scaffolding.type.TypeWrapper;

/**
 * Shared behaviour for {@link Serializer} and {@link Deserializer}.
 */
public interface ContentHandler {

  /**
   * The default media-type produced.
   *
   * @return the default media-type
   */
  @Nonnull
  MediaType defaultMediaType();

  /**
   * The list of supported media-types to consume.
   *
   * @return the supported media-types
   */
  @Nonnull
  Set<MediaType> supportedMediaTypes();

  /**
   * The default file extension.
   *
   * @return the default file extension
   */
  @Nonnull
  String defaultFileExtension();

  /**
   * The list of supported file extensions to consume.
   *
   * @return the supported file extensions
   */
  @Nonnull
  Set<String> supportedFileExtensions();

  /**
   * Shared serialization and deserialization context controlling the (de)serialization behaviour.
   */
  interface ContentContext {

    /**
     * Updates the date and time formatter to use, {@link Dates#DEFAULT_FORMATTER} by default.
     *
     * <p>Not that modifying the formatter will only impact serialization of {@link java.time.ZonedDateTime} dates. All other types of
     * {@link  java.time.temporal.Temporal} in the {@code java.time} package will still use the default formatter configured.
     *
     * @param dateTimeFormatter the date and time formatter
     * @return the updated context
     */
    @CheckReturnValue
    @Nonnull
    ContentContext withDateTimeFormatter(@Nonnull DateTimeFormatter dateTimeFormatter);

    /**
     * Updates the time zone to use when serializing, {@link Dates#DEFAULT_TIME_ZONE} by default.
     *
     * <p>Not that modifying the time zone will only impact serialization of {@link java.time.ZonedDateTime} dates. All other types of
     * {@link  java.time.temporal.Temporal} in the {@code java.time} package will still use the default time zone configured.
     *
     * @param timeZone the time zone
     * @return the updated context
     */
    @CheckReturnValue
    @Nonnull
    ContentContext withTimeZone(@Nonnull ZoneId timeZone);

    /**
     * The type of object serialized or to deserialize into.
     *
     * <p>Note that this is primarily used for deserialization and the default value is most of the time enough when serializing. This is only
     * needed for serialization when using a parameterized type (like a {@link java.util.Map}) where the keys or values are implementations of
     * interfaces that can be of different type and need to include a type parameter to be able to deserialize them into the proper type.
     *
     * <p>For deserialization, it is always required, unless the default generic objects used for deserialization are good enough:
     * <ul>
     *   <li>A simple primitive type: {@code string}, {@code int}, {@code boolean}...</li>
     *   <li>A hash map for objects, where the values are primitives, lists or maps</li>
     *   <li>A list where the values are primitives, lists or maps</li>
     * </ul>
     *
     * @return the type of objects to serialize of deserialize.
     */
    @Nonnull
    default TypeWrapper type() {
      return TypeWrapper.empty();
    }

    /**
     * The date and time formatter to use for dates or timestamps {@link Dates#DEFAULT_FORMATTER} by default.
     *
     * @return the formatter
     */
    @Nonnull
    default DateTimeFormatter dateTimeFormatter() {
      return Dates.DEFAULT_FORMATTER;
    }

    /**
     * The time zone to use when serializing dates or timestamps, {@link Dates#DEFAULT_TIME_ZONE} by default.
     *
     * @return the time zone
     */
    @Nonnull
    default ZoneId timeZone() {
      return Dates.DEFAULT_TIME_ZONE;
    }

  }

}
