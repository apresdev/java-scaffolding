package dev.apres.scaffolding.testing.containers;

import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.annotation.Nonnull;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.testcontainers.containers.localstack.LocalStackContainer;
import org.testcontainers.containers.localstack.LocalStackContainer.Service;
import org.testcontainers.utility.DockerImageName;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.awscore.client.builder.AwsClientBuilder;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.CreateQueueRequest;

import dev.apres.scaffolding.util.Check;

/**
 * A JUnit extension used to run {@code localstack} during integration tests.
 */
public final class LocalStackExtension implements BeforeAllCallback, AfterAllCallback {

  public static final String S3_SKIP_SIG_VALIDATION = "S3_SKIP_SIGNATURE_VALIDATION";
  /**
   * The list of enabled AWS services.
   */
  private final List<Service> services;
  /**
   * The list of hooks to run AFTER the container is started but before all other tests.
   */
  private final List<Consumer<LocalStackContainer>> beforeHooks;
  /**
   * The collection of environment variables to set on the container.
   */
  private final Map<String, String> env;

  /**
   * The localstack container.
   */
  private LocalStackContainer container;

  /**
   * Creates a LocalStackExtension.
   *
   * @param services The list of enabled AWS services.
   * @param beforeHooks The list of hooks to run AFTER the container is started but before all other tests.
   */
  private LocalStackExtension(
      @Nonnull final Map<String, String> env,
      @Nonnull final List<LocalStackContainer.Service> services,
      @Nonnull final List<Consumer<LocalStackContainer>> beforeHooks
  ) {
    Check.notNull(services, "services");
    Check.notNull(beforeHooks, "beforeHooks");

    this.services = List.copyOf(services);
    this.beforeHooks = List.copyOf(beforeHooks);
    this.env = Map.copyOf(env);
  }

  /**
   * Create the localstack container, enables the necessary service, then runs all hooks before all tests.
   *
   * @param extensionContext The JUnit extension context.
   */
  @Override
  public void beforeAll(@Nonnull final ExtensionContext extensionContext) {

    // Instantiate the container instance.
    final var imageName = DockerImageName.parse("localstack/localstack:3.4");

    container = new LocalStackContainer(imageName)
        .withEnv(this.env);

    services.forEach(container::withServices);

    // Start localstack
    container.start();

    // Run all hooks.
    beforeHooks.forEach(hook -> hook.accept(container));
  }

  /**
   * Stop the localstack container.
   *
   * @param extensionContext The JUnit extension context.
   */
  @Override
  public void afterAll(final ExtensionContext extensionContext) {
    container.stop();
    container.close();
  }

  /**
   * Returns the AWS region the localstack services will be running in.
   *
   * @return The AWS region the localstack services will be running in.
   */
  @Nonnull
  public String region() {
    return this.container.getRegion();
  }

  /**
   * Returns the endpoint url for the localstack container.
   *
   * @return The endpoint url for the localstack container.
   */
  public URI endpoint() {
    return this.container.getEndpoint();
  }

  /**
   * Returns the AWS access key for the localstack container.
   *
   * @return The AWS access key for the localstack container.
   */
  public String accessKey() {
    return this.container.getAccessKey();
  }

  /**
   * Returns the AWS secret key for the localstack container.
   *
   * @return The AWS secret key for the localstack container.
   */
  public String secretKey() {
    return this.container.getSecretKey();
  }

  /**
   * Returns a DynamoDb client that connects to the localstack container.
   *
   * @return A DynamoDb client that connects to the localstack container.
   */
  public DynamoDbClient dynamoDb() {
    return client(DynamoDbClient.builder());
  }

  /**
   * Returns a SQS client that connects to the localstack container.
   *
   * @return A SQS client that connects to the localstack container.
   */
  public SqsClient sqs() {
    return client(SqsClient.builder());
  }

  public <BuilderT extends AwsClientBuilder<BuilderT, ClientT>, ClientT> ClientT client(
      @Nonnull final AwsClientBuilder<BuilderT, ClientT> builder
  ) {
    return LocalStackExtension.client(builder, container);
  }

  /**
   * Returns a builder used to configure the LocalStackExtension.
   *
   * @return A builder used to configure the LocalStackExtension.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Configures an AwsClientBuilder to connect to a given localstack container, then returns the built client.
   *
   * @param builder The AWS client builder.
   * @param container The localstack container.
   * @param <BuilderT> The AWS client builder type.
   * @param <ClientT> The AWS client type.
   * @return the client that connects to the localstack container.
   */
  private static <BuilderT extends AwsClientBuilder<BuilderT, ClientT>, ClientT> ClientT client(
      @Nonnull final AwsClientBuilder<BuilderT, ClientT> builder,
      @Nonnull final LocalStackContainer container
  ) {
    return builder
        .region(Region.of(container.getRegion()))
        .endpointOverride(container.getEndpoint())
        .credentialsProvider(
            StaticCredentialsProvider.create(
                AwsBasicCredentials.create(
                    container.getAccessKey(),
                    container.getSecretKey()
                )
            )
        )
        .build();
  }

