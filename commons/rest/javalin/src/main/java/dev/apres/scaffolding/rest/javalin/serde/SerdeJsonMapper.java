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
import dev.apres.scaffolding.serde.jackson.json.JsonModule.Json;
import dev.apres.scaffolding.type.TypeWrapper;

@Singleton
/* default */ class SerdeJsonMapper implements JsonMapper {

  private final Serde serde;

  @Inject
  /* default */ SerdeJsonMapper(@Json Serde serde) {
    super();
    this.serde = serde;
  }

  @Nonnull
  @Override
  public <T> T fromJsonString(@Nonnull String json, @Nonnull Type targetType) {
    return serde.deserialize(new StringSerializedInput(json), TypeWrapper.of(targetType));
  }

  @Nonnull
  @Override
  public <T> T fromJsonStream(@Nonnull InputStream json, @Nonnull Type targetType) {
    return serde.deserialize(new StreamSerializedInput(IoSuppliers.from(json)), TypeWrapper.of(targetType));
  }

  @Nonnull
  @Override
  public InputStream toJsonStream(@Nonnull Object obj, @Nonnull Type type) {
    return new ByteArrayInputStream(serde.serialize(obj).asBytes());
  }

  @Nonnull
  @Override
  public String toJsonString(@Nonnull Object obj, @Nonnull Type type) {
    return serde.serialize(obj).asString();
  }

  @Override
  public void writeToOutputStream(@Nonnull Stream<?> stream, @Nonnull OutputStream outputStream) {
    serde.serialize(stream.collect(Collectors.toList())).writeTo(IoSuppliers.from(outputStream));
  }

  /* default */ static void configure(JavalinConfig config, SerdeJsonMapper jsonMapper) {
    config.jsonMapper(jsonMapper);
  }

}
