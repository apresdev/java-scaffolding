package dev.apres.scaffolding.queue.sqs;

import java.util.concurrent.ExecutionException;

import com.google.common.truth.Truth;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.lifecycle.Dependency.Status;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.test.BaseTest;

class SqsConnectorTest extends BaseTest {

  @Mock
  private MonitoringManager monitoringManager;
  @Mock
  private MeterRegistry meterRegistry;
  private SqsConnector connector;

  @BeforeEach
  void beforeEach() throws Exception {
    when(monitoringManager.registry()).thenReturn(meterRegistry);
    connector = new SqsConnector(monitoringManager);
    connector.configure(_SqsConfig.builder()
                            .name("test")
                            .queue("test")
                            .region("us-east-1")
                            .build());
    connector.init();
  }

  @Test
  void testCheckError() throws Exception {
    Status status = connector.check();
    Truth.assertThat(status.healthy()).isFalse();
    Truth.assertThat(status.message()).isEqualTo("Error listing queues");
    Truth.assertThat(status.error()).isNotInstanceOf(ExecutionException.class);
    Truth.assertThat(status.error().getMessage()).contains("Unable to load credentials from any of the providers in the chain");
  }

}