  /**
   * A builder used to configure the LocalStackExtension.
   */
  public static class Builder {

    /**
     * Any configured environment variables.
     */
    private final Map<String, String> env;
    /**
     * The list of services to enable.
     */
    private final List<Service> services;
    /**
     * The list of hooks to run AFTER the container is started.
     */
    private final List<Consumer<LocalStackContainer>> beforeHooks;

    /**
     * Creates an instance of a LocalStackExtension.Builder.
     */
    private Builder() {
      this.services = Lists.newArrayList();
      this.beforeHooks = Lists.newArrayList();
      this.env = Maps.newHashMap();
    }

    /**
     * Adds a collection of AWS services to include.
     *
     * @param services The collection of AWS services to include.
     * @return The ongoing builder.
     */
    public Builder withServices(@Nonnull final Service... services) {
      Check.notNull(services, "services");
      Collections.addAll(this.services, services);
      return this;
    }

    /**
     * Adds the {@link Service#DYNAMODB} service.
     *
     * @return The ongoing builder.
     */
    public Builder withDynamoDb() {
      return this.withServices(Service.DYNAMODB);
    }

    /**
     * Adds the {@link Service#SQS} service.
     *
     * @return The ongoing builder.
     */
    public Builder withSqs() {
      return this.withServices(Service.SQS);
    }

    /**
     * Adds the {@link Service#S3} service.
     *
     * @return The ongoing builder.
     */
    public Builder withS3() {
      return this.withServices(Service.S3);
    }

    /**
     * Adds the {@link Service#DYNAMODB} service and registers a hook to create a dynamoDb table AFTER the container is started but before all tests.
     *
     * @param request The client request used to create the dynamoDb table.
     * @return The ongoing builder.
     */
    public Builder withDynamoDbTable(@Nonnull final CreateTableRequest request) {
      beforeHooks.add(
          container -> {
            try (var dynamoDb = client(DynamoDbClient.builder(), container)) {
              dynamoDb.createTable(request);
            }
          }
      );

      return this.withDynamoDb();
    }

    /**
     * Adds the {@link Service#SQS} service and registers a hook to create an SQS queue AFTER the container is started but before all tests.
     *
     * @param name The name of the SQS queue.
     * @return The ongoing builder.
     */
    public Builder withSqsQueue(@Nonnull final String name) {
      return withSqsQueue(
          CreateQueueRequest.builder()
              .queueName(name)
              .build()
      );
    }

    /**
     * Adds the {@link Service#SQS} service and registers a hook to create an SQS queue AFTER the container is started but before all tests.
     *
     * @param request The client request used to create the SQS queue.
     * @return The ongoing builder.
     */
    public Builder withSqsQueue(@Nonnull final CreateQueueRequest request) {
      beforeHooks.add(
          container -> {
            try (var sqs = client(SqsClient.builder(), container)) {
              sqs.createQueue(request);
            }
          }
      );

      return this.withSqs();
    }

    /**
     * Adds the {@link Service#S3} service and registers a hook to create a bucket AFTER the container is started but before all tests.
     *
     * @param name The name of the SQS queue.
     * @return The ongoing builder.
     */
    public Builder withS3Bucket(@Nonnull final String name) {
      return withS3Bucket(
          CreateBucketRequest.builder()
              .bucket(name)
              .build()
      );
    }

    /**
     * Adds the {@link Service#S3} service and registers a hook to create a bucket AFTER the container is started but before all tests.
     *
     * @param request The client request used to create the SQS queue.
     * @return The ongoing builder.
     */
    public Builder withS3Bucket(@Nonnull final CreateBucketRequest request) {
      beforeHooks.add(
          container -> {
            try (var s3 = client(S3Client.builder(), container)) {
              s3.createBucket(request);
            }
          }
      );

      return this.withS3();
    }

    /**
     * Used to toggle validation of S3 pre-signed URL request signature.
     *
     * @param enabled Flag indicating if S3 signature validation is enabled. Disabled by default.
     * @return The ongoing builder.
     */
    public Builder withS3SignatureValidation(final boolean enabled) {
      env.put(S3_SKIP_SIG_VALIDATION, enabled ? "0" : "1");

      return this.withS3();
    }

    /**
     * Builds the LocalStackExtension.
     *
     * @return The newly built LocalStackExtension.
     */
    public LocalStackExtension build() {
      return new LocalStackExtension(env, services, beforeHooks);
    }

  }

}
