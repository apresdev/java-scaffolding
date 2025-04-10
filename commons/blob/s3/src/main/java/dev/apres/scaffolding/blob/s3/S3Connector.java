package dev.apres.scaffolding.blob.s3;

import java.net.URI;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.awscore.client.builder.AwsClientBuilder;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import dev.apres.scaffolding.blob.BlobStoreConnector;
import dev.apres.scaffolding.blob.BlobStoreException;
import dev.apres.scaffolding.blob.ObjectMetadata;
import dev.apres.scaffolding.blob.PreparedUploadEndpoint;
import dev.apres.scaffolding.blob.UploadObjectRequest;
import dev.apres.scaffolding.blob.s3.commands.DeleteObjectCommand;
import dev.apres.scaffolding.blob.s3.commands.ListObjectsCommand;
import dev.apres.scaffolding.blob.s3.commands.PrepareUploadCommand;
import dev.apres.scaffolding.blob.s3.commands.PutObjectCommand;
import dev.apres.scaffolding.cloud.aws.AwsConfig;
import dev.apres.scaffolding.cloud.aws.AwsConnector;
import dev.apres.scaffolding.io.InputStreamSupplier;
import dev.apres.scaffolding.lifecycle.Initializable;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.log.LogAware;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.patterns.command.Command;
import dev.apres.scaffolding.patterns.command.Commands;
import dev.apres.scaffolding.patterns.command.Invoker;
import dev.apres.scaffolding.util.Check;
import dev.apres.scaffolding.util.Default;

/**
 * The S3Connector is a BlobStoreConnector that utilizes AWS' Simple Storage Service (S3) as its backing object store.
 */
