package dev.apres.scaffolding.serde.jackson.deserializer;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import dev.apres.scaffolding.serde.DeserializationContext;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;

@Singleton
/* default */ class StringDeserializer extends BaseJacksonDeserializer<StringSerializedInput> {

  @Inject
  /* default */ StringDeserializer() {
    super();
  }

  @Override
  @Nonnull
  public <T> T deserialize(@Nonnull ObjectMapper mapper, @Nonnull StringSerializedInput input, @Nonnull DeserializationContext context) {
    try {
      return reader(mapper, context).readValue(input.string());
    } catch (JsonProcessingException e) {
      throw fail(input, e);
    }
  }

}
