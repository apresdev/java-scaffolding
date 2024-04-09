package io.lavyzon.commons.serde.jackson.deserializer;

import java.util.function.Supplier;

import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.google.re2j.Pattern;

import io.lavyzon.commons.message.Message;
import io.lavyzon.commons.message.SimpleMessage;
import io.lavyzon.commons.message.UserMessage;
import io.lavyzon.commons.serde.DeserializationContext;
import io.lavyzon.commons.serde.Deserializer.SerializedInput;
import io.lavyzon.commons.serde.SerdeException;
import io.lavyzon.commons.serde.jackson.JacksonHelper;

/* default */ abstract class BaseJacksonDeserializer<I extends SerializedInput> extends JacksonHelper implements JacksonDeserializer<I> {

  private static final String ERROR_CODE = "serde_001";
  private static final Pattern IO_EXCEPTION = Pattern.compile("java.io.IOException: ");
  private static final String EMPTY_STRING = "";

  /* default */ ObjectReader reader(ObjectMapper mapper, DeserializationContext context) {
    return mapper.readerFor(convert(mapper, context.type()))
        .withAttribute(DeserializationContext.class, context);
  }

  /* default */ SerdeException fail(SerializedInput input, Exception cause) {
    return new SerdeException(
        UserMessage.of(
            ERROR_CODE,
            SimpleMessage.of("Error deserializing {}", input),
            reason(cause)
        ),
        cause
    );
  }

  private Message reason(Throwable error) {
    if (error instanceof JsonParseException parseEx) {
      JsonLocation location = parseEx.getLocation();
      return SimpleMessage.of(
          "{} at line: {}, column: {}",
          (Supplier<?>) () -> IO_EXCEPTION.matcher(parseEx.getOriginalMessage()).replaceAll(EMPTY_STRING),
          (Supplier<?>) location::getLineNr,
          (Supplier<?>) location::getColumnNr
      );
    }
    if (error instanceof JsonProcessingException jsonEx) {
      return SimpleMessage.of(jsonEx.getOriginalMessage());
    }
    return SimpleMessage.of(error.getMessage());
  }

}
