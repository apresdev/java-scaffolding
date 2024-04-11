package dev.apres.scaffolding.serde.jackson;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.Defaults;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.serde.Deserializer.ByteSerializedInput;
import dev.apres.scaffolding.serde.Deserializer.SerializedInput;
import dev.apres.scaffolding.serde.Deserializer.StreamSerializedInput;
import dev.apres.scaffolding.serde.Deserializer.StringSerializedInput;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.serde.jackson.polymorphism.TestWithJacksonPolymorphism;

@TestInstance(Lifecycle.PER_CLASS)
public interface TestJacksonSerdeSupport extends TestWithJacksonPolymorphism {

  Serde serde();

  Iterable<String> supportedStrings();

  String unsupportedString();

  @ParameterizedTest(name = "{0}: {1}")
  @MethodSource("supported")
  default void testSupportsSupported(String name, String string, SerializedInput input) throws Exception {
    Truth.assertThat(serde().supports(input)).isTrue();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("unsupported")
  default void testSupportsUnsupported(String name, String string, SerializedInput input) throws Exception {
    Truth.assertThat(serde().supports(input)).isFalse();
  }

  @Test
  default void testSupportsUnknownInput() throws Exception {
    Truth.assertThat(serde().supports(new SerializedInput() {})).isFalse();
  }

  @Test
  default void testSupportsStreamException() throws Exception {
    ByteArrayInputStream stream = new ByteArrayInputStream("--- yaml".getBytes(Defaults.DEFAULT_CHARSET)) {
      @Override
      public int read(@Nonnull byte[] b) throws IOException {
        throw new IOException("error");
      }
    };
    Truth.assertThat(serde().supports(new StreamSerializedInput(IoSuppliers.from(stream)))).isFalse();
  }

  @Test
  default void testSupportsStreamWithoutMarks() throws Exception {
    ByteArrayInputStream stream = new ByteArrayInputStream("--- yaml".getBytes(Defaults.DEFAULT_CHARSET)) {
      @Override
      public boolean markSupported() {
        return false;
      }
    };
    Truth.assertThat(serde().supports(new StreamSerializedInput(IoSuppliers.from(stream)))).isFalse();
  }

  default Stream<Arguments> supported() {
    Stream.Builder<Arguments> stream = Stream.builder();
    for (String supportedString : supportedStrings()) {
      serializedInputs(supportedString).forEach(stream::add);
    }
    return stream.build();
  }

  default Stream<Arguments> unsupported() {
    return serializedInputs(unsupportedString());
  }

  private Stream<Arguments> serializedInputs(String string) {
    byte[] yamlBytes = string.getBytes(Defaults.DEFAULT_CHARSET);
    return Stream.<Arguments>builder()
        .add(Arguments.of("string", string, new StringSerializedInput(string)))
        .add(Arguments.of("bytes", string, new ByteSerializedInput(yamlBytes)))
        .add(Arguments.of("stream", string, new StreamSerializedInput(IoSuppliers.from(new ByteArrayInputStream(yamlBytes)))))
        .build();
  }
}
