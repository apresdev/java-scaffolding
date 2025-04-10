package dev.apres.scaffolding.blob.s3;

import static dev.apres.scaffolding.monitoring.MonitoringManagerSubject.monitoringManagers;
import static dev.apres.scaffolding.test.TestHelper.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.inject.Singleton;

import com.google.common.base.Charsets;
import com.google.common.hash.Hashing;
import com.google.common.io.BaseEncoding;
import com.google.common.truth.Truth;
import dagger.Component;
import dagger.Module;
import dagger.Provides;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import dev.apres.scaffolding.blob.BlobStoreConnector;
import dev.apres.scaffolding.blob.BlobStoreConnectorFactory;
import dev.apres.scaffolding.blob.BlobStoreException;
import dev.apres.scaffolding.blob.UploadObjectRequest;
import dev.apres.scaffolding.blob._UploadObjectRequest;
import dev.apres.scaffolding.cloud.aws.AwsConnector;
import dev.apres.scaffolding.http.HttpMethod;
import dev.apres.scaffolding.io.IoSuppliers;
import dev.apres.scaffolding.lifecycle.Terminator;
import dev.apres.scaffolding.message.Message;
import dev.apres.scaffolding.message.Messages;
import dev.apres.scaffolding.message.SimpleMessage;
import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.monitoring.TimerSubject;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.testing.containers.LocalStackExtension;

final class S3ConnectorIntegrationTest extends BaseTest implements AwsConnector<S3ClientBuilder, S3Client> {

  /** The static logger for the integration test. */
  @Nonnull
  private static final Logger LOG = LoggerFactory.getLogger(S3ConnectorIntegrationTest.class);

  /** The name of the bucket to test. */
  @Nonnull
  private static final String BUCKET_UNDER_TEST = "my-test-bucket";

  /** The local stack instance to use for integration testing. */
  @RegisterExtension
  static final LocalStackExtension localstack = LocalStackExtension.builder()
      .withS3Bucket(BUCKET_UNDER_TEST)
      .withS3SignatureValidation(true)
      .build();
  /** The monitoring manager, where all metrics will be registered. */
  private static MonitoringManager monitoringManager;
  /** The main test harness, used to instantiate the S3 Module and create connectors. */
  private static TestComponent harness;
  /** The S3 configuration, points to the local stack instance and the bucket under test. */
  private S3Config config;
  /** The S3 client, used to directly manipulate the bucket under test (cleanup, pre-conditions, etc.) */
  private S3Client s3;
  /** The S3 connector, our main test harness. */
  private S3Connector connector;

  @BeforeAll
  static void beforeAll() {
    setUpMonitoringManager();
    setUpHarness();
  }

  @AfterAll
  static void afterAll() {
    terminateHarness();
  }

  @Override
  public Logger log() {
    return LOG;
  }

  @BeforeEach
  void setUp() {
    this.setUpS3();
    this.setUpMeterRegistry();
    this.setUpClients();
    this.setUpConnector();
  }

  @AfterEach
  void tearDown() {
    this.emptyBucket();
  }

