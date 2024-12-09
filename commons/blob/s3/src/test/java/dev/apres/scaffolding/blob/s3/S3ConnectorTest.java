package dev.apres.scaffolding.blob.s3;

import static dev.apres.scaffolding.cloud.aws.StaticCredentialsMatcher.basicCredentials;

import java.net.URI;
import javax.annotation.Nonnull;

import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import dev.apres.scaffolding.monitoring.MonitoringManager;
import dev.apres.scaffolding.test.BaseTest;
import dev.apres.scaffolding.test.Reflections;

/**
 * The S3ConnectorTest has some basic unit tests to cover edge cases not covered in the main {@link S3ConnectorIntegrationTest}.
 */
class S3ConnectorTest extends BaseTest {

  @Mock
  MeterRegistry meterRegistry;

  @Mock
  MonitoringManager monitoringManager;

  @BeforeEach
  void setUp() {
    doReturn(meterRegistry).when(monitoringManager).registry();
  }

  @Test
  void testInitNoEndpoint() throws Exception {

    final var builder = spy(S3Presigner.builder());
    final var config = _S3Config.builder()
        .name("test")
        .region("us-east-1")
        .bucket("test")
        .accessKey("accessKey")
        .secretKey("secretKey")
        .build();

    final var connector = new S3Connector(monitoringManager, config);
    invokeConfigurePreSigner(connector, builder);

    verify(builder, times(1)).region(eq(Region.US_EAST_1));
    verify(builder, times(0)).endpointOverride(any());
    verify(builder, times(1)).credentialsProvider(basicCredentials("accessKey", "secretKey"));

  }

  @Test
  void testInitNoKeys() throws Exception {

    final var builder = spy(S3Presigner.builder());
    final var config = _S3Config.builder()
        .name("test")
        .region("us-east-2")
        .bucket("test")
        .endpoint("http://localhost:54321")
        .build();

    final var connector = new S3Connector(monitoringManager, config);
    invokeConfigurePreSigner(connector, builder);

    verify(builder, times(1)).region(eq(Region.US_EAST_2));
    verify(builder, times(1)).endpointOverride(eq(URI.create("http://localhost:54321")));
    verify(builder, times(0)).credentialsProvider(any());

  }

  @Test
  void testInitNoEndpointNorKeys() throws Exception {

    final var builder = spy(S3Presigner.builder());
    final var config = _S3Config.builder()
        .name("test")
        .region("us-east-1")
        .bucket("test")
        .build();

    final var connector = new S3Connector(monitoringManager, config);
    invokeConfigurePreSigner(connector, builder);

    verify(builder, times(1)).region(eq(Region.US_EAST_1));
    verify(builder, times(0)).endpointOverride(any());
    verify(builder, times(0)).credentialsProvider(any());

  }

  /**
   * Calls the private configurePreSigner method.
   *
   * <p>This is nicer than making the method package protected and annotating with @VisibilityForTesting.  We don't need to make production code work
   * with test code, rather, we make test code work with production code.
   */
  private void invokeConfigurePreSigner(@Nonnull final S3Connector connector, @Nonnull final S3Presigner.Builder builder) throws Exception {

    Reflections.invoke(
        connector,
        "configurePreSigner",
        new Class<?>[] { S3Presigner.Builder.class },
        new Object[] { builder }
    );

  }

}
