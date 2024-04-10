package dev.apres.scaffolding.serde;

import java.io.IOException;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.type.TypeWrapper;

class MockDeserializer extends MockContentHandler implements Deserializer {

  @Override
  public boolean supports(@Nonnull SerializedInput serialized) {
    return true;
  }

  @SuppressWarnings("unchecked")
  @Nonnull
  @Override
  public <I extends SerializedInput, T> T deserialize(@Nonnull I serialized, @Nonnull DeserializationContext context) {
    if (serialized instanceof ByteSerializedInput bytes) {
      return (T) new Deserialized(new String(bytes.bytes(), Defaults.DEFAULT_CHARSET), context.type());
    } else if (serialized instanceof StringSerializedInput string) {
      return (T) new Deserialized(string.string(), context.type());
    } else if (serialized instanceof StreamSerializedInput stream) {
      try {
        return (T) new Deserialized(stream.stream().readAsString(), context.type());
      } catch (IOException e) {
        throw new SerdeException(SimpleMessage.of("Error reading from stream"), e);
      }
    } else {
      throw new UnsupportedBranchException(SimpleMessage.of("Unsupported serialized input", serialized));
    }
  }

  record Deserialized(String serialized, TypeWrapper type) {}

}
