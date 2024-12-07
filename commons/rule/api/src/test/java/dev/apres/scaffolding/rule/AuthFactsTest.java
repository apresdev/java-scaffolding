package dev.apres.scaffolding.rule;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.context.AuthContext;

class AuthFactsTest {

  @BeforeEach
  void setupTest() {
    AuthContext.get().clear();
  }

  @Test
  void testUser() {
    final var input = "art.vanedelay";

    AuthContext.get().user(input);
    final var harness = _AuthFacts.builder().build();

    Truth.assertThat(harness.user()).isEqualTo(input);
    Truth.assertThat(harness.tenant()).isNull();
    Truth.assertThat(harness.group()).isNull();

  }

  @Test
  void testTenant() {
    final var input = "root";

    AuthContext.get().tenant(input);
    final var harness = _AuthFacts.builder().build();

    Truth.assertThat(harness.user()).isNull();
    Truth.assertThat(harness.tenant()).isEqualTo(input);
    Truth.assertThat(harness.group()).isNull();

  }

  @Test
  void testGroup() {
    final var input = "admin";

    AuthContext.get().group(input);
    final var harness = _AuthFacts.builder().build();

    Truth.assertThat(harness.user()).isNull();
    Truth.assertThat(harness.tenant()).isNull();
    Truth.assertThat(harness.group()).isEqualTo(input);

  }

}
