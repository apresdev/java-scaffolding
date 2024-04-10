package dev.apres.scaffolding.serde.jackson;

import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.inject.Singleton;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.google.common.collect.ImmutableSet;
import com.google.common.net.MediaType;
import com.google.common.truth.Truth;
import dagger.Component;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.date.DatesModule;
import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.serde.Deserializer.SerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.config.JacksonConfigurator;
import dev.apres.scaffolding.serde.jackson.deserializer.JacksonDeserializer;
import dev.apres.scaffolding.test.BaseTest;

class JacksonSerdeTest extends BaseTest implements TestJsonSerde {

  private Serde serde;
  private Map<Class<?>, JacksonDeserializer<?>> deserializers;

  @BeforeEach
  void beforeEach() throws Exception {
    JacksonComponent component = DaggerJacksonSerdeTest_JacksonComponent.create();
    deserializers = component.deserializers();
    serde = new TestJacksonSerde(component.configurators(), deserializers);
  }

  @Override
  public Serde serde() {
    return serde;
  }

  @Override
  public Iterable<String> supportedStrings() {
    return List.of("supported string1", "supported string2");
  }

  @Override
  public String unsupportedString() {
    return "unsupported";
  }

  @Test
  void testDefaultMediaType() throws Exception {
    Truth.assertThat(serde.defaultMediaType()).isEqualTo(MediaType.parse("text/type1"));
  }

  @Test
  void testMediaTypes() throws Exception {
    Truth.assertThat(serde.supportedMediaTypes()).containsExactly(MediaType.parse("text/type1"), MediaType.parse("text/type2"));
  }

  @Test
  void testDefaultFileExtension() throws Exception {
    Truth.assertThat(serde.defaultFileExtension()).isEqualTo("test1");
  }

  @Test
  void testFileExtensions() throws Exception {
    Truth.assertThat(serde.supportedFileExtensions()).containsExactly("test1", "test2");
  }

  @Test
  void testMissingMediaType() throws Exception {
    Assertions.assertThrows(
        InvalidArgumentException.class,
        () -> new JacksonSerde(Set.of(), Set.of("test"), JsonMapper.builder(), Set.of(), Map.of()) {}
    );
  }

  @Test
  void testMissingFileExtension() throws Exception {
    Assertions.assertThrows(
        InvalidArgumentException.class,
        () -> new JacksonSerde(Set.of(MediaType.ANY_TYPE), Set.of(), JsonMapper.builder(), Set.of(), Map.of()) {}
    );
  }

  @ParameterizedTest(name = "{0}: {1}")
  @MethodSource("supported")
  void testSupportsNone(String name, String string, SerializedInput input) throws Exception {
    Serde serde = new TestJacksonSerdeWithoutSupport(Set.of(), deserializers);
    Truth.assertThat(serde.supports(input)).isFalse();
  }

  @Singleton
  @Component(
      modules = {
          DefaultJacksonModule.class,
          JacksonSerdeTestModule.class,
          DatesModule.class
      }
  )
  interface JacksonComponent {

    Set<JacksonConfigurator> configurators();

    Map<Class<?>, JacksonDeserializer<?>> deserializers();

  }

  static class TestJacksonSerdeWithoutSupport extends JacksonSerde {

    TestJacksonSerdeWithoutSupport(
        @Nonnull Set<JacksonConfigurator> configurators,
        @Nonnull Map<Class<?>, JacksonDeserializer<?>> deserializers
    ) {
      super(
          ImmutableSet.of(MediaType.parse("text/type1"), MediaType.parse("text/type2")),
          ImmutableSet.of("test1", "test2"),
          JsonMapper.builder(),
          configurators, deserializers
      );
    }

  }

  static class TestJacksonSerde extends TestJacksonSerdeWithoutSupport {

    TestJacksonSerde(
        @Nonnull Set<JacksonConfigurator> configurators,
        @Nonnull Map<Class<?>, JacksonDeserializer<?>> deserializers
    ) {
      super(configurators, deserializers);
    }

    @Override
    protected String supportedPrefix() {
      return "supported";
    }

  }

}
