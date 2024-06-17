package dev.apres.scaffolding.db.dynamodb;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;

import dev.apres.scaffolding.db.table.TableDbConnector;
import dev.apres.scaffolding.test.BaseTest;

class DynamoDbConnectorProviderTest extends BaseTest {

  @Test
  void testConnector() {
    final DynamoDbConfig config = _DynamoDbConfig.builder()
        .name("test")
        .region("us-east-1")
        .table("table-name")
        .build();
    final Class<DynamoDbConnector> expectedClass = DynamoDbConnector.class;

    final TableDbConnector output = new DynamoDbConnectorProvider().connector(config);

    Truth.assertThat(output).isInstanceOf(expectedClass);
  }

}
