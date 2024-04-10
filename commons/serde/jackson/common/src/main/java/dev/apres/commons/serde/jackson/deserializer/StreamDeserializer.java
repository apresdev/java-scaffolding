package dev.apres.scaffolding.serde.jackson.deserializer;

import java.io.IOException;
import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;

import com.fasterxml.jackson.databind.ObjectMapper;

import dev.apres.scaffolding.io.InputStreamSupplier;
import dev.apres.scaffolding.serde.DeserializationContext;
import dev.apres.scaffolding.serde.Deserializer.StreamSerializedInput;

@Singleton
/* default */ class StreamDeserializer extends BaseJacksonDeserializer<StreamSerializedInput>
    implements JacksonBinaryDeserializer<StreamSerializedInput> {

  @Inject
  /* default */ StreamDeserializer() {
    super();
  }

  @Override
  @Nonnull
  public <T> T deserialize(@Nonnull ObjectMapper mapper, @Nonnull StreamSerializedInput input, @Nonnull DeserializationContext context) {
    try (InputStreamSupplier stream = input.stream()) {
      return reader(mapper, context).readValue(stream.get());
    } catch (IOException e) {
      throw fail(input, e);
    }
  }

}
