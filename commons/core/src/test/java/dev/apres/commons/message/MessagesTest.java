package dev.apres.scaffolding.message;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.TestUtilities;

class MessagesTest implements TestUtilities {

  @Test
  void testFormatOneParameter() throws Exception {
    Truth.assertThat(Messages.format("message with {} parameter", 1))
        .isEqualTo("message with 1 parameter");
  }

  @Test
  void testFormatMultipleParameters() throws Exception {
    Truth.assertThat(Messages.format("message with {} {}{}", 3, "parameter", "s"))
        .isEqualTo("message with 3 parameters");
  }

  @Test
  void testFormatListParameters() throws Exception {
    Truth.assertThat(Messages.format("message with {} {}{}", List.of(3, "parameter", "s")))
        .isEqualTo("message with 3 parameters");
  }

  @Test
  void testFormatListParametersToResolve() throws Exception {
    Truth.assertThat(Messages.format("message with resolved params: {}, {}, {}", List.of(
            (Supplier<?>) () -> "supplied value",
            Optional.of("optional parameter"),
            (Message) () -> "inline message"
        )))
        .isEqualTo("message with resolved params: supplied value, optional parameter, inline message");
  }

  @Test
  void testFormatWithOptionalMissingParameter() throws Exception {
    Truth.assertThat(Messages.format("message with missing optional: {}", Optional.empty()))
        .isEqualTo("message with missing optional: null");
  }

  @Test
  void testFormatWithException() throws Exception {
    Exception ex = new Exception("error");
    Truth.assertThat(Messages.format("message with {}", "param", ex))
        .startsWith("""
                    message with param
                    java.lang.Exception: error
                      at dev.apres.scaffolding.message.MessagesTest.testFormatWithException(\
                    """);
  }

  @Test
  void testFormatWithNullParameter() throws Exception {
    Truth.assertThat(Messages.format("msg with {} {}", null, "param")).isEqualTo("msg with null param");
  }

}
