package dev.apres.scaffolding.collection;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.TestUtilities;

class ListsTest implements TestUtilities {

  @SuppressWarnings({ "rawtypes", "unchecked" })
  @Test
  void testCast() {

    final var input = new ArrayList();
    input.add("foo");
    input.add("bar");

    final List<String> output;

    output = Lists.cast(String.class, input);

    Truth.assertThat(output).isNotNull();
    Truth.assertThat(output).containsExactly("foo", "bar");
  }

  @Test
  void testCastNull() {
    Truth.assertThat(Lists.cast(List.class, null)).isNull();
  }

  @SuppressWarnings({ "rawtypes", "unchecked" })
  @Test
  void testCastInvalid() {

    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> {
          final var input = new ArrayList();
          input.add("foo");
          input.add(123);
          input.add(123.0);

          Lists.cast(String.class, input);
        }
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("cannot cast Integer to String");
  }

}
