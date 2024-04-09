package dev.apres.scaffolding.model.test;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.SerdeException;
import dev.apres.scaffolding.test.BaseTest;

class MyModelWithIgnoredPropertiesTest extends BaseTest implements BaseMyModelTest {

  @Test
  void testSerialize() throws Exception {
    Serde serde = serde();
    MyModelWithIgnoredProperties model = _MyModelWithIgnoredProperties.builder()
        .str("str")
        .str1("str1")
        .str2("str2")
        .build();
    String yaml = serde.serialize(model).asString();
    Truth.assertThat(yaml)
        .isEqualTo("""
                   ---
                   str: "str"
                   """);
  }

  @Test
  void testDeserialize() throws Exception {
    Serde serde = serde();
    String yaml = """
                  ---
                  str: "str"
                  str1: "str1"
                  str2: "str2"
                  """;
    Truth.assertThat((MyModelWithIgnoredProperties) serde.deserialize(new StringSerializedInput(yaml), MyModelWithIgnoredProperties.class))
        .isEqualTo(_MyModelWithIgnoredProperties.builder()
                       .str("str")
                       .build());
  }

  @Test
  void testDeserializeWithUnknown() throws Exception {
    Serde serde = serde();
    String yaml = """
                  ---
                  str: "str"
                  str1: "str1"
                  str2: "str2"
                  unknown: "unknown"
                  """;
    Assertions.assertThrows(SerdeException.class, () -> serde.deserialize(new StringSerializedInput(yaml), MyModelWithIgnoredProperties.class));
  }

}