  @SuppressWarnings("deprecation")
  @Test
  void testPrepareUpload() throws Exception {

    final var data =
        """
        Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim
        veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat.
        """.getBytes(Charsets.UTF_8);

    final var path = "/my-test";
    final var contentType = "text/plain";
    final var contentLength = (long) data.length;
    final var hashCode = Hashing.md5().hashBytes(data);
    final var contentMd5 = BaseEncoding.base64().encode(
        hashCode.asBytes()
    );

    final var input = _UploadObjectRequest.builder()
        .path(path)
        .contentType(contentType)
        .contentLength(contentLength)
        .contentMd5(contentMd5)
        .build();

    // Generate the pre-signed URL
    final var output = this.connector.prepareUpload(input);
    assertSuccessMetrics("prepareUpload");

    Truth.assertThat(output.method()).isEqualTo(HttpMethod.PUT);
    Truth.assertThat(output.url()).isNotNull();

    // Now attempt to upload the file.
    final var httpRequest = HttpRequest.newBuilder()
        .method(output.method().toString(), BodyPublishers.ofByteArray(data))
        .header("Content-Type", input.contentType())
        .header("Content-MD5", input.contentMd5())
        .uri(output.url().toURI())
        .build();

    final var httpResponse = HttpClient.newHttpClient().send(httpRequest, BodyHandlers.ofString());

    Truth.assertThat(httpResponse.statusCode()).isEqualTo(200);

    final var head = this.s3.headObject(o -> o.bucket(BUCKET_UNDER_TEST).key(path));
    Truth.assertThat(head.eTag()).isEqualTo(Messages.format("\"{}\"", hashCode.toString()));

  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("prepareUploadIntegrityViolations")
  void testPrepareUploadIntegrityViolation(
      @Nonnull final String name,
      @Nonnull final UploadObjectRequest expected,
      @Nonnull final UploadObjectRequest actual,
      @Nonnull final int expectedStatusCode,
      final byte[] data
  ) throws Exception {

    Truth.assertWithMessage("the bucket should be empty")
        .that(this.connector.listObjects("/", null).toList())
        .isEmpty();

    // Generate the pre-signed URL
    final var output = this.connector.prepareUpload(expected);

    // Now attempt to upload the file, this should fail because something in actual does not match what was specified in expected.
    final var request = HttpRequest.newBuilder()
        .method(output.method().toString(), BodyPublishers.ofByteArray(data))
        .header("Content-Type", actual.contentType())
        .header("Content-MD5", actual.contentMd5())
        .uri(output.url().toURI())
        .build();

    final var httpResponse = HttpClient.newHttpClient().send(request, BodyHandlers.ofInputStream());

    Truth.assertWithMessage("the request should fail with a signature error")
        .that(httpResponse.statusCode())
        .isEqualTo(expectedStatusCode);

    Truth.assertWithMessage("the bucket should still be empty")
        .that(this.connector.listObjects("/", null).toList())
        .isEmpty();

  }

  @Test
  void testListObjects() {

    final var names = List.of("/foo", "/bar", "/baz");
    final var namesAfterBar = List.of("/foo", "/baz");

    Truth.assertThat(this.connector.listObjects("", null).toList()).isEmpty();
    assertMetrics("listObjects", 1, 0);

    // Upload three simple files
    names.forEach(
        key -> this.s3.putObject(
            r -> r.bucket(BUCKET_UNDER_TEST)
                .key(key)
                .contentType("text/plain")
                .build(),
            RequestBody.fromString(key)
        )
    );

    final var output = this.connector.listObjects("", null).toList();
    assertMetrics("listObjects", 2, 0);

    Truth.assertThat(output).hasSize(3);

    Truth.assertThat(output.get(0).path()).isIn(names);
    Truth.assertThat(output.get(1).path()).isIn(names);
    Truth.assertThat(output.get(2).path()).isIn(names);

    Truth.assertThat(output.get(0).size()).isEqualTo(4);
    Truth.assertThat(output.get(1).size()).isEqualTo(4);
    Truth.assertThat(output.get(2).size()).isEqualTo(4);

    // Generate the pre-signed URL
    final var outputAfterBar = this.connector.listObjects("/", "/bar").toList();
    assertMetrics("listObjects", 3, 0);

    Truth.assertThat(outputAfterBar).hasSize(2);
    Truth.assertThat(outputAfterBar.get(0).path()).isIn(namesAfterBar);
    Truth.assertThat(outputAfterBar.get(1).path()).isIn(namesAfterBar);

  }

  @Test
  void testDeleteObject() {

    final var names = List.of("/foo", "/bar", "/baz");

    // Upload three simple files
    names.forEach(
        key -> this.s3.putObject(
            r -> r.bucket(BUCKET_UNDER_TEST)
                .key(key)
                .contentType("text/plain")
                .build(),
            RequestBody.fromString(key)
        )
    );

    Truth.assertThat(this.connector.listObjects("", null).toList()).hasSize(3);

    this.connector.deleteObject("/bar");
    assertSuccessMetrics("deleteObject");

    Truth.assertThat(this.connector.listObjects("", null).toList()).hasSize(2);

    assertDoesNotThrow(() -> this.connector.deleteObject("/bar"));
    Truth.assertThat(this.connector.listObjects("", null).toList()).hasSize(2);

  }

  @Test
  void testPutObject() {

    final var names = List.of("/foo", "/bar", "/baz");

    // Upload three simple files
    names.forEach(
        key -> this.connector.putObject(
            key,
            IoSuppliers.from(new ByteArrayInputStream(key.getBytes(StandardCharsets.UTF_8))),
            "text/plain"
        )
    );

    Truth.assertThat(this.connector.listObjects("", null).toList()).hasSize(3);

    names.forEach(
        key -> {
          try {
            Truth.assertThat(IoSuppliers.from(s3.getObjectAsBytes(GetObjectRequest.builder()
                                                                      .bucket(BUCKET_UNDER_TEST)
                                                                      .key(key)
                                                                      .build())
                                                  .asInputStream()
                             ).readAsString()
            ).isEqualTo(key);
          } catch (IOException e) {
            throw new RuntimeException(e);
          }
        }
    );
  }

  /** Simulates SdkExceptions. */
  @ParameterizedTest(name = "{0}")
  @MethodSource("testFailureModeSdkExceptionArguments")
  void testFailureModeSdkException(
      @Nonnull final String name,
      @Nonnull final Consumer<BlobStoreConnector> test,
      @Nonnull final Message expectedMessage
  ) throws Exception {

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Point the clients at an unresolvable uri
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var throwingClient = spy(getField(connector, S3Client.class));
    doThrow(SdkException.class).when(throwingClient).deleteObject(any(DeleteObjectRequest.class));
    doThrow(SdkException.class).when(throwingClient).listObjectsV2Paginator(any(ListObjectsV2Request.class));

    final var throwingPreSigner = spy(getField(connector, S3Presigner.class));
    doThrow(SdkException.class).when(throwingPreSigner).presignPutObject(any(PutObjectPresignRequest.class));

    setField(connector, S3Client.class, throwingClient);
    setField(connector, S3Presigner.class, throwingPreSigner);

    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Invoke the action and ensure that all SdkExceptions are caught and wrapped in a DbException.
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    final var cause = assertThrows(BlobStoreException.class, () -> test.accept(connector));

    Truth.assertThat(cause).hasMessageThat().isEqualTo(expectedMessage.message());
    assertFailureMetrics(name);
  }

  /** Initializes the S3 config. */
  private void setUpS3() {
    this.config = _S3Config.builder()
        .name("my-test")
        .region("us-east-1")
        .bucket(BUCKET_UNDER_TEST)
        .endpoint(localstack.endpoint().toString())
        .secretKey(localstack.secretKey())
        .accessKey(localstack.accessKey())
        .build();
  }

  /** Configures the monitoring components. */
  private void setUpMeterRegistry() {
    final var meterRegistry = new SimpleMeterRegistry();
    doReturn(meterRegistry).when(monitoringManager).registry();
  }

  /** Initializes the S3 client. */
  private void setUpClients() {
    this.s3 = this.buildAwsClient(this.config, S3Client.builder());
  }

  /** Initializes the S3 connector. */
  private void setUpConnector() {
    this.connector = (S3Connector) harness.connectorFactory().connector(this.config);
  }

  /** Deletes all objects directly from the S3 Bucket. */
  private void emptyBucket() {
    this.s3.listObjectsV2Paginator(r -> r.bucket(BUCKET_UNDER_TEST))
        .stream()
        .flatMap(c -> c.contents().stream())
        .forEach(c -> this.s3.deleteObject(o -> o.bucket(BUCKET_UNDER_TEST).key(c.key())));
  }

  /** Asserts that the operation was tracked as a success in the metric registry. */
  private void assertSuccessMetrics(@Nonnull final String operation) {
    assertMetrics(operation, 1, 0);
  }

  /** Asserts that the operation was tracked as a failure in the metric registry. */
  private void assertFailureMetrics(@Nonnull final String operation) {
    assertMetrics(operation, 1, 1);
  }

  /** Asserts that the requestCount and failureCount metrics match expectations. */
  private void assertMetrics(@Nonnull final String operation, final long requestCount, final double failureCount) {
    assertAll(
        Truth.assertAbout(monitoringManagers())
            .that(monitoringManager)
            .hasTimerWithNameAndTagsThat(
                "s3.requests",
                "bucket", BUCKET_UNDER_TEST,
                "operation", operation
            ),
        (TimerSubject timer) -> timer.hasCountThat().isEqualTo(requestCount),
        (TimerSubject timer) -> timer.hasTotalTimeThat(TimeUnit.NANOSECONDS).isGreaterThan(0),
        (TimerSubject timer) -> timer.hasMaxThat(TimeUnit.NANOSECONDS).isGreaterThan(0),
        (TimerSubject timer) -> timer.hasMeanThat(TimeUnit.NANOSECONDS).isGreaterThan(0)
    );

    Truth.assertAbout(monitoringManagers())
        .that(monitoringManager)
        .hasCounterWithNameAndTagsThat(
            "s3.request.failures",
            "bucket", BUCKET_UNDER_TEST,
            "operation", operation
        )
        .hasCountThat()
        .isEqualTo(failureCount);
  }

  /** Scenarios that should fail the upload phase. */
  static Stream<Arguments> prepareUploadIntegrityViolations() {
    final var data =
        """
        Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim
        veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat.
        """.getBytes(Charsets.UTF_8);

    final var malformedData =
        """
        Lorem ipsum dolor sit amet.
        """.getBytes(Charsets.UTF_8);

    final var path = "/my-test";
    final var contentType = "text/plain";
    final var contentLength = (long) data.length;

    final var contentMd5 = BaseEncoding.base64().encode(
        Hashing.md5().hashBytes(data).asBytes()
    );

    final var malformedContentMd5 = BaseEncoding.base64().encode(
        Hashing.md5().hashBytes(malformedData).asBytes()
    );

    final var expected = _UploadObjectRequest.builder()
        .path(path)
        .contentType(contentType)
        .contentLength(contentLength)
        .contentMd5(contentMd5)
        .build();

    return Stream.of(

        // This scenario tests when the user requests to upload one content type, but then switches the content type during the upload.
        // Note, this is primarily used to catch accidental changes, as malicious users can easily spoof the Content-Type in both requests.
        Arguments.of(
            "different content-type",
            expected,
            _UploadObjectRequest.builder().from(expected)
                .contentType("test/csv")
                .build(),
            403,
            data
        ),

        // This scenario tests when the user requests to upload using one MD5, but then switches the Content-MD5 during the upload.
        // Specifically, when the Content-MD5 does not match the data being uploaded.  It is expected that the server will reject the request
        // entirely, with a 400 Bad Request.
        //
        // This is a standard HTTP integrity check.  The MD5 in the request header must match the MD5 of the request body.
        Arguments.of(
            "invalid content-md5",
            // Since Content-MD5 is calculated, we need to break the expected Content-MD5 in the request phase
            _UploadObjectRequest.builder().from(expected)
                .contentMd5(malformedContentMd5)
                .build(),
            _UploadObjectRequest.builder().from(expected)
                .contentMd5(malformedContentMd5)
                .build(),
            400,
            data
        ),

        // This scenario tests when the user requests to upload using one MD5, but then switches the Content-MD5 during the actual upload.
        // Specifically, the Content-MD5 does match the data being uploaded but not the MD5 given during the prepareUpload request.
        // It is expected that the server will reject the request entirely, with a 403 Forbidden.
        //
        // This detects a file integrity violation.
        Arguments.of(
            "different content-md5",
            // Since Content-MD5 is calculated, we need to break the expected Content-MD5 in the request phase.
            _UploadObjectRequest.builder().from(expected)
                .contentLength((long) malformedData.length)
                .contentMd5(contentMd5)
                .build(),
            // Since Content-MD5 is calculated, we need to break the expected Content-MD5 in the request phase.
            _UploadObjectRequest.builder().from(expected)
                .contentLength((long) malformedData.length)
                .contentMd5(malformedContentMd5)
                .build(),
            403,
            malformedData
        ),

        // This scenario tests when the user requests to upload using one Content-Length, but then switches the Content-Length during the actual
        // upload.
        //
        // We use Content-Length to potentially restrict the size of files being uploaded.  The restriction occurs during the prepareUpload phase.  As
        // such, we do not want malicious users to say "hi I'd like to upload 200 bytes", then turn around and upload 200 peta-bytes of data.
        //
        // This detects a malicious resource over-utilization attacks by uploading files larger than permitted.
        Arguments.of(
            "different content-length",
            // Since Content-Length is calculated, we need to break the expected Content-Length in the request phase.
            _UploadObjectRequest.builder().from(expected)
                .contentLength(expected.contentLength() / 2)
                .build(),
            expected,
            403,
            data
        )
    );
  }

  /** Mocks the MonitoringManager instance. */
  private static void setUpMonitoringManager() {
    monitoringManager = mock(MonitoringManager.class);
  }

  /** Creates the test component. */
  private static void setUpHarness() {
    harness = DaggerS3ConnectorIntegrationTest_TestComponent.create();
  }

  /** Run's the terminator ... he said he'll be back ... and he meant it. */
  private static void terminateHarness() {
    harness.terminator().run();
  }

  /** Returns the stream of test cases that should cause an SdkException in the connector. */
  private static Stream<Arguments> testFailureModeSdkExceptionArguments() {
    return Stream.<Arguments>builder()
        .add(
            Arguments.of(
                "prepareUpload",
                (Consumer<BlobStoreConnector>) connector -> connector.prepareUpload(
                    _UploadObjectRequest.builder()
                        .path("test")
                        .contentType("text/plain")
                        .contentLength(123L)
                        .contentMd5("")
                        .build()
                ),
                SimpleMessage.of(
                    "failed to prepare upload for path test in bucket my-test-bucket"
                )
            )
        )
        .add(
            Arguments.of(
                "deleteObject",
                (Consumer<BlobStoreConnector>) connector -> connector.deleteObject("/test"),
                SimpleMessage.of(
                    "failed to delete object at path /test in bucket my-test-bucket"
                )
            )
        )
        .add(
            Arguments.of(
                "listObjects",
                (Consumer<BlobStoreConnector>) connector -> connector.listObjects("test", null),
                SimpleMessage.of(
                    "failed to list objects at path test in bucket my-test-bucket"
                )
            )
        )
        .build();
  }

  /** The TestModule is used to provide the mock MonitoringManager. */
  @Module
  interface TestModule {

    /** Used to verify metrics are emitted correctly. */
    @Provides
    @Singleton
    static MonitoringManager provideMonitoringManager() {
      return monitoringManager;
    }

  }

  /** The TestComponent is used to test the S3 Module lifecycle and to ensure that S3Connectors can be created from S3Config. */
  @Singleton
  @Component(modules = { S3Module.class, TestModule.class })
  interface TestComponent {

    /** Used to create S3 Connectors. */
    BlobStoreConnectorFactory connectorFactory();

    /** Used to test the life-cycle events. */
    Terminator terminator();

  }

}
