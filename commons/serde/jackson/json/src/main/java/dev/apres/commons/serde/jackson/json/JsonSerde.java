package dev.apres.scaffolding.serde.jackson.json;

import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.google.common.net.MediaType;

import dev.apres.scaffolding.serde.jackson.JacksonSerde;
import dev.apres.scaffolding.serde.jackson.config.JacksonConfigurator;
import dev.apres.scaffolding.serde.jackson.deserializer.JacksonDeserializer;

@Singleton
/* default */ class JsonSerde extends JacksonSerde {

  private static final List<String> SUPPORTED_PREFIXES = List.of("{", "[", "\"");

  @Inject
  /* default */ JsonSerde(Set<JacksonConfigurator> configurators, Map<Class<?>, JacksonDeserializer<?>> deserializers) {
    super(Set.of(MediaType.JSON_UTF_8), Set.of("json"), JsonMapper.builder(), configurators, deserializers);
  }

  @Override
  public boolean supports(@Nonnull SerializedInput serialized) {
    for (String prefix : SUPPORTED_PREFIXES) {
      if (supports(serialized, prefix)) {
        return true;
      }
    }
    return false;
  }

}
