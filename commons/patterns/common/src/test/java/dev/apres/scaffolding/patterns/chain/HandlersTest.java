package dev.apres.scaffolding.patterns.chain;

import java.util.List;
import java.util.stream.Stream;

import com.google.common.truth.Truth;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.slf4j.Logger;

import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.Reflections;
import dev.apres.scaffolding.test.TestUtilities;

class HandlersTest extends BaseTest implements TestUtilities {

  @Mock
  private Handler<String> handler1;
  @Mock
  private Handler<String> handler2;
  @Mock
  private Handler<String> handler3;

  @Test
  void testChainVarArgs() throws Exception {
    final var output = Handlers.chain(handler1, handler2, handler3);
    Truth.assertThat(output).isInstanceOf(ChainOfResponsibility.class);

    final List<Handler<String>> handlers = Reflections.getField(output, "handlers");
    Truth.assertThat(handlers).containsExactly(handler1, handler2, handler3);
  }

  @Test
  void testTestChainList() throws Exception {
    final var output = Handlers.chain(List.of(handler1, handler2, handler3));
    Truth.assertThat(output).isInstanceOf(ChainOfResponsibility.class);

    final List<Handler<String>> handlers = Reflections.getField(output, "handlers");
    Truth.assertThat(handlers).containsExactly(handler1, handler2, handler3);
  }

  @Test
  void testTestChainStream() throws Exception {
    final var output = Handlers.chain(Stream.of(handler1, handler2, handler3));
    Truth.assertThat(output).isInstanceOf(ChainOfResponsibility.class);

    final List<Handler<String>> handlers = Reflections.getField(output, "handlers");
    Truth.assertThat(handlers).containsExactly(handler1, handler2, handler3);
  }

  @Test
  void testTestChainIterable() throws Exception {
    final var output = Handlers.chain((Iterable<Handler<String>>) List.of(handler1, handler2, handler3));
    Truth.assertThat(output).isInstanceOf(ChainOfResponsibility.class);

    final List<Handler<String>> handlers = Reflections.getField(output, "handlers");
    Truth.assertThat(handlers).containsExactly(handler1, handler2, handler3);
  }

  @Test
  void testObserve() throws Exception {
    final var timer = mock(Timer.class);
    final var counter = mock(Counter.class);
    final var logger = mock(Logger.class);

    final var output = Handlers.observe(handler1, timer, counter, logger);
    Truth.assertThat(output).isInstanceOf(ObservableHandler.class);

    final var outputTimer = Reflections.getField(output, "invocationTimer");
    final var outputCounter = Reflections.getField(output, "failureCounter");
    final var outputLogger = Reflections.getField(output, "logger");

    Truth.assertThat(outputTimer).isSameInstanceAs(timer);
    Truth.assertThat(outputCounter).isSameInstanceAs(counter);
    Truth.assertThat(outputLogger).isSameInstanceAs(logger);

  }

}
