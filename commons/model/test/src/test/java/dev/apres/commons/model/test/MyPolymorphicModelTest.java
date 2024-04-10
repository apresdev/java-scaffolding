package dev.apres.scaffolding.model.test;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.model.test.MyPolymorphicModel.MyContract1;
import dev.apres.scaffolding.model.test.MyPolymorphicModel.MyContract2;
import dev.apres.scaffolding.model.test.MyPolymorphicModel.MyImpl1;
import dev.apres.scaffolding.model.test.MyPolymorphicModel.MyImpl2;
import dev.apres.scaffolding.model.test.MyPolymorphicModel.MyImpl3;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.test.BaseTest;

class MyPolymorphicModelTest extends BaseTest implements BaseMyModelTest {

  private Serde serde;

  @BeforeEach
  void beforeEach() throws Exception {
    serde = serde();
  }

  @Test
  void testSerialization() throws Exception {
    MyImpl1 impl1 = _MyImpl1.builder().str1("str1").build();
    MyImpl2 impl2 = _MyImpl2.builder().str1("str2").build();
    MyImpl3 impl3 = _MyImpl3.builder().str1("str3").str2("other").build();

    String yaml1 = serde.serialize(impl1).asString();
    Truth.assertThat(yaml1)
        .isEqualTo(
            """
            --- !<impl1>
            str1: "str1"
            """
        );
    String yaml2 = serde.serialize(impl2).asString();
    Truth.assertThat(yaml2)
        .isEqualTo(
            """
            --- !<impl2>
            str1: "str2"
            """
        );
    String yaml3 = serde.serialize(impl3).asString();
    Truth.assertThat(yaml3)
        .isEqualTo(
            """
            --- !<impl3>
            str1: "str3"
            str2: "other"
            """
        );

    MyContract1 deserialized1 = serde.deserialize(new StringSerializedInput(yaml1), MyContract1.class);
    Truth.assertThat(deserialized1).isEqualTo(impl1);
    MyContract1 deserialized2 = serde.deserialize(new StringSerializedInput(yaml2), MyContract1.class);
    Truth.assertThat(deserialized2).isEqualTo(impl2);
    MyContract1 deserialized3 = serde.deserialize(new StringSerializedInput(yaml3), MyContract1.class);
    Truth.assertThat(deserialized3).isEqualTo(impl3);
    MyContract1 deserialized4 = serde.deserialize(new StringSerializedInput(yaml3), MyContract2.class);
    Truth.assertThat(deserialized4).isEqualTo(impl3);
  }

}
