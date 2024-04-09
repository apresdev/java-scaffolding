package io.lavyzon.commons.serde.jackson.deserializer;

import java.io.IOException;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.lavyzon.commons.serde.DeserializationContext;
import io.lavyzon.commons.serde.Deserializer.ByteSerializedInput;

@Singleton
/* default */ class ByteDeserializer extends BaseJacksonDeserializer<ByteSerializedInput> implements JacksonBinaryDeserializer<ByteSerializedInput> {

  @Inject
  /* default */ ByteDeserializer() {
    super();
  }

  @Override
  @Nonnull
  public <T> T deserialize(@Nonnull ObjectMapper mapper, @Nonnull ByteSerializedInput input, @Nonnull DeserializationContext context) {
    try {
      return reader(mapper, context).readValue(input.bytes());
    } catch (IOException e) {
      throw fail(input, e);
    }
  }

}
