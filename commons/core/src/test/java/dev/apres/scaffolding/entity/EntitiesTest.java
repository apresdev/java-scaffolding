package dev.apres.scaffolding.entity;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.TestUtilities;

class EntitiesTest implements TestUtilities {

  @ParameterizedTest(name = "{0}")
  @MethodSource("ownershipChecks")
  void testNullClass(@Nonnull final String name, @Nonnull final Function<Class<?>, Boolean> check) {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> check.apply(null)
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("class must not be null");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("ownershipChecks")
  void testNonEntityClass(@Nonnull final String name, @Nonnull final Function<Class<?>, Boolean> check) {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> check.apply(String.class)
    );
    Truth.assertThat(cause).hasMessageThat().isEqualTo("String is not an entity");
  }

  @Test
  void testIsGlobal() {
    Truth.assertThat(Entities.isGlobal(MyGlobalEntity.class)).isTrue();
    Truth.assertThat(Entities.isGlobal(MyTenantEntity.class)).isFalse();
    Truth.assertThat(Entities.isGlobal(MyUserEntity.class)).isFalse();
  }

  @Test
  void testIsTenant() {
    Truth.assertThat(Entities.isTenant(MyGlobalEntity.class)).isFalse();
    Truth.assertThat(Entities.isTenant(MyTenantEntity.class)).isTrue();
    Truth.assertThat(Entities.isTenant(MyUserEntity.class)).isFalse();
  }

  @Test
  void testIsUser() {
    Truth.assertThat(Entities.isUser(MyGlobalEntity.class)).isFalse();
    Truth.assertThat(Entities.isUser(MyTenantEntity.class)).isFalse();
    Truth.assertThat(Entities.isUser(MyUserEntity.class)).isTrue();
  }

  static Stream<Arguments> ownershipChecks() {
    return Stream.of(
        Arguments.of("isGlobal", (Function<Class<?>, Boolean>) Entities::isGlobal),
        Arguments.of("isTenant", (Function<Class<?>, Boolean>) Entities::isTenant),
        Arguments.of("isUser", (Function<Class<?>, Boolean>) Entities::isUser)
    );
  }

  @Entity(ownership = OwnershipType.Global)
  static class MyGlobalEntity {}

  @Entity(ownership = OwnershipType.Tenant)
  static class MyTenantEntity {}

  @Entity(ownership = OwnershipType.User)
  static class MyUserEntity {}

}
