package dev.apres.scaffolding.entity;

import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class OwnershipTypeTest {

  @ParameterizedTest
  @MethodSource("types")
  void testFrom(@Nonnull final OwnershipType type, @Nonnull final String name) {
    Truth.assertThat(OwnershipType.from(name)).isEqualTo(type);
  }

  static Stream<Arguments> types() {
    return Stream.of(
        Arguments.of(OwnershipType.Global, "global"),
        Arguments.of(OwnershipType.Tenant, "Tenant"),
        Arguments.of(OwnershipType.User, "USER"),
        Arguments.of(OwnershipType.Unknown, "")
    );
  }

}
