package dev.apres.scaffolding.cloud.aws;

import static dev.apres.scaffolding.cloud.aws.StaticCredentialsMatcher.basicCredentials;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URI;

import com.google.common.truth.Truth;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;

import dev.apres.scaffolding.exception.InvalidArgumentException;
import dev.apres.scaffolding.test.BaseTest;

class AwsConnectorTest extends BaseTest {

  private static final Logger log = LoggerFactory.getLogger(AwsConnectorTest.class);

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testNullConfig() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new S3Connector().buildAwsClient(null, S3Client.builder())
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("config must not be null");
  }

  @SuppressWarnings("DataFlowIssue")
  @Test
  void testNullBuilder() {
    final var cause = assertThrows(
        InvalidArgumentException.class,
        () -> new S3Connector().buildAwsClient(mock(AwsConfig.class), null)
    );

    Truth.assertThat(cause).hasMessageThat().isEqualTo("builder must not be null");
  }

  @Test
  void testBuildClientBasic() {
    final var config = _AwsConfig.builder()
        .name("myConnector")
        .region("us-east-1")
        .build();

    final var builder = spy(S3Client.builder());
    final var harness = new S3Connector();

    try (var s3 = harness.buildAwsClient(config, builder)) {
      Truth.assertThat(s3).isNotNull();

      verify(builder, times(1)).region(eq(Region.of("us-east-1")));
      verify(builder, times(0)).endpointOverride(any());
      verify(builder, times(0)).credentialsProvider(any());
    }

  }

  @Test
  void testBuildClientWithCustomEndpoint() {
    final var config = _AwsConfig.builder()
        .name("myConnector")
        .region("us-east-1")
        .endpoint("http://localhost:1234")
        .build();

    final var builder = spy(S3Client.builder());
    final var harness = new S3Connector();

    try (var s3 = harness.buildAwsClient(config, builder)) {
      Truth.assertThat(s3).isNotNull();

      verify(builder, times(1)).region(eq(Region.of("us-east-1")));
      verify(builder, times(1)).endpointOverride(eq(URI.create("http://localhost:1234")));
      verify(builder, times(0)).credentialsProvider(any());
    }

  }

  @Test
  void testBuildClientWithKeys() {
    final var config = _AwsConfig.builder()
        .name("myConnector")
        .region("us-east-1")
        .accessKey("accessKey")
        .secretKey("secretKey")
        .build();

    final var builder = spy(S3Client.builder());
    final var harness = new S3Connector();

    try (var s3 = harness.buildAwsClient(config, builder)) {
      Truth.assertThat(s3).isNotNull();

      verify(builder, times(1)).region(eq(Region.of("us-east-1")));
      verify(builder, times(0)).endpointOverride(any());
      verify(builder, times(1)).credentialsProvider(basicCredentials("accessKey", "secretKey"));
    }

  }

  @Test
  void testBuildClientWithCustomEndPointAndKeys() {
    final var config = _AwsConfig.builder()
        .name("myConnector")
        .region("us-east-1")
        .endpoint("http://localhost:1234")
        .accessKey("accessKey")
        .secretKey("secretKey")
        .build();

    final var builder = spy(S3Client.builder());
    final var harness = new S3Connector();

    try (var s3 = harness.buildAwsClient(config, builder)) {
      Truth.assertThat(s3).isNotNull();

      verify(builder, times(1)).region(eq(Region.of("us-east-1")));
      verify(builder, times(1)).endpointOverride(eq(URI.create("http://localhost:1234")));
      verify(builder, times(1)).credentialsProvider(basicCredentials("accessKey", "secretKey"));
    }

  }

  static class S3Connector implements AwsConnector<S3ClientBuilder, S3Client> {

    @Override
    public Logger log() {
      return log;
    }

  }

}
