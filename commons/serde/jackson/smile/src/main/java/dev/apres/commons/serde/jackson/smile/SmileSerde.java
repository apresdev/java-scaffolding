package dev.apres.scaffolding.serde.jackson.smile;

import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.dataformat.smile.databind.SmileMapper;
import com.google.common.net.MediaType;

import dev.apres.scaffolding.serde.jackson.JacksonSerde;
import dev.apres.scaffolding.serde.jackson.config.JacksonConfigurator;
import dev.apres.scaffolding.serde.jackson.deserializer.JacksonBinaryDeserializer;
import dev.apres.scaffolding.serde.jackson.serializer.JacksonBinarySerializer;

@Singleton
/* default */ class SmileSerde extends JacksonSerde implements JacksonBinarySerializer {

  private static final String PREFIX = ":)";

  @Inject
  /* default */ SmileSerde(Set<JacksonConfigurator> configurators, Map<Class<?>, JacksonBinaryDeserializer<?>> deserializers) {
    super(Set.of(MediaType.parse("application/smile")), Set.of("smile"), SmileMapper.builder(), configurators, deserializers);
  }

  @Override
  protected String supportedPrefix() {
    return PREFIX;
  }

}
