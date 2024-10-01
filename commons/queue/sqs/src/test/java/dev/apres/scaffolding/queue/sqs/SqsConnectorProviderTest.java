package dev.apres.scaffolding.queue.sqs;

import com.google.common.truth.Truth;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.test.BaseTest;

class SqsConnectorProviderTest extends BaseTest {

  @Mock
  Serde serde;

  @Mock
  MonitoringManager monitoringManager;

  @BeforeEach
  void setUp() {
    doReturn(new SimpleMeterRegistry()).when(monitoringManager).registry();
  }

  @Test
  void testConnector() {
    final SqsConfig config = _SqsConfig.builder()
        .name("test")
        .region("us-east-1")
        .queue("queue-name")
        .build();
    final var expectedClass = SqsConnector.class;
    final var provider = new SqsConnectorProvider();
    provider.configure(monitoringManager);

    final var output = provider.connector(config);

    Truth.assertThat(output).isInstanceOf(expectedClass);
  }

}
