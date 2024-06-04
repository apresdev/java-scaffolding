package dev.apres.scaffolding.serde.jackson.deserializer;

import javax.annotation.Nonnull;
import javax.xml.stream.Location;
import javax.xml.stream.XMLStreamException;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.message.UserMessage;
import dev.apres.scaffolding.serde.DeserializationContext;
import dev.apres.scaffolding.serde.Deserializer.SerializedInput;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.SerdeException;
import dev.apres.scaffolding.test.BaseTest;

class BaseJacksonDeserializerTest extends BaseTest {

  private BaseJacksonDeserializer<?> deserializer;

  @BeforeEach
  void beforeEach() throws Exception {
    deserializer = new BaseJacksonDeserializer<>() {
      @Nonnull
      @Override
      public <T> T deserialize(@Nonnull ObjectMapper mapper, @Nonnull SerializedInput input, @Nonnull DeserializationContext context) {
        return null;
      }
    };
  }

  @Test
  void testXmlLocation() throws Exception {
    XMLStreamException xmlEx = new XMLStreamException("xml error", new Location() {
      @Override
      public int getLineNumber() {
        return 12;
      }

      @Override
      public int getColumnNumber() {
        return 34;
      }

      @Override
      public int getCharacterOffset() {
        return 0;
      }

      @Override
      public String getPublicId() {
        return null;
      }

      @Override
      public String getSystemId() {
        return null;
      }
    });
    JsonParseException ex = new JsonParseException(null, "error", xmlEx);
    SerdeException serdeEx = deserializer.fail(new StringSerializedInput("bad"), ex);
    Truth.assertThat(serdeEx)
        .hasMessageThat()
        .isEqualTo("Error deserializing bad");
    Truth.assertThat(serdeEx.message()).isInstanceOf(UserMessage.class);
    Truth.assertThat(serdeEx.message().message()).isEqualTo("error at line: 12, column: 34");
  }

  @Test
  void testNoLocation() throws Exception {
    JsonParseException ex = new JsonParseException("error");
    SerdeException serdeEx = deserializer.fail(new StringSerializedInput("bad"), ex);
    Truth.assertThat(serdeEx)
        .hasMessageThat()
        .isEqualTo("Error deserializing bad");
    Truth.assertThat(serdeEx.message()).isInstanceOf(UserMessage.class);
    Truth.assertThat(serdeEx.message().message()).isEqualTo("error at line: 1, column: 1");
  }

  @Test
  void testNoOriginalMessage() throws Exception {
    JsonProcessingException ex = new JsonMappingException(() -> {}, null);
    SerdeException serdeEx = deserializer.fail(new StringSerializedInput("bad"), ex);
    Truth.assertThat(serdeEx)
        .hasMessageThat()
        .isEqualTo("Error deserializing bad");
    Truth.assertThat(serdeEx.message()).isInstanceOf(UserMessage.class);
    Truth.assertThat(serdeEx.message().message()).isEqualTo("N/A");
  }

}
