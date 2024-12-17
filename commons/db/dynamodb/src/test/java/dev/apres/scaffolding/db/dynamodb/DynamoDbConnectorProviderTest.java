package dev.apres.scaffolding.db.dynamodb;

import com.google.common.truth.Truth;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.rule.RuleEngine;
import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.test.BaseTest;

class DynamoDbConnectorProviderTest extends BaseTest {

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
    final DynamoDbConfig config = _DynamoDbConfig.builder()
        .name("test")
        .region("us-east-1")
        .table("table-name")
        .build();
    final var expectedClass = DynamoDbConnector.class;
    final var provider = new DynamoDbConnectorProvider();
    provider.configure(serde, monitoringManager);

    Truth.assertThat(provider.serde).isSameInstanceAs(serde);

    final var output = provider.connector(config, RuleEngine.empty(), RuleEngine.empty());

    Truth.assertThat(output).isInstanceOf(expectedClass);
  }

}
