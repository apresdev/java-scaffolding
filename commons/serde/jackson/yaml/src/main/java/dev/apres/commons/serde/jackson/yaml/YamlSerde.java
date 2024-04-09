package dev.apres.scaffolding.serde.jackson.yaml;

import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator.Feature;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import com.google.common.net.MediaType;

import dev.apres.scaffolding.serde.SerializationContext;
import dev.apres.scaffolding.serde.jackson.JacksonSerde;
import dev.apres.scaffolding.serde.jackson.config.JacksonConfigurator;
import dev.apres.scaffolding.serde.jackson.deserializer.JacksonDeserializer;

@Singleton
/* default */ class YamlSerde extends JacksonSerde {

  private static final MediaType APPLICATION_YAML = MediaType.parse("application/yaml");
  private static final MediaType TET_YAML = MediaType.parse("text/yaml");
  private static final MediaType APPLICATION_YML = MediaType.parse("application/yml");
  private static final MediaType TET_YML = MediaType.parse("text/yml");
  private static final String PREFIX = "---";

  @Inject
  /* default */ YamlSerde(Set<JacksonConfigurator> configurators, Map<Class<?>, JacksonDeserializer<?>> deserializers) {
    super(Set.of(APPLICATION_YAML, TET_YAML, APPLICATION_YML, TET_YML), Set.of("yaml", "yml"), YAMLMapper.builder(), configurators, deserializers);
  }

  @Override
  public ObjectMapper mapperFor(ObjectMapper mapper, SerializationContext context) {
    if (context.pretty()) {
      ObjectMapper copy = mapper.copy();
      copy.setConfig(mapper.getSerializationConfig()
                         .with(Feature.MINIMIZE_QUOTES)
                         .with(Feature.INDENT_ARRAYS));
      return super.mapperFor(copy, context);
    }
    return super.mapperFor(mapper, context);
  }

  @Override
  protected String supportedPrefix() {
    return PREFIX;
  }

}
