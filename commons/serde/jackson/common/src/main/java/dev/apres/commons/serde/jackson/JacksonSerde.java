package dev.apres.scaffolding.serde.jackson;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.cfg.MapperBuilder;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import com.google.common.net.MediaType;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.registry.ClassRegistry;
import dev.apres.scaffolding.registry.ConcurrentClassRegistry;
import dev.apres.scaffolding.serde.DeserializationContext;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.SerializationContext;
import dev.apres.scaffolding.serde.jackson.config.JacksonConfigurator;
import dev.apres.scaffolding.serde.jackson.deserializer.JacksonDeserializer;
import dev.apres.scaffolding.serde.jackson.serializer.JacksonSerializer;
import dev.apres.scaffolding.util.Check;

/**
 * Base Jackson serde class that can be extended to support different media type (JSON, YAML, XML, ...).
 *
 * <p>Subclasses, should simply need to provide the supported media types, file extensions and the object mapper builder to use.
 */
public abstract class JacksonSerde extends BaseJacksonMapper implements Serde, JacksonSerializer {

  private static final String EMPTY_STRING = "";

  private final ClassRegistry<JacksonDeserializer<?>> deserializers = new ConcurrentClassRegistry<>("Jackson deserializers");
  private final MediaType defaultMediaType;
  private final Set<MediaType> supportedMediaTypes;
  private final String defaultFileExtension;
  private final Set<String> supportedFileExtensions;

  protected JacksonSerde(
      @Nonnull Iterable<MediaType> supportedMediaTypes,
      @Nonnull Iterable<String> supportedFileExtensions,
      @Nonnull MapperBuilder<?, ?> builder,
      @Nonnull Iterable<? extends JacksonConfigurator> configurators,
      @Nonnull Map<Class<?>, ? extends JacksonDeserializer<?>> deserializers
  ) {
    super(builder, configurators);
    Check.that(!Iterables.isEmpty(supportedMediaTypes))
        .otherwise(() -> SimpleMessage.of("Serde should define at least one supported media type"));
    Check.that(!Iterables.isEmpty(supportedFileExtensions))
        .otherwise(() -> SimpleMessage.of("Serde should define at least one supported file extension"));
    this.supportedMediaTypes = ImmutableSet.copyOf(supportedMediaTypes);
    this.defaultMediaType = Iterables.get(supportedMediaTypes, 0);
    this.supportedFileExtensions = ImmutableSet.copyOf(supportedFileExtensions);
    this.defaultFileExtension = Iterables.get(supportedFileExtensions, 0);

    this.deserializers.registerAll(deserializers);
  }

  @Nonnull
  @Override
  public MediaType defaultMediaType() {
    return defaultMediaType;
  }

  @Nonnull
  @Override
  public Set<MediaType> supportedMediaTypes() {
    return supportedMediaTypes;
  }

  @Nonnull
  @Override
  public String defaultFileExtension() {
    return defaultFileExtension;
  }

  @Nonnull
  @Override
  public Set<String> supportedFileExtensions() {
    return supportedFileExtensions;
  }

  @Override
  @SuppressWarnings("PMD.CloseResource")
  public boolean supports(@Nonnull SerializedInput serialized) {
    return supports(serialized, supportedPrefix());
  }

  @Nonnull
  @Override
  public <I extends SerializedInput, T> T deserialize(@Nonnull I serialized, @Nonnull DeserializationContext context) {
    @SuppressWarnings("unchecked") JacksonDeserializer<I> deserializer = (JacksonDeserializer<I>) deserializers.find(serialized);
    return deserializer.deserialize(mapper(), serialized, context);
  }

  @Nonnull
  @Override
  public SerializedOutput serialize(@Nonnull Object object, @Nonnull SerializationContext context) {
    return serializedOutput(object, context, mapper());
  }

  @Nonnull
  protected String supportedPrefix() {
    return EMPTY_STRING;
  }

  @SuppressWarnings("PMD.CloseResource")
  protected boolean supports(@Nonnull SerializedInput serialized, @Nonnull String stringPrefix) {
    if (serialized instanceof StringSerializedInput string && stringPrefix.length() > 0) {
      return string.string().startsWith(stringPrefix);
    }
    byte[] bytesPrefix = stringPrefix.getBytes(Defaults.DEFAULT_CHARSET);
    if (serialized instanceof ByteSerializedInput bytes && bytesPrefix.length > 0) {
      return matchesPrefix(bytes.bytes(), bytesPrefix);
    }
    if (serialized instanceof StreamSerializedInput input && input.stream().get().markSupported() && bytesPrefix.length > 0) {
      byte[] prefix = new byte[bytesPrefix.length];
      InputStream stream = input.stream().get();
      try {
        stream.mark(prefix.length);
        stream.read(prefix);
        stream.reset();
        return matchesPrefix(prefix, bytesPrefix);
      } catch (IOException e) {
        log().debug("Error peeking at stream to deserialize", e);
      }
    }
    return false;
  }

  private boolean matchesPrefix(byte[] bytes, byte[] prefix) {
    for (int i = 0; i < prefix.length; i++) {
      if (bytes[i] != prefix[i]) {
        return false;
      }
    }
    return true;
  }

}
