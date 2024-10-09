package dev.apres.scaffolding.db.dynamodb;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.immutables.value.Value;

import dev.apres.scaffolding.db.table.TableDbConfig;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Default;

@Model(typeIdentifier = "dynamodb")
public interface DynamoDbConfig extends TableDbConfig {

  @Nullable
  @Model.Property(description = "The AWS endpoint to use for AWS connections.")
  String endpoint();

  @Nullable
  @Model.Property(description = "The AWS access key, used to authenticate with AWS")
  String accessKey();

  @Nullable
  @Model.Property(description = "The AWS secret key, used to authenticate with AWS")
  String secretKey();

  @Nonnull
  @Model.Property(description = "The AWS region the table is expected to reside in")
  String region();

  @Value.Check
  default void validate() {
    final var accessKey = Default.as(accessKey(), "").trim();
    final var secretKey = Default.as(secretKey(), "").trim();

    if (!accessKey.isEmpty()) {
      Check.that(!secretKey.isEmpty())
          .otherwise(() -> SimpleMessage.of("you must specify a secretKey when supplying accessKey."));
    }

    if (!secretKey.isEmpty()) {
      Check.that(!accessKey.isEmpty())
          .otherwise(() -> SimpleMessage.of("you must specify a accessKey when supplying secretKey."));
    }
  }

  @Value.Check
  default void validateTableName() {
    DynamoDbRestrictions.tableName(table());
  }

}
