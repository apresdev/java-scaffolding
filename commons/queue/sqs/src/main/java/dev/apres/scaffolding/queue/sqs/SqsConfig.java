package dev.apres.scaffolding.queue.sqs;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.immutables.value.Value;

import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.model.annotation.Model;
import dev.apres.scaffolding.model.annotation.Model.Property;
import dev.apres.scaffolding.queue.QueueConfig;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Default;

@Model(typeIdentifier = "sqs")
public interface SqsConfig extends QueueConfig {

  @Nonnull
  @Property(description = "The name to the SQS queue.")
  String queue();

  @Nonnull
  @Property(description = "The AWS region for the SQS queue.")
  String region();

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
  @Model.Property(description = "The maximum number of messages to receive in a batch.")
  default Integer batchSize() {
    return SqsLimits.MAX_BATCH_SIZE;
  }

  @Nonnull
  @Model.Property(description = "The maximum number of seconds to wait in the long poll.")
  default Integer waitTimeSeconds() {
    return SqsLimits.MAX_LONG_POLL_SECONDS;
  }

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
  default void validateBatchSize() {
    final int batchSize = batchSize();

    Check.that(batchSize >= 0)
        .otherwise(() -> SimpleMessage.of("batchSize must be non-negative"));

    Check.that(batchSize <= SqsLimits.MAX_BATCH_SIZE)
        .otherwise(() -> SimpleMessage.of("batchSize must be less than or equal to {}", SqsLimits.MAX_BATCH_SIZE));
  }

  @Value.Check
  default void validateWaitTimeSeconds() {
    final int waitTimeSeconds = waitTimeSeconds();

    Check.that(waitTimeSeconds >= 0)
        .otherwise(() -> SimpleMessage.of("waitTimeSeconds must be non-negative"));

    Check.that(waitTimeSeconds <= SqsLimits.MAX_LONG_POLL_SECONDS)
        .otherwise(() -> SimpleMessage.of("waitTimeSeconds must be less than or equal to {}", SqsLimits.MAX_LONG_POLL_SECONDS));
  }

}
