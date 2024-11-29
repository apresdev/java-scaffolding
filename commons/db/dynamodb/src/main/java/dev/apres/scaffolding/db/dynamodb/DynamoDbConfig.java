package dev.apres.scaffolding.db.dynamodb;

import org.immutables.value.Value;

import dev.apres.scaffolding.cloud.aws.AwsConfig;
import dev.apres.scaffolding.db.table.TableDbConfig;
import dev.apres.scaffolding.model.annotation.Model;

@Model(typeIdentifier = "dynamodb")
public interface DynamoDbConfig extends TableDbConfig, AwsConfig {

  @Value.Check
  default void validateTableName() {
    DynamoDbRestrictions.tableName(table());
  }

}
