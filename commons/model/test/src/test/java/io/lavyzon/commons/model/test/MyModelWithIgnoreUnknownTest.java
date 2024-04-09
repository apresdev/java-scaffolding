package io.lavyzon.commons.model.test;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import io.lavyzon.commons.serde.Deserializer.StringSerializedInput;
import io.lavyzon.commons.serde.Serde;
import io.lavyzon.commons.test.BaseTest;

class MyModelWithIgnoreUnknownTest extends BaseTest implements BaseMyModelTest {

  @Test
  void testDeserialize() throws Exception {
    Serde serde = serde();
    String yaml = """
                  ---
                  str: "str"
                  str1: "str1"
                  str2: "str2"
                  """;
    Truth.assertThat((MyModelWithIgnoreUnknown) serde.deserialize(new StringSerializedInput(yaml), MyModelWithIgnoreUnknown.class))
        .isEqualTo(_MyModelWithIgnoreUnknown.builder()
                       .str("str")
                       .build());
  }

}
