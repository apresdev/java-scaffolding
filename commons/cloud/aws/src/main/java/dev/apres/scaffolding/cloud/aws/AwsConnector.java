package dev.apres.scaffolding.cloud.aws;

import java.net.URI;
import javax.annotation.Nonnull;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.awscore.client.builder.AwsClientBuilder;
import software.amazon.awssdk.regions.Region;

import dev.apres.scaffolding.log.LogAware;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Default;

public interface AwsConnector<BuildT extends AwsClientBuilder<BuildT, ClientT>, ClientT> extends LogAware {

  @Nonnull
  default ClientT buildAwsClient(@Nonnull final AwsConfig config, @Nonnull final BuildT builder) {

    Check.notNull(config, "config");
    Check.notNull(builder, "builder");

    // Extract the optional parameters.
    final var endpoint = Default.as(config.endpoint(), "");
    final var accessKey = Default.as(config.accessKey(), "");
    final var secretKey = Default.as(config.secretKey(), "");

    // Configure an instance of the standard DynamoDbClient.
    builder.region(Region.of(config.region()));

    // Initialize the endpoint.
    // This is mostly used for testing purposes.
    if (!endpoint.isEmpty()) {

      log().atInfo()
          .setMessage("overriding endpoint")
          .addKeyValue(AwsContants.LOG_NAME, config.name())
          .addKeyValue(AwsContants.LOG_ENDPOINT, config.endpoint())
          .log();

      builder.endpointOverride(
          URI.create(endpoint)
      );
    }

    // Initialize the credential provider.
    // This is mostly used for testing purposes.
    if (!accessKey.isEmpty()) {
      log().atInfo()
          .setMessage("using static credentials")
          .addKeyValue(AwsContants.LOG_NAME, config.name())
          .log();

      builder.credentialsProvider(
          StaticCredentialsProvider.create(
              AwsBasicCredentials.create(
                  accessKey,
                  secretKey
              )
          )
      );
    }

    // Build the client.
    return builder.build();
  }

}
