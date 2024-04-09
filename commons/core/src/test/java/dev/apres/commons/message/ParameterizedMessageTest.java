package dev.apres.scaffolding.message;

import java.util.Optional;
import java.util.function.Supplier;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ParameterizedMessageTest {

  private ParameterizedMessage message;

  @BeforeEach
  void beforeEach() throws Exception {
    message = SimpleMessage.of("msg {} {}", (Supplier<?>) () -> "param1", Optional.of("param2"));
  }

  @Test
  void testMessage() throws Exception {
    Truth.assertThat(message.message()).isEqualTo("msg param1 param2");
  }

  @Test
  void testResolvedParameters() throws Exception {
    Truth.assertThat(message.resolvedParameters()).containsExactly("param1", "param2").inOrder();
  }

}
