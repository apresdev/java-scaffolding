package dev.apres.scaffolding.serde;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import javax.annotation.Nonnull;

import org.immutables.value.Value.Immutable;

import dev.apres.scaffolding.serde.ContentHandler.ContentContext;
import dev.apres.scaffolding.type.TypeWrapper;

/**
 * Context to control the deserialization behaviour.
 */
@Immutable
public interface DeserializationContext extends ContentContext {

  @Override
  @Nonnull
  DeserializationContext withDateTimeFormatter(@Nonnull DateTimeFormatter dateTimeFormatter);

  @Override
  @Nonnull
  DeserializationContext withTimeZone(@Nonnull ZoneId timeZone);

  /**
   * Creates a default deserialization context deserializing into a generic Java object (primitives, Map or List).
   *
   * @return the context
   */
  @Nonnull
  static DeserializationContext of() {
    return _DeserializationContext.builder().build();
  }

  /**
   * Creates a deserialization context deserializing into the given Java type.
   *
   * @return the context
   */
  @Nonnull
  static DeserializationContext of(@Nonnull TypeWrapper type) {
    return _DeserializationContext.builder().type(type).build();
  }

}
