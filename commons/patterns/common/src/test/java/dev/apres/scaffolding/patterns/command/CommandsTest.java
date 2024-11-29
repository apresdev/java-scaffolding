package dev.apres.scaffolding.patterns.command;

import com.google.common.truth.Truth;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.TestUtilities;

class CommandsTest extends BaseTest implements TestUtilities {

  @SuppressWarnings("unchecked")
  @Test
  void testObserve() throws Exception {
    final Command<Void> delegate = mock(Command.class);
    final var timer = mock(Timer.class);
    final var counter = mock(Counter.class);

    final var output = Commands.observe(delegate, timer, counter);

    Truth.assertThat(getField(output, Command.class)).isSameInstanceAs(delegate);
    Truth.assertThat(getField(output, Timer.class)).isSameInstanceAs(timer);
    Truth.assertThat(getField(output, Counter.class)).isSameInstanceAs(counter);

  }

}
