package dev.apres.scaffolding.patterns.delegate;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class DelegatedTest extends BaseTest {

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testConstructorNullDelegate() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new DelegatedString(null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("delegate must not be null");
  }

  @Test
  void testDelegate() {

    List.of("", "test", " ").forEach(
        s -> {
          final var harness = new DelegatedString(s);
          Truth.assertThat(harness.isEmpty()).isEqualTo(s.isEmpty());
        }
    );

  }

  private static class DelegatedString extends Delegated<String> {

    /**
     * Creates an instance of a Delegate.
     *
     * @param delegate The instance to delegate to.
     */
    protected DelegatedString(@Nonnull final String delegate) {
      super(delegate);
    }

    public boolean isEmpty() {
      return this.delegate.isEmpty();
    }

  }

}
