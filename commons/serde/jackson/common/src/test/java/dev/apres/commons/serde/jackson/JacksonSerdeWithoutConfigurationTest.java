package dev.apres.scaffolding.serde.jackson;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.net.MediaType;
import com.google.common.truth.Truth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.date.TestDates;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.SerdeException;
import dev.apres.scaffolding.serde.TestSerde.TestEnum;
import dev.apres.scaffolding.serde.jackson.deserializer.JacksonDeserializer;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.type.TypeWrapper;

class JacksonSerdeWithoutConfigurationTest extends BaseTest implements TestDates {

  private Serde serde;

  @BeforeEach
  void beforeEach() throws Exception {
    Map<Class<?>, JacksonDeserializer<?>> deserializers = DaggerJacksonSerdeTest_JacksonComponent.create().deserializers();
    serde = new NoConfigurationTestSerde(deserializers);
  }

  @Test
  void testLowerCaseEnum() throws Exception {
    Assertions.assertThrows(SerdeException.class, () -> serde.deserialize(new StringSerializedInput("\"abc\""), TestEnum.class));
  }

  @Test
  void testJavaDateTime() throws Exception {
    Assertions.assertThrows(SerdeException.class, () -> serde.serialize(MOCK_ZDT).asString());
  }

  @Test
  void testDate() throws Exception {
    Truth.assertThat(serde.serialize(new Date(1_234_567_890_123L)).asString()).isEqualTo("1234567890123");
  }

  @Test
  void testJdk8() throws Exception {
    Assertions.assertThrows(
        SerdeException.class,
        () -> serde.serialize(Optional.of("value")).asString()
    );
  }

  @Test
  void testGuava() throws Exception {
    Assertions.assertThrows(
        SerdeException.class,
        () -> serde.deserialize(new StringSerializedInput("[\"a\",\"b\"]"), TypeWrapper.of(ImmutableList.class, String.class))
    );
  }

  @Test
  void testEmptyAndNullValues() throws Exception {
    Map<String, Object> map = Maps.newLinkedHashMap();
    map.put("k", "v");
    map.put("emptyString", "");
    map.put("nullValue", null);
    map.put("emptyList", List.of());
    map.put("emptyMap", Map.of());
    Truth.assertThat(serde.serialize(map).asString())
        .isEqualTo("""
                   {"k":"v","emptyString":"","nullValue":null,"emptyList":[],"emptyMap":{}}\
                   """);
  }

  static class NoConfigurationTestSerde extends JacksonSerde {

    NoConfigurationTestSerde(@Nonnull Map<Class<?>, JacksonDeserializer<?>> deserializers) {
      super(ImmutableSet.of(MediaType.ANY_TYPE), ImmutableSet.of("test"), JsonMapper.builder(), Set.of(), deserializers);
    }

  }

}
