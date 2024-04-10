package dev.apres.scaffolding.serde.jackson.smile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;
import javax.inject.Singleton;

import com.google.common.truth.Truth;
import dagger.Component;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.date.DatesModule;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.serde.Deserializer.ByteSerializedInput;
import dev.apres.scaffolding.serde.Deserializer.StreamSerializedInput;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.DefaultJacksonModule;
import dev.apres.scaffolding.serde.jackson.TestJacksonSerdeSupport;
import dev.apres.scaffolding.serde.jackson.smile.SmileModule.Smile;
import dev.apres.scaffolding.test.BaseTest;

class SmileSerdeTest extends BaseTest implements TestJacksonSerdeSupport {

  private static final Map<String, String> MAP = Map.of("k1", "v1", "k2", "v2");

  private Serde smile;

  @BeforeEach
  void beforeEach() throws Exception {
    smile = DaggerSmileSerdeTest_SmileComponent.create().smileSerde();
  }

  @Override
  public Serde serde() {
    return smile;
  }

  @Override
  public Iterable<String> supportedStrings() {
    return List.of(":) smile data");
  }

  @Override
  public String unsupportedString() {
    return ":( sad data";
  }

  @Test
  void testSerializeAsString() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, () -> smile.serialize(Map.of("k1", "v1")).asString());
  }

  @Test
  void testDeserializeFromString() throws Exception {
    Assertions.assertThrows(InvalidArgumentException.class, () -> smile.deserialize(new StringSerializedInput(":)")));
  }

  @Test
  void testBytesSerialization() throws Exception {
    byte[] data = smile.serialize(MAP).asBytes();
    Map<String, String> deserialized = smile.deserialize(new ByteSerializedInput(data));
    Truth.assertThat(deserialized).containsExactlyEntriesIn(MAP);
  }

  @Test
  void testStreamSerialization() throws Exception {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    smile.serialize(MAP).writeTo(IoSuppliers.from(out));
    ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
    Map<String, String> deserialized = smile.deserialize(new StreamSerializedInput(IoSuppliers.from(in)));
    Truth.assertThat(deserialized).containsExactlyEntriesIn(MAP);
  }

  @Singleton
  @Component(
      modules = {
          DefaultJacksonModule.class,
          SmileModule.class,
          DatesModule.class
      }
  )
  interface SmileComponent {

    @Smile
    Serde smileSerde();

  }

}
