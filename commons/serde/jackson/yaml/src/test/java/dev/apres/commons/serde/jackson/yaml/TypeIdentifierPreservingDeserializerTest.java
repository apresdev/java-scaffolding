package dev.apres.scaffolding.serde.jackson.yaml;

import java.util.List;
import java.util.Map;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.polymorphism.TestWithJacksonPolymorphism;
import dev.apres.scaffolding.test.BaseTest;

class TypeIdentifierPreservingDeserializerTest extends BaseTest implements TestWithJacksonPolymorphism {

  private static final String SERIALIZED = """
                                           ---
                                           str: a
                                           num: 1
                                           obj: !<myObj>
                                             k1: v1
                                             nested: !<myNested>
                                               k2: v2
                                           list:
                                             - !<myElement1>
                                               e1: v1
                                             - !<myElement2>
                                               e2: v2
                                           other:
                                             k: v
                                           """;

  private Serde yaml;

  @BeforeEach
  void beforeEach() throws Exception {
    yaml = DaggerYamlSerdeTest_YamlComponent.create().yamlSerde();
  }

  @Test
  void testDeserializeWithoutTypeIdentifiers() throws Exception {
    Map<String, Object> deserialized = yaml.deserialize(new StringSerializedInput(SERIALIZED));
    Truth.assertThat(deserialized).containsExactly(
        "str", "a",
        "num", 1,
        "obj", Map.of(
            "k1", "v1",
            "nested", Map.of(
                "k2", "v2"
            )
        ),
        "list", List.of(
            Map.of(
                "e1", "v1"
            ),
            Map.of(
                "e2", "v2"
            )
        ),
        "other", Map.of("k", "v")
    );
  }

  @Test
  void testDeserializeWithTypeIdentifiers() throws Exception {
    Map<String, Object> deserialized = yaml.deserialize(new StringSerializedInput(SERIALIZED), TypeIdentifierPreservingValue.class);
    Truth.assertThat(deserialized).containsExactly(
        "str", "a",
        "num", 1,
        "obj", Map.of(
            "@type", "myObj",
            "k1", "v1",
            "nested", Map.of(
                "@type", "myNested",
                "k2", "v2"
            )
        ),
        "list", List.of(
            Map.of(
                "@type", "myElement1",
                "e1", "v1"
            ),
            Map.of(
                "@type", "myElement2",
                "e2", "v2"
            )
        ),
        "other", Map.of("k", "v")
    );
  }

}
