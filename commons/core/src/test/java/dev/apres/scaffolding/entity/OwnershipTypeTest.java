package dev.apres.scaffolding.entity;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class OwnershipTypeTest extends BaseTest {

  @ParameterizedTest
  @MethodSource("types")
  void testFrom(@Nonnull final OwnershipType type, @Nonnull final String name) {
    Truth.assertThat(OwnershipType.from(name)).isEqualTo(type);
  }

  @Test
  void testFromInvalid() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> OwnershipType.from("invalid")
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("invalid ownership type invalid");
  }

  static Stream<Arguments> types() {
    return Stream.of(
        Arguments.of(OwnershipType.Global, "global"),
        Arguments.of(OwnershipType.Tenant, "Tenant"),
        Arguments.of(OwnershipType.User, "USER")
    );
  }

}
