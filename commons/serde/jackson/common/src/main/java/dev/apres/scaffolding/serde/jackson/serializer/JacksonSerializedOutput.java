package dev.apres.scaffolding.serde.jackson.serializer;

import java.io.IOException;
import javax.annotation.Nonnull;

import com.fasterxml.jackson.core.JsonGenerator.Feature;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;

import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.io.OutputStreamSupplier;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.serde.SerdeException;
import dev.apres.scaffolding.serde.SerializationContext;
import dev.apres.scaffolding.serde.Serializer.SerializedOutput;
import dev.apres.scaffolding.serde.jackson.JacksonHelper;

/* default */ class JacksonSerializedOutput extends JacksonHelper implements SerializedOutput {

  private static final String ERROR_CODE = "serde_002";

  private final Object toSerialize;
  private final ObjectWriter writer;

  /* default */ JacksonSerializedOutput(Object toSerialize, SerializationContext context, ObjectMapper mapper) {
    super();
    this.toSerialize = toSerialize;
    ObjectWriter tmpWriter = configure(mapper, context)
        .writerFor(convert(mapper, context.type()))
        .withAttribute(SerializationContext.class, context);
    if (!context.closeStream()) {
      tmpWriter = tmpWriter.without(Feature.AUTO_CLOSE_TARGET);
    }
    if (context.pretty()) {
      tmpWriter = tmpWriter.with(SerializationFeature.INDENT_OUTPUT);
    }

    this.writer = tmpWriter;
  }

  @Override
  @Nonnull
  public byte[] asBytes() {
    try {
      return writer.writeValueAsBytes(toSerialize);
    } catch (JsonProcessingException e) {
      throw fail(e);
    }
  }

  @Override
  @Nonnull
  public String asString() {
    try {
      return writer.writeValueAsString(toSerialize);
    } catch (JsonProcessingException e) {
      throw fail(e);
    }
  }

  @Override
  public void writeTo(@Nonnull OutputStreamSupplier stream) {
    try {
      writer.writeValue(stream.get(), toSerialize);
    } catch (IOException e) {
      throw fail(e);
    }
  }

  private SerdeException fail(IOException cause) {
    return new SerdeException(
        UserMessage.of(
            ERROR_CODE,
            SimpleMessage.of("Error serializing {}", toSerialize),
            cause instanceof JsonProcessingException jsonEx ? jsonEx.getOriginalMessage() : cause.getMessage()
        ),
        cause
    );
  }

  /* default */ static class JacksonBinarySerializedOutput extends JacksonSerializedOutput {

    /* default */ JacksonBinarySerializedOutput(Object toSerialize, SerializationContext context, ObjectMapper mapper) {
      super(toSerialize, context, mapper);
    }

    @Override
    public String asString() {
      throw new UnsupportedBranchException("Binary serializer can't produce a string output");
    }

  }

}
