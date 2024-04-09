package io.lavyzon.commons.serde.jackson.smile;

import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.dataformat.smile.databind.SmileMapper;
import com.google.common.net.MediaType;

import io.lavyzon.commons.serde.jackson.JacksonSerde;
import io.lavyzon.commons.serde.jackson.config.JacksonConfigurator;
import io.lavyzon.commons.serde.jackson.deserializer.JacksonBinaryDeserializer;
import io.lavyzon.commons.serde.jackson.serializer.JacksonBinarySerializer;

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
