package io.lavyzon.commons.serde;

import java.io.ByteArrayInputStream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import io.lavyzon.commons.Defaults;
import io.lavyzon.commons.io.InputStreamSupplier;
import io.lavyzon.commons.io.IoSuppliers;
import io.lavyzon.commons.serde.Deserializer.ByteSerializedInput;
import io.lavyzon.commons.serde.Deserializer.SerializedInput;
import io.lavyzon.commons.serde.Deserializer.StreamSerializedInput;
import io.lavyzon.commons.serde.Deserializer.StringSerializedInput;
import io.lavyzon.commons.serde.MockDeserializer.Deserialized;
import io.lavyzon.commons.test.BaseTest;
import io.lavyzon.commons.type.TypeWrapper;

// dummy tests for code coverage only
class DeserializerTest extends BaseTest {

  private static final String SERIALIZED = "serialized";
  private static final byte[] SERIALIZED_BYTES = SERIALIZED.getBytes(Defaults.DEFAULT_CHARSET);

  @Test
  void testDeserializeBytes() throws Exception {
    SerializedInput input = new ByteSerializedInput(SERIALIZED_BYTES);
    assertDeserialized(new MockDeserializer().deserialize(input));
    Truth.assertThat(input.toString()).isEqualTo("array of bytes of length " + SERIALIZED_BYTES.length);
  }

  @Test
  void testDeserializeString() throws Exception {
    SerializedInput input = new StringSerializedInput(SERIALIZED);
    assertDeserialized(new MockDeserializer().deserialize(input));
    Truth.assertThat(input.toString()).isEqualTo(SERIALIZED);
  }

  @Test
  void testDeserializeStream() throws Exception {
    InputStreamSupplier stream = IoSuppliers.from(new ByteArrayInputStream(SERIALIZED_BYTES) {
      @Override
      public String toString() {
        return "stream";
      }
    });
    SerializedInput input = new StreamSerializedInput(stream);
    assertDeserialized(new MockDeserializer().deserialize(input));
    Truth.assertThat(input.toString()).isEqualTo("stream");
  }

  @Test
  void testDeserializeWithType() throws Exception {
    assertDeserialized(new MockDeserializer().deserialize(new StringSerializedInput(SERIALIZED), Object.class));
  }

  private void assertDeserialized(Deserialized deserialized) {
    Truth.assertThat(deserialized.serialized()).isEqualTo(SERIALIZED);
    Truth.assertThat(deserialized.type()).isEqualTo(TypeWrapper.of(Object.class));
  }

}
