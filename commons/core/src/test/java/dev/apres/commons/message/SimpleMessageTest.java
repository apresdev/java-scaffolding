package dev.apres.scaffolding.message;

import java.util.function.Supplier;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.immutable.TestImmutable;
import dev.apres.scaffolding.test.BaseTest;

class SimpleMessageTest extends BaseTest implements TestImmutable<ParameterizedMessage> {

  @Override
  public InstanceWrapper<ParameterizedMessage> instances() {
    return new InstanceWrapper<>(
        () -> SimpleMessage.of("msg ()", "param"),
        SimpleMessage.of("msg {}", (Supplier<?>) () -> "other")
    );
  }

  @Test
  void testWithNullParameter() throws Exception {
    Truth.assertThat(SimpleMessage.of("msg with {} {}", null, "param").message()).isEqualTo("msg with null param");
  }

  @Test
  void testWithNullSuppliedParameter() throws Exception {
    Truth.assertThat(SimpleMessage.of("msg with {} {}", (Supplier<Object>) () -> null, (Supplier<Object>) () -> "param").message())
        .isEqualTo("msg with null param");
  }

}
