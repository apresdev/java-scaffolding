package dev.apres.scaffolding.serde;

import java.io.ByteArrayOutputStream;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.io.OutputStreamSupplier;
import dev.apres.scaffolding.serde.Serializer.SerializedOutput;
import dev.apres.scaffolding.test.BaseTest;

// dummy tests for code coverage only
class SerializerTest extends BaseTest {

  private static final String MY_OBJECT_STRING = "my object";
  private static final String SERIALIZED = "java.lang.Object: my object";
  private static final byte[] SERIALIZED_BYTES = SERIALIZED.getBytes(Defaults.DEFAULT_CHARSET);

  private SerializedOutput serialized;

  @BeforeEach
  void beforeEach() throws Exception {
    serialized = new MockSerializer().serialize(new Object() {
      @Override
      public String toString() {
        return MY_OBJECT_STRING;
      }
    });
  }

  @Test
  void testSerializeAsBytes() throws Exception {
    Truth.assertThat(serialized.asBytes()).isEqualTo(SERIALIZED_BYTES);
  }

  @Test
  void testSerializeAsString() throws Exception {
    Truth.assertThat(serialized.asString()).isEqualTo(SERIALIZED);
  }

  @Test
  void testSerializeToStream() throws Exception {
    ByteArrayOutputStream stream = new ByteArrayOutputStream();
    OutputStreamSupplier supplier = IoSuppliers.from(stream);
    serialized.writeTo(supplier);
    Truth.assertThat(stream.toByteArray()).isEqualTo(SERIALIZED_BYTES);
  }

}
