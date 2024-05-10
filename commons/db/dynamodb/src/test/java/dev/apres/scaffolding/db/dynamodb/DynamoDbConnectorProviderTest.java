package dev.apres.scaffolding.db.dynamodb;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import dev.apres.scaffolding.serde.Serde;
import dev.apres.scaffolding.test.BaseTest;

class DynamoDbConnectorProviderTest extends BaseTest {

  @Mock
  Serde serde;

  @Test
  void testConnector() {
    final DynamoDbConfig config = _DynamoDbConfig.builder()
        .name("test")
        .region("us-east-1")
        .table("table-name")
        .build();
    final var expectedClass = DynamoDbConnector.class;
    final var provider = new DynamoDbConnectorProvider();
    provider.configure(serde);

    Truth.assertThat(provider.serde).isSameInstanceAs(serde);

    final var output = provider.connector(config);

    Truth.assertThat(output).isInstanceOf(expectedClass);
  }

}
