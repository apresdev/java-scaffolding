package dev.apres.scaffolding.serde.jackson;

import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.core.JsonGenerator.Feature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Spy;

import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.SerdeException;
import dev.apres.scaffolding.serde.SerializationContext;
import dev.apres.scaffolding.serde.jackson.JacksonSerdeTest.TestJacksonSerde;
import dev.apres.scaffolding.test.BaseTest;

class JacksonSerdeMockTest extends BaseTest {

  private Serde serde;
  @Mock
  private JsonMapper.Builder builder;
  @Spy
  private JsonMapper mapper;
  @Mock
  private ObjectWriter writer;

  @BeforeEach
  void beforeEach() throws Exception {
    staticMock(JsonMapper.class).when(JsonMapper::builder).thenReturn(builder);
    when(builder.build()).thenReturn(mapper);
    serde = new TestJacksonSerde(Set.of(), Map.of());

    when(mapper.writerFor(any(JavaType.class))).thenReturn(writer);
  }

  @Test
  void testSerializeToStringMapperException() throws Exception {
    when(writer.withAttribute(eq(SerializationContext.class), any(SerializationContext.class))).thenReturn(writer);
    when(writer.with(Feature.AUTO_CLOSE_TARGET)).thenReturn(writer);
    when(writer.writeValueAsString(any())).thenThrow(new JsonMappingException(null, "error"));
    Assertions.assertThrows(SerdeException.class, () -> serde.serialize("string").asString());
  }

  @Test
  void testSerializeToBytesMapperException() throws Exception {
    when(writer.withAttribute(eq(SerializationContext.class), any(SerializationContext.class))).thenReturn(writer);
    when(writer.with(Feature.AUTO_CLOSE_TARGET)).thenReturn(writer);
    when(writer.writeValueAsBytes(any())).thenThrow(new JsonMappingException(null, "error"));
    Assertions.assertThrows(SerdeException.class, () -> serde.serialize("string").asBytes());
  }

}
