package dev.apres.scaffolding.rest.generator;

import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ActionTest {

  @ParameterizedTest
  @EnumSource(Action.class)
  void testIsTableAction(@Nonnull final Action action) {
    final var expected = switch (action) {
      case LIST, CREATE, RETRIEVE, UPDATE, DELETE, UPSERT -> true;
      default -> false;
    };
    Truth.assertThat(action.isTableAction()).isEqualTo(expected);
  }

  @ParameterizedTest
  @EnumSource(Action.class)
  void testIsMutation(@Nonnull final Action action) {
    final var expected = switch (action) {
      case CREATE, UPDATE, DELETE, UPSERT -> true;
      default -> false;
    };

    Truth.assertThat(action.isMutation()).isEqualTo(expected);
  }

}
