package dev.apres.scaffolding.db.dynamodb;

import java.util.Optional;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.db.table.TableDbConfig;
import dev.apres.scaffolding.model.annotation.Model;

@Model(typeIdentifier = "dynamodb")
public interface DynamoDbConfig extends TableDbConfig {

  @Nonnull
  @Model.Property(description = "The AWS endpoint to use for AWS connections.")
  Optional<String> endpoint();

  @Nonnull
  @Model.Property(description = "The AWS access key, used to authenticate with AWS")
  Optional<String> accessKey();

  @Nonnull
  @Model.Property(description = "The AWS secret key, used to authenticate with AWS")
  Optional<String> secretKey();

  @Nonnull
  @Model.Property(description = "The AWS region the table is expected to reside in")
  String region();

}
