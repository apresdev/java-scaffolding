package dev.apres.scaffolding.rest.javalin.data;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

class GlobalTest {

  @Test
  void testId() {
    final var harness = _Global.builder().build();
    Truth.assertThat(harness.id()).isEqualTo("*");
  }

  @Test
  void testIdComputed() {
    assertThrows(
        NoSuchMethodException.class, () -> _Global.Builder.class.getDeclaredMethod("id")
    );
    assertThrows(
        NoSuchMethodException.class, () -> _Global.class.getDeclaredMethod("withId")
    );
  }

}
