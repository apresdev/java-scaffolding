package dev.apres.scaffolding.serde.jackson.converter;

import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

import dev.apres.scaffolding.serde.Converter;
import dev.apres.scaffolding.serde.DeserializationContext;
import dev.apres.scaffolding.serde.SerializationContext;
import dev.apres.scaffolding.serde.jackson.BaseJacksonMapper;
import dev.apres.scaffolding.serde.jackson.JacksonHelper;
import dev.apres.scaffolding.serde.jackson.config.JacksonConfigurator;
import dev.apres.scaffolding.type.TypeWrapper;

@Singleton
/* default */ class JacksonConverter extends BaseJacksonMapper implements Converter {

  @Inject
  /* default */ JacksonConverter(@Nonnull Set<JacksonConfigurator> configurators) {
    super(JsonMapper.builder(), configurators);
  }

  @Nonnull
  @Override
  public <O> O convert(@Nonnull Object source, @Nonnull TypeWrapper target) {
    ObjectMapper mapper = mapper().copy();
    mapper.setConfig(mapper.getDeserializationConfig().withAttribute(DeserializationContext.class, DeserializationContext.of(target)));
    mapper.setConfig(mapper.getSerializationConfig().withAttribute(SerializationContext.class, SerializationContext.of()));
    return mapper.convertValue(source, JacksonHelper.convert(mapper.getTypeFactory(), target));
  }

}
