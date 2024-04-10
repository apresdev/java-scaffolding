package dev.apres.scaffolding.serde;

import java.io.IOException;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.io.OutputStreamSupplier;
import dev.apres.scaffolding.message.SimpleMessage;

class MockSerializer extends MockContentHandler implements Serializer {

  @Nonnull
  @Override
  public SerializedOutput serialize(@Nonnull Object object, @Nonnull SerializationContext context) {
    return new SerializedOutput() {
      @Override
      public byte[] asBytes() {
        return asString().getBytes(Defaults.DEFAULT_CHARSET);
      }

      @Override
      public String asString() {
        return context.type() + ": " + object;
      }

      @Override
      public void writeTo(OutputStreamSupplier stream) {
        try {
          stream.write(asBytes());
        } catch (IOException e) {
          throw new SerdeException(SimpleMessage.of("Error writing to stream"), e);
        }
      }
    };
  }

}
