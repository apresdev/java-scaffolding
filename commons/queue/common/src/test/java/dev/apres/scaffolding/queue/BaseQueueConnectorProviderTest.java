package dev.apres.scaffolding.queue;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import javax.annotation.Nonnull;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.test.TestMockito;

class BaseQueueConnectorProviderTest implements TestMockito {

  @Mock
  QueueConnector connector;
  @Mock
  QueueConfig config;
  @Mock
  Terminator terminator;

  @Test
  void testProvide() {

    // Instantiate and configure the provider.
    final BaseQueueConnectorProvider<QueueConfig> provider = new TestConnectorProvider();
    provider.configure(terminator);

    // Invoke the provide method.
    final var output = provider.provide(config);

    // Verify that the value provided came from the abstract method.
    Truth.assertThat(output).isSameInstanceAs(connector);

    // Verify that the terminator was properly registered with the connector.
    verify(connector, times(1)).register(terminator);

  }

  /**
   * A concrete implementation used for testing purposes.
   */
  class TestConnectorProvider extends BaseQueueConnectorProvider<QueueConfig> {

    @Nonnull
    @Override
    protected QueueConnector connector(@Nonnull final QueueConfig config) {
      return connector;
    }

  }

}
