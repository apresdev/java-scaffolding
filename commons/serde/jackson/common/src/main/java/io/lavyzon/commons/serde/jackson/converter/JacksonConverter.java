package io.lavyzon.commons.serde.jackson.converter;

import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

import io.lavyzon.commons.serde.Converter;
import io.lavyzon.commons.serde.DeserializationContext;
import io.lavyzon.commons.serde.SerializationContext;
import io.lavyzon.commons.serde.jackson.BaseJacksonMapper;
import io.lavyzon.commons.serde.jackson.JacksonHelper;
import io.lavyzon.commons.serde.jackson.config.JacksonConfigurator;
import io.lavyzon.commons.type.TypeWrapper;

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
