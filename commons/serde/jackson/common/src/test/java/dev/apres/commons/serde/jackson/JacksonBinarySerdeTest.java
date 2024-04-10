package dev.apres.scaffolding.serde.jackson;

import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.google.common.collect.ImmutableSet;
import com.google.common.net.MediaType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.UnsupportedBranchException;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.config.JacksonConfigurator;
import dev.apres.scaffolding.serde.jackson.deserializer.JacksonDeserializer;
import dev.apres.scaffolding.serde.jackson.serializer.JacksonBinarySerializer;
import dev.apres.scaffolding.test.BaseTest;

class JacksonBinarySerdeTest extends BaseTest {

  private Serde serde;

  @BeforeEach
  void beforeEach() throws Exception {
    serde = new TestBinarySerde(Set.of(), Map.of());
  }

  @Test
  void testSerializeAsString() throws Exception {
    Assertions.assertThrows(UnsupportedBranchException.class, () -> serde.serialize(Map.of("k", "v")).asString());
  }

  static class TestBinarySerde extends JacksonSerde implements JacksonBinarySerializer {

    TestBinarySerde(
        @Nonnull Set<JacksonConfigurator> configurators,
        @Nonnull Map<Class<?>, JacksonDeserializer<?>> deserializers
    ) {
      super(
          ImmutableSet.of(MediaType.ANY_TYPE),
          ImmutableSet.of("test"),
          JsonMapper.builder(),
          configurators, deserializers
      );
    }

  }

}