@SuppressWarnings({ "PMD.ExcessiveImports" })
    /* default */ class S3Connector implements BlobStoreConnector, Initializable, LogAware, AwsConnector<S3ClientBuilder, S3Client>, Invoker {

  /**
   * The static logger for the class.
   */
  private static final Logger LOG = LoggerFactory.getLogger(S3Connector.class);

  /**
   * The static string used when observing the bucket.
   */
  private static final String LOG_BUCKET = "bucket";

  /**
   * The monitoring manager, used to register all metrics.
   */
  @Nonnull
  private final MonitoringManager monitoringManager;
  /**
   * The S3 connector configuration.
   */
  @Nonnull
  private final S3Config config;
  /**
   * The S3 pre-signer, used to generate pre-signed URLs.
   */
  private S3Presigner preSigner;
  /**
   * The S3 client used to interact with the AWS S3 Bucket.
   */
  private S3Client s3;
  /**
   * Tracks the invocation count and invocation time of the {@link S3Connector#prepareUpload(UploadObjectRequest)} operation.
   */
  private Timer prepareUploadTimer;
  /**
   * Tracks the invocation count and invocation time of the {@link S3Connector#deleteObject(String)} operation.
   */
  private Timer deleteObjectTimer;
  /**
   * Tracks the invocation count and invocation time of the {@link S3Connector#putObject(String, InputStreamSupplier)} operation.
   */
  private Timer putObjectTimer;
  /**
   * Tracks the invocation count and invocation time of the {@link S3Connector#listObjects(String, String)} operation.
   */
  private Timer listObjectsTimer;
  /**
   * Tracks the failure rate of the {@link S3Connector#prepareUpload(UploadObjectRequest)} operation.
   */
  private Counter prepareUploadFailures;
  /**
   * Tracks the failure rate of the {@link S3Connector#deleteObject(String)} operation.
   */
  private Counter deleteObjectFailures;
  /**
   * Tracks the failure rate of the {@link S3Connector#putObject(String, InputStreamSupplier)} operation.
   */
  private Counter putObjectFailures;
  /**
   * Tracks the failure rate of the {@link S3Connector#listObjects(String, String)} operation.
   */
  private Counter listObjectsFailures;

  /**
   * Creates an instance of an S3Connector.
   *
   * @param monitoringManager The monitoring manager, used to register all metrics.
   * @param config The S3 connector configuration.
   */
  /* default */ S3Connector(@Nonnull final MonitoringManager monitoringManager, @Nonnull final S3Config config) {

    Check.notNull(monitoringManager, "monitoringManager");
    Check.notNull(config, "config");

    this.monitoringManager = monitoringManager;
    this.config = config;
  }

  @Nonnull
  @Override
  public PreparedUploadEndpoint prepareUpload(@Nonnull final UploadObjectRequest request) {

    try {

      // Create and invoke a prepareUpload command.
      return this.invoke(
          prepareUploadCommand(request)
      );

    } catch (final SdkException e) {
      throw new BlobStoreException(Messages.format("failed to prepare upload for path {} in bucket {}", request.path(), config.bucket()), e);
    }

  }

  @Override
  public void deleteObject(@Nonnull final String path) {

    try {

      // Create and invoke a deleteObject command.
      this.invoke(
          deleteObjectCommand(path)
      );

    } catch (final SdkException e) {
      throw new BlobStoreException(Messages.format("failed to delete object at path {} in bucket {}", path, config.bucket()), e);
    }

  }

  @Override
  public void putObject(@Nonnull String path, @Nonnull InputStreamSupplier content, @Nonnull String contentType) {

    try {

      // Create and invoke a putObject command.
      this.invoke(
          putObjectCommand(path, content, contentType)
      );

    } catch (final SdkException e) {
      throw new BlobStoreException(Messages.format("failed to put object at path {} in bucket {}", path, config.bucket()), e);
    }

  }

  @Nonnull
  @Override
  public Stream<ObjectMetadata> listObjects(@Nonnull final String path, @Nullable final String after) {

    try {

      // Create and invoke a listObjects command.
      return this.invoke(
          listObjectsCommand(path, after)
      );

    } catch (final SdkException e) {
      throw new BlobStoreException(Messages.format("failed to list objects at path {} in bucket {}", path, config.bucket()), e);
    }

  }

  @Override
  public void terminate() {
    this.preSigner.close();
    this.s3.close();
  }

  @Override
  public void register(@Nonnull final Terminator terminator) {
    terminator.register(this);
  }

  @Override
  public Logger log() {
    return LOG;
  }

  /**
   * Initializes the S3 connector.
   *
   * <p>Creates the S3 client and configures all metrics.
   */
  @Override
  public void init() {
    this.configureClient();
    this.configurePreSigner(S3Presigner.builder().s3Client(this.s3));
    this.configureMetrics();
  }

  /**
   * Configures the AWS S3 Pre-signer.
   *
   * <p>This is a near complete copy of {@link AwsConnector#buildAwsClient(AwsConfig, AwsClientBuilder)}.  Unfortunately, in AWS' infinite wisdom,
   * they decided to make the {@link S3Presigner.Builder} builder not extend {@link AwsClientBuilder}, so we cannot re-use this logic.
   *
   * <p>I'm adding this here, and not in the cloud.aws module, as this requires a dependency on the AWS s3 maven package, and I don't want to make
   * everything that depends on cloud.aws also depend on the AWS s3 maven package.
   */
  private void configurePreSigner(@Nonnull final S3Presigner.Builder builder) {

    // Extract the optional parameters.
    final var endpoint = Default.as(config.endpoint(), "");
    final var accessKey = Default.as(config.accessKey(), "");
    final var secretKey = Default.as(config.secretKey(), "");

    builder.region(Region.of(config.region()));

    // For some reason, the S3 pre-signer does not pick up some of the properties of the S3 client, so I need to re-establish them here.
    if (!endpoint.isEmpty()) {
      builder.endpointOverride(
          URI.create(endpoint)
      );
    }

    if (!accessKey.isEmpty()) {

      builder.credentialsProvider(
          StaticCredentialsProvider.create(
              AwsBasicCredentials.create(
                  accessKey,
                  secretKey
              )
          )
      );
    }

    this.preSigner = builder.build();
  }

  /**
   * Creates a new command to prepare an upload to the S3 bucket.
   *
   * @param request The information defining the object that will be uploaded.
   * @return The command.
   */
  private Command<PreparedUploadEndpoint> prepareUploadCommand(@Nonnull final UploadObjectRequest request) {
    return Commands.observe(
        new PrepareUploadCommand(this.preSigner, this.config, request),
        this.prepareUploadTimer,
        this.prepareUploadFailures
    );
  }

  /**
   * Creates a new command to list objects in the S3 bucket.
   *
   * @param path The path to the collection of objects to list.
   * @param after Where you want the blob store to start listing from. Starts listing after this specified key. After can be any key in the
   *     bucket.
   * @return The command.
   */
  private Command<Stream<ObjectMetadata>> listObjectsCommand(@Nonnull final String path, @Nullable final String after) {
    return Commands.observe(
        new ListObjectsCommand(s3, this.config, path, after),
        this.listObjectsTimer,
        this.listObjectsFailures
    );
  }

  /**
   * Creates a new command to delete an object in the S3 bucket.
   *
   * @param path The path to the object to delete.
   * @return The command.
   */
  private Command<Void> deleteObjectCommand(@Nonnull final String path) {
    return Commands.observe(
        new DeleteObjectCommand(s3, this.config, path),
        this.deleteObjectTimer,
        this.deleteObjectFailures
    );
  }

  /**
   * Creates a new command to store an object in the S3 bucket.
   *
   * @param path The path to the object to store.
   * @param content The content of the object to store.
   * @param contentType The content type of the object.
   * @return The command.
   */
  private Command<Void> putObjectCommand(@Nonnull final String path, @Nonnull final InputStreamSupplier content, @Nonnull String contentType) {
    return Commands.observe(
        new PutObjectCommand(s3, this.config, path, content, contentType),
        this.putObjectTimer,
        this.putObjectFailures
    );
  }

  /**
   * Configures the AWS client.
   */
  private void configureClient() {
    this.s3 = buildAwsClient(config, S3Client.builder());
  }

  /**
   * Registers all metrics for the connector.
   */
  private void configureMetrics() {
    configureTimers();
    configureFailureCounters();
  }

  /**
   * Registers all operations timers for the connector.
   */
  private void configureTimers() {
    this.prepareUploadTimer = operationTimer("prepareUpload");
    this.deleteObjectTimer = operationTimer("deleteObject");
    this.putObjectTimer = operationTimer("putObject");
    this.listObjectsTimer = operationTimer("listObjects");
  }

  /**
   * Registers all failure counters for the connector.
   */
  private void configureFailureCounters() {
    this.prepareUploadFailures = operationFailures("prepareUpload");
    this.deleteObjectFailures = operationFailures("deleteObject");
    this.putObjectFailures = operationFailures("putObject");
    this.listObjectsFailures = operationFailures("listObjects");
  }

  /**
   * Registers a new operation timer.
   *
   * @param operation The name of the operation.
   * @return The newly registered operation timer.
   */
  private Timer operationTimer(@Nonnull final String operation) {

    return monitoringManager.registry()
        .timer(
            "s3.requests",
            LOG_BUCKET, this.config.bucket(),
            "operation", operation
        );

  }

  /**
   * Registers a new failure counter.
   *
   * @param operation The name of the operation.
   * @return The newly registered failure counter.
   */
  private Counter operationFailures(@Nonnull final String operation) {

    return monitoringManager.registry()
        .counter(
            "s3.request.failures",
            LOG_BUCKET, this.config.bucket(),
            "operation", operation
        );
  }

}
