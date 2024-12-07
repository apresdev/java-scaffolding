package dev.apres.scaffolding.util;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.TestUtilities;

class DefaultTest implements TestUtilities {

  @ParameterizedTest
  @MethodSource("defaults")
  <T> void testNull(@Nonnull final T other) {
    Truth.assertThat(Default.as(null, other)).isSameInstanceAs(other);
  }

  @ParameterizedTest
  @MethodSource("defaults")
  <T> void testNullSupplier(@Nonnull final T other) {
    Truth.assertThat(Default.as(null, () -> other)).isSameInstanceAs(other);
  }

  @ParameterizedTest
  @MethodSource("defaults")
  <T> void testNonNull(@Nonnull final T value) {
    Truth.assertThat(Default.as(value, "bar")).isSameInstanceAs(value);
  }

  @ParameterizedTest
  @MethodSource("defaults")
  <T> void testNonNullSupplier(@Nonnull final T value) {
    Truth.assertThat(Default.as(value, () -> "bar")).isSameInstanceAs(value);
  }

  @Test
  void testNullOther() {
    final var cause = assertThrows(InvalidArgumentException.class, () -> Default.as("foo", (String) null));
    Truth.assertThat(cause).hasMessageThat().isEqualTo("other must not be null");
  }

  @Test
  void testNullSupplier() {
    final var cause = assertThrows(InvalidArgumentException.class, () -> Default.as("foo", (Supplier<String>) null));
    Truth.assertThat(cause).hasMessageThat().isEqualTo("supplier must not be null");
  }

  @Test
  void testNullSuppliedValue() {
    final var cause = assertThrows(InvalidArgumentException.class, () -> Default.as(null, () -> null));
    Truth.assertThat(cause).hasMessageThat().isEqualTo("supplier must provide non-null value");
  }

  private static Stream<Arguments> defaults() {
    return Stream.of(
        Arguments.of("foo"),
        Arguments.of(1),
        Arguments.of(1.4),
        Arguments.of(true),
        Arguments.of(Map.of("foo", 1)),
        Arguments.of(List.of(1, 2, "foo"))
    );
  }

}
