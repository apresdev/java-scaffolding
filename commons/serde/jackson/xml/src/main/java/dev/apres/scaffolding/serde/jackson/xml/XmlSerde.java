package dev.apres.scaffolding.serde.jackson.xml;

import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.common.net.MediaType;

import dev.apres.scaffolding.serde.jackson.JacksonSerde;
import dev.apres.scaffolding.serde.jackson.config.JacksonConfigurator;
import dev.apres.scaffolding.serde.jackson.deserializer.JacksonDeserializer;

@Singleton
/* default */ class XmlSerde extends JacksonSerde {

  private static final String PREFIX = "<?xml";

  @Inject
  /* default */ XmlSerde(Set<JacksonConfigurator> configurators, Map<Class<?>, JacksonDeserializer<?>> deserializers) {
    super(Set.of(MediaType.XML_UTF_8), Set.of("xml"), XmlMapper.builder(), configurators, deserializers);
  }

  @Nonnull
  @Override
  protected String supportedPrefix() {
    return PREFIX;
  }

}
