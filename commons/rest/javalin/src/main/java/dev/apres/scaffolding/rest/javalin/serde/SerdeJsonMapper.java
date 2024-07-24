package dev.apres.scaffolding.rest.javalin.serde;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import io.javalin.config.JavalinConfig;
import io.javalin.json.JsonMapper;

import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.serde.Deserializer.StreamSerializedInput;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.SerializationContext;
import dev.apres.scaffolding.serde.jackson.json.JsonModule.Json;
import dev.apres.scaffolding.type.TypeWrapper;

@Singleton
    /* default */ class SerdeJsonMapper implements JsonMapper {

  private final Serde serde;

  @Inject
    /* default */ SerdeJsonMapper(@Json final Serde serde) {
    super();
    this.serde = serde;
  }

  @Nonnull
  @Override
  public <T> T fromJsonString(@Nonnull final String json, @Nonnull final Type targetType) {
    return serde.deserialize(new StringSerializedInput(json), TypeWrapper.of(targetType));
  }

  @Nonnull
  @Override
  public <T> T fromJsonStream(@Nonnull final InputStream json, @Nonnull final Type targetType) {
    return serde.deserialize(new StreamSerializedInput(IoSuppliers.from(json)), TypeWrapper.of(targetType));
  }

  @Nonnull
  @Override
  public InputStream toJsonStream(@Nonnull final Object obj, @Nonnull final Type type) {
    return new ByteArrayInputStream(
        serde.serialize(
                obj,
                SerializationContext.of().withIncludeEmpty(true)
            )
            .asBytes()
    );
  }

  @Nonnull
  @Override
  public String toJsonString(@Nonnull final Object obj, @Nonnull final Type type) {
    return serde.serialize(
            obj,
            SerializationContext.of().withIncludeEmpty(true)
        )
        .asString();
  }

  @Override
  public void writeToOutputStream(@Nonnull final Stream<?> stream, @Nonnull final OutputStream outputStream) {
    serde.serialize(
            stream.collect(Collectors.toList()),
            SerializationContext.of().withIncludeEmpty(true)
        )
        .writeTo(IoSuppliers.from(outputStream));
  }

  static /* default */ void configure(final JavalinConfig config, final SerdeJsonMapper jsonMapper) {
    config.jsonMapper(jsonMapper);
  }

}
