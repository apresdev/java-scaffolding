package dev.apres.scaffolding.db.dynamodb;

import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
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

public final class LocalStackExtension implements BeforeAllCallback, AfterAllCallback {

  private final List<Service> services;
  private final List<Consumer<LocalStackContainer>> beforeHooks;

  private LocalStackContainer container;

  private LocalStackExtension(
      @Nonnull final List<LocalStackContainer.Service> services,
      @Nonnull final List<Consumer<LocalStackContainer>> beforeHooks
  ) {

    this.services = ImmutableList.copyOf(services);
    this.beforeHooks = ImmutableList.copyOf(beforeHooks);
  }

  @Override
  public void beforeAll(ExtensionContext extensionContext) {

    // Instantiate the container instance.
    final DockerImageName imageName = DockerImageName.parse("localstack/localstack:3.4");

    container = new LocalStackContainer(imageName);
    services.forEach(container::withServices);

    // Start localstack
    container.start();

    // Run all hooks.
    beforeHooks.forEach(hook -> hook.accept(container));
  }

  @Override
  public void afterAll(ExtensionContext extensionContext) {
    container.stop();
    container.close();
  }

  public String region() {
    return this.container.getRegion();
  }

  public URI endpoint() {
    return this.container.getEndpoint();
  }

  public String accessKey() {
    return this.container.getAccessKey();
  }

  public String secretKey() {
    return this.container.getSecretKey();
  }

  public static Builder builder() {
    return new Builder();
  }

  static <BuilderT extends AwsClientBuilder<BuilderT, ClientT>, ClientT> ClientT client(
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

  public static class Builder {

    private final List<LocalStackContainer.Service> services;
    private final List<Consumer<LocalStackContainer>> beforeHooks;

    private Builder() {
      this.services = Lists.newArrayList();
      this.beforeHooks = Lists.newArrayList();
    }

    public Builder withServices(@Nonnull final LocalStackContainer.Service... services) {
      Collections.addAll(this.services, services);
      return this;
    }

    public Builder withDynamoDb() {
      return this.withServices(LocalStackContainer.Service.DYNAMODB);
    }

    public Builder withDynamoDbTable(@Nonnull final CreateTableRequest request) {
      beforeHooks.add(
          container -> client(DynamoDbClient.builder(), container)
              .createTable(request)
      );

      return this.withDynamoDb();
    }

    public LocalStackExtension build() {
      return new LocalStackExtension(services, beforeHooks);
    }

  }

}
